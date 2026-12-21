package org.firstinspires.ftc.teamcode.subsystems;

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.InstantAction;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.RobotConstants;

/**
 * השוטר – flywheel עם שני מנועי DC ובקרת מהירות (velocity).
 *
 * איך זה עובד:
 *   - אנחנו לא אומרים למנוע "תן 80% כוח", אלא "תסתובב בדיוק X סיבובים בדקה".
 *   - ה-Hub מודד את המהירות עם האנקודר ומתקן את הכוח בעצמו (בקר PIDF) – גם כשהסוללה נחלשת.
 *   - יורים רק כשהמהירות קרובה ליעד (isReady), כדי שכל כדור יעוף לאותו מקום.
 *
 * בעתיד: hood מתכוונן (זווית ירי) – יתווסף כאן כסרבו נוסף.
 */
public class Shooter {

    private final DcMotorEx leftMotor;
    private final DcMotorEx rightMotor;

    private double targetRpm = 0;

    // שומרים את מקדמי ה-PIDF האחרונים ששלחנו, כדי לשלוח מחדש רק כשמשנים אותם ב-Dashboard
    // NaN = "אין ערך עדיין", כדי שבפעם הראשונה המקדמים תמיד יישלחו
    private double lastP = Double.NaN, lastI = Double.NaN, lastD = Double.NaN, lastF = Double.NaN;

    public Shooter(HardwareMap hardwareMap) {
        leftMotor = hardwareMap.get(DcMotorEx.class, RobotConstants.SHOOTER_LEFT_MOTOR);
        rightMotor = hardwareMap.get(DcMotorEx.class, RobotConstants.SHOOTER_RIGHT_MOTOR);

        // TODO: שני המנועים צריכים לסובב את ה-flywheel לאותו כיוון.
        //       בדרך כלל אחד מהם הפוך (REVERSE) כי הם מותקנים זה מול זה.
        leftMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        rightMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        // RUN_USING_ENCODER = המנוע משתמש באנקודר כדי לשמור על מהירות
        // TODO: שני המנועים צריכים כבל אנקודר מחובר ל-Hub
        leftMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // FLOAT = כשמכבים, ה-flywheel מאט לאט ולא נבלם בבת אחת (שומר על המנוע)
        leftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        rightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        applyPidfIfChanged();
    }

    // ---------- פקודות ----------

    /** מתחיל לסובב את ה-flywheel למהירות הירי מ-RobotConstants. */
    public void spinUp() {
        setTargetRpm(RobotConstants.SHOOTER_TARGET_RPM);
    }

    /** עוצר את ה-flywheel. */
    public void stop() {
        setTargetRpm(0);
    }

    /** קובע מהירות יעד בסיבובים לדקה. */
    public void setTargetRpm(double rpm) {
        targetRpm = rpm;
        double ticksPerSecond = rpmToTicksPerSecond(rpm);
        leftMotor.setVelocity(ticksPerSecond);
        rightMotor.setVelocity(ticksPerSecond);
    }

    /**
     * צריך לקרוא לפונקציה הזו בכל סיבוב של הלולאה.
     * היא שולחת מחדש את מקדמי ה-PIDF אם שיניתם אותם ב-Dashboard.
     */
    public void update() {
        applyPidfIfChanged();
    }

    // ---------- מידע ----------

    public double getTargetRpm() {
        return targetRpm;
    }

    /** המהירות הנוכחית (ממוצע של שני המנועים) בסיבובים לדקה. */
    public double getCurrentRpm() {
        double average = (leftMotor.getVelocity() + rightMotor.getVelocity()) / 2.0;
        return ticksPerSecondToRpm(average);
    }

    /** true אם ה-flywheel מסתובב ומהירותו קרובה מספיק ליעד. */
    public boolean isReady() {
        if (targetRpm <= 0) {
            return false;
        }
        return Math.abs(getCurrentRpm() - targetRpm) <= RobotConstants.SHOOTER_RPM_TOLERANCE;
    }

    // ---------- Actions ----------

    public Action spinUpAction() {
        return new InstantAction(() -> spinUp());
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
     */
    private class WaitUntilReady implements Action {
        private ElapsedTime timer = null;

        @Override
        public boolean run(@NonNull TelemetryPacket packet) {
            if (timer == null) {
                timer = new ElapsedTime(); // מתחילים לספור בפעם הראשונה ש-run() נקרא
            }
            update();
            packet.put("shooter target RPM", targetRpm);
            packet.put("shooter current RPM", getCurrentRpm());

            boolean timedOut = timer.seconds() > RobotConstants.SHOOTER_SPINUP_TIMEOUT_SEC;
            return !isReady() && !timedOut;
        }
    }

    // ---------- פונקציות עזר ----------

    private void applyPidfIfChanged() {
        double p = RobotConstants.SHOOTER_P;
        double i = RobotConstants.SHOOTER_I;
        double d = RobotConstants.SHOOTER_D;
        double f = RobotConstants.SHOOTER_F;
        if (p != lastP || i != lastI || d != lastD || f != lastF) {
            leftMotor.setVelocityPIDFCoefficients(p, i, d, f);
            rightMotor.setVelocityPIDFCoefficients(p, i, d, f);
            lastP = p;
            lastI = i;
            lastD = d;
            lastF = f;
        }
    }

    private static double rpmToTicksPerSecond(double rpm) {
        return rpm * RobotConstants.SHOOTER_TICKS_PER_REV / 60.0;
    }

    private static double ticksPerSecondToRpm(double ticksPerSecond) {
        return ticksPerSecond * 60.0 / RobotConstants.SHOOTER_TICKS_PER_REV;
    }
}
