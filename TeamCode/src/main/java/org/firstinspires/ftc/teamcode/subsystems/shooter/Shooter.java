package org.firstinspires.ftc.teamcode.subsystems.shooter;

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.InstantAction;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.util.InterpolationTable;

/**
 * השוטר – flywheel עם שני מנועי DC ובקרת מהירות (velocity).
 *
 * איך זה עובד:
 *   - אנחנו לא אומרים למנוע "תן 80% כוח", אלא "תסתובב במהירות X".
 *   - בכל סיבוב של הלולאה (update) מודדים את המהירות מהאנקודר של ShooterL,
 *     ובקר PIDF מחשב כמה כוח לתת כדי להגיע למהירות היעד.
 *   - F (feedforward) נותן את רוב הכוח: "כמה כוח צריך בערך למהירות הזו".
 *     P מתקן את ההפרש שנשאר בין המהירות בפועל ליעד.
 *   - רק ל-ShooterL יש כבל אנקודר, לכן שני המנועים מקבלים בדיוק אותו כוח.
 *   - פיצוי מתח: כשהסוללה חלשה הכוח גדל, וכשהיא חזקה הכוח קטן – כך הירי עקבי.
 *   - יורים רק כשהמהירות קרובה ליעד (isReady), כדי שכל כדור יעוף לאותו מקום.
 *
 * חשוב: update() חייב לרוץ בכל סיבוב של הלולאה, אחרת הכוח לא מתעדכן.
 *   ב-TeleOp: robot.update() קורא לו.  באוטונומי: robot.withUpdates(...) קורא לו.
 *
 * בעתיד: hood מתכוונן (זווית ירי) – יתווסף כאן כסרבו נוסף.
 */
public class Shooter {

    private final DcMotorEx leftMotor;   // ShooterL – עם אנקודר, ממנו מודדים
    private final DcMotorEx rightMotor;  // ShooterR – בלי אנקודר
    private final VoltageSensor voltageSensor;

    private double targetVelocity = 0; // ticks לשנייה
    private final InterpolationTable shotTable = new InterpolationTable(ShooterConstants.SHOT_TABLE);
    private boolean reversing = false;  // מצב מיוחד: מסובבים אחורה כדי לשחרר כדור תקוע

    // משתנים של בקר ה-PIDF
    private final ElapsedTime pidTimer = new ElapsedTime();
    private double integral = 0;      // סכום השגיאות לאורך זמן (I)
    private double lastError = 0;     // השגיאה בסיבוב הקודם (בשביל D)

    public Shooter(HardwareMap hardwareMap) {
        leftMotor = hardwareMap.get(DcMotorEx.class, ShooterConstants.SHOOTER_LEFT_MOTOR);
        rightMotor = hardwareMap.get(DcMotorEx.class, ShooterConstants.SHOOTER_RIGHT_MOTOR);

        // הכיוונים מהקוד של הקבוצה. שני המנועים צריכים לסובב את ה-flywheel לאותו כיוון.
        leftMotor.setDirection(ShooterConstants.SHOOTER_LEFT_DIRECTION);
        rightMotor.setDirection(ShooterConstants.SHOOTER_RIGHT_DIRECTION);

        // RUN_WITHOUT_ENCODER = אנחנו שולטים בכוח בעצמנו. האנקודר של ShooterL עדיין נקרא.
        leftMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        leftMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        rightMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // FLOAT = כשמכבים, ה-flywheel מאט לאט ולא נבלם בבת אחת (שומר על המנוע)
        leftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        rightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // חיישן מתח הסוללה (מובנה ב-Hub)
        voltageSensor = hardwareMap.voltageSensor.iterator().next();
    }

    // ---------- פקודות ----------

    /** מתחיל לסובב את ה-flywheel למהירות הירי מ-ShooterConstants. */
    public void spinUp() {
        setTargetVelocity(ShooterConstants.SHOOTER_TARGET_VELOCITY);
    }

    /** מתחיל לסובב את ה-flywheel למהירות שנבחרה (ticks לשנייה) – למשל מהירות אחרת באוטונומי. */
    public void spinUp(double ticksPerSecond) {
        setTargetVelocity(ticksPerSecond);
    }

    /** אם ה-flywheel עומד – מתחיל לסובב למהירות ברירת המחדל. אם כבר מסתובב – לא משנה את היעד. */
    public void ensureSpinning() {
        if (targetVelocity <= 0) {
            spinUp();
        }
    }

    /**
     * משנה את מהירות היעד של שוטר שכבר מסתובב. אם הוא עומד – לא מפעיל אותו.
     * בשונה מ-setTargetVelocity, לא מאפס את הזיכרון של הבקר, ולכן אפשר לקרוא לה בכל סיבוב של הלולאה.
     */
    public void adjustVelocity(double ticksPerSecond) {
        if (targetVelocity > 0 && ticksPerSecond > 0) {
            targetVelocity = ticksPerSecond;
        }
    }

    /**
     * מתאים את המהירות למרחק מה-HIVE, לפי SHOT_TABLE. אם השוטר עומד – לא מפעיל אותו.
     *
     * @param distanceInches המרחק, או NaN אם הוא לא ידוע (ואז המהירות לא משתנה)
     */
    public void adjustForDistance(double distanceInches) {
        if (!Double.isNaN(distanceInches)) {
            adjustVelocity(shotTable.get(distanceInches));
        }
    }

    /** מפעיל את השוטר במהירות שמתאימה למרחק מה-HIVE, לפי SHOT_TABLE. */
    public void spinUpForDistance(double distanceInches) {
        spinUp(shotTable.get(distanceInches));
    }

    /**
     * מסובב את ה-flywheel אחורה בכוח מלא – לשחרור כדור תקוע.
     * נשאר במצב הזה עד שקוראים ל-stop() או ל-spinUp().
     */
    public void reverse() {
        setTargetVelocity(0);
        reversing = true;
        setPower(-1.0);
    }

    /** עוצר את ה-flywheel. */
    public void stop() {
        setTargetVelocity(0);
    }

    /** קובע מהירות יעד ב-ticks לשנייה. הכוח עצמו מתעדכן ב-update(). */
    public void setTargetVelocity(double ticksPerSecond) {
        reversing = false; // כל פקודת מהירות מבטלת את מצב "אחורה"
        if (ticksPerSecond != targetVelocity) {
            // יעד חדש – מאפסים את הזיכרון של הבקר
            integral = 0;
            lastError = 0;
            pidTimer.reset();
        }
        targetVelocity = ticksPerSecond;
        if (targetVelocity <= 0) {
            setPower(0);
        }
    }

    /**
     * בקר PIDF – לקרוא בכל סיבוב של הלולאה.
     *
     *   שגיאה = יעד - מהירות נוכחית
     *   כוח = S + P*שגיאה + I*סכום השגיאות + D*שינוי בשגיאה + F*יעד
     *   ואז: כוח * (מתח אידיאלי / מתח נוכחי)  ← פיצוי מתח
     */
    public void update() {
        if (reversing) {
            return; // במצב "אחורה" הכוח קבוע (-1), אין מה לחשב
        }
        if (targetVelocity <= 0) {
            setPower(0);
            return;
        }

        double dt = Math.max(pidTimer.seconds(), 1e-3); // זמן מאז הסיבוב הקודם, בשניות
        pidTimer.reset();

        double error = targetVelocity - getCurrentVelocity();
        integral += error * dt;
        double derivative = (error - lastError) / dt;
        lastError = error;

        double pidf = ShooterConstants.SHOOTER_P * error
                + ShooterConstants.SHOOTER_I * integral
                + ShooterConstants.SHOOTER_D * derivative
                + ShooterConstants.SHOOTER_F * targetVelocity;

        // Math.max – הגנה: אם החיישן מחזיר מתח נמוך מדי, לא נחלק במספר קטן
        double voltage = Math.max(voltageSensor.getVoltage(), ShooterConstants.SHOOTER_MIN_VOLTAGE);
        double power = (ShooterConstants.SHOOTER_S + pidf) * ShooterConstants.SHOOTER_IDEAL_VOLTAGE / voltage;

        // Range.clip – מגביל את הכוח לטווח 0 עד 1 (ה-flywheel לא מסתובב אחורה)
        setPower(Range.clip(power, 0.0, 1.0));
    }

    // ---------- מידע ----------

    public double getTargetVelocity() {
        return targetVelocity;
    }

    /** המהירות הנוכחית ב-ticks לשנייה (מהאנקודר של ShooterL). */
    public double getCurrentVelocity() {
        return leftMotor.getVelocity();
    }

    /** true אם ה-flywheel מסתובב ומהירותו קרובה מספיק ליעד. */
    public boolean isReady() {
        if (targetVelocity <= 0) {
            return false;
        }
        return Math.abs(getCurrentVelocity() - targetVelocity) <= ShooterConstants.SHOOTER_VELOCITY_TOLERANCE;
    }

    // ---------- Actions ----------

    public Action spinUpAction() {
        return new InstantAction(() -> spinUp());
    }

    public Action spinUpAction(double ticksPerSecond) {
        return new InstantAction(() -> spinUp(ticksPerSecond));
    }

    public Action ensureSpinningAction() {
        return new InstantAction(() -> ensureSpinning());
    }

    public Action stopAction() {
        return new InstantAction(() -> stop());
    }

    /** Action שמחכה עד שהשוטר מוכן (או עד שעובר זמן ה-timeout). */
    public Action waitUntilReadyAction() {
        return new WaitUntilReady();
    }

    /**
     * Action מותאם אישית. Road Runner קורא ל-run() שוב ושוב:
     *   מחזיר true  = "עוד לא סיימתי, תקרא לי שוב"
     *   מחזיר false = "סיימתי"
     *
     * שימו לב: ה-Action הזה רק מחכה. את update() מריץ robot.update() / robot.withUpdates().
     */
    private class WaitUntilReady implements Action {
        private ElapsedTime timer = null;

        @Override
        public boolean run(@NonNull TelemetryPacket packet) {
            if (timer == null) {
                timer = new ElapsedTime(); // מתחילים לספור בפעם הראשונה ש-run() נקרא
            }
            packet.put("shooter target (ticks/s)", targetVelocity);
            packet.put("shooter current (ticks/s)", getCurrentVelocity());

            boolean timedOut = timer.seconds() > ShooterConstants.SHOOTER_SPINUP_TIMEOUT_SEC;
            return !isReady() && !timedOut;
        }
    }

    // ---------- פונקציות עזר ----------

    private double lastPower = Double.NaN;

    private void setPower(double power) {
        // שולחים פקודה למנועים רק אם הכוח השתנה (חוסך זמן בלולאה)
        if (power == lastPower) {
            return;
        }
        lastPower = power;
        leftMotor.setPower(power);
        rightMotor.setPower(power);
    }
}
