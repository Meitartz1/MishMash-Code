package org.firstinspires.ftc.teamcode.subsystems.turret;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

/**
 * הצריח: מסובב את השוטר ואת המצלמה ביחס לגוף הרובוט.
 *
 * זוויות: 0 = קדימה (לכיוון האיסוף), חיובי = שמאלה, שלילי = ימינה.
 *
 * איך משתמשים:
 *   turret.zeroHere();            // פעם אחת, כשהצריח פונה בדיוק קדימה
 *   turret.setTargetDegrees(30);  // לאן לפנות
 *   turret.update();              // בכל סיבוב של הלולאה – בלי זה הצריח לא זז
 *
 * האנקודר סופר רק כמה זזנו, ולא יודע איפה הצריח באמת. לכן מישהו צריך להציב אותו קדימה
 * ולקרוא ל-zeroHere(). אסור לקרוא לה בין האוטונומי ל-TeleOp, כי אז הצריח כבר לא פונה קדימה!
 */
public class Turret {

    private final DcMotorEx motor;

    private boolean active = false;    // false = המנוע לא מקבל כוח
    private boolean fault = false;     // הצריח נתקע, זז הפוך, או שהאנקודר לא עובד
    private boolean reachable = true;  // האם היעד המבוקש בתוך הגבולות
    private boolean settled = false;   // הגענו ליעד והצריח נח
    private double targetDegrees = 0;

    // לזיהוי תקיעה
    private final ElapsedTime stallTimer = new ElapsedTime();
    private double stallStartDegrees = 0;
    private double stallDirection = 0;

    public Turret(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, TurretConstants.TURRET_MOTOR);
        motor.setDirection(TurretConstants.TURRET_DIRECTION);
        // RUN_WITHOUT_ENCODER = אנחנו שולטים בכוח בעצמנו. האנקודר עדיין נקרא, והספירה שלו לא מתאפסת.
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    // ---------- פקודות ----------

    /** קובע שהכיוון הנוכחי הוא 0. לקרוא רק כשהצריח פונה בדיוק קדימה. לא מזיז את הצריח. */
    public void zeroHere() {
        stop();
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        targetDegrees = 0;
    }

    /**
     * קובע לאן הצריח יפנה. אפשר לתת כל זווית: 350 ו- -10 הם אותו כיוון.
     * אם הכיוון מחוץ לגבולות, הצריח הולך לגבול הקרוב אליו ו-isReachable() מחזיר false.
     */
    public void setTargetDegrees(double degrees) {
        double inRange = findInRange(degrees);
        reachable = !Double.isNaN(inRange);
        if (reachable) {
            targetDegrees = inRange;
        } else {
            // הגבול הקרוב למקום הנוכחי, כדי שהצריח לא יסתובב את כל הטווח סתם
            double angle = getDegrees();
            boolean closerToMin = angle - TurretConstants.MIN_DEGREES < TurretConstants.MAX_DEGREES - angle;
            targetDegrees = closerToMin ? TurretConstants.MIN_DEGREES : TurretConstants.MAX_DEGREES;
        }
        if (!active && !fault) {
            active = true;
            settled = false;
            restartStallCheck();
        }
    }

    /** עוצר ומחזיק בבלימה. */
    public void stop() {
        active = false;
        motor.setPower(0);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    /** משחרר את המנוע, כדי שיהיה אפשר לסובב ביד. מנקה גם תקלה. */
    public void release() {
        stop();
        fault = false;
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
    }

    /** בקר המיקום. לקרוא בכל סיבוב של הלולאה. */
    public void update() {
        if (!active) {
            return;
        }

        double angle = getDegrees();
        double error = targetDegrees - angle;

        // כמו ב-HiveLock: כשהגענו נחים, ומתחילים לתקן שוב רק כשהשגיאה גדלה. זה מונע רעידה.
        if (Math.abs(error) <= TurretConstants.SETTLED_DEGREES) {
            settled = true;
        } else if (Math.abs(error) > TurretConstants.TOLERANCE_DEGREES) {
            settled = false;
        }

        double power = 0;
        if (!settled) {
            // P: כוח לפי גודל השגיאה. D: בלם לפי המהירות. S: מתגבר על החיכוך.
            power = TurretConstants.TURRET_P * error
                    - TurretConstants.TURRET_D * getVelocity()
                    + TurretConstants.TURRET_S * Math.signum(error);
            power = Range.clip(power, -TurretConstants.TURRET_MAX_POWER, TurretConstants.TURRET_MAX_POWER);
        }

        // הגנה: מעבר לגבול מותר רק לחזור פנימה
        boolean pushingOut = (angle >= TurretConstants.MAX_DEGREES && power > 0)
                || (angle <= TurretConstants.MIN_DEGREES && power < 0);
        if (pushingOut) {
            power = 0;
        }

        if (isStalled(angle, power)) {
            fault = true;
            stop();
            return;
        }
        motor.setPower(power);
    }

    // ---------- מידע ----------

    /** הזווית הנוכחית של הצריח ביחס לגוף הרובוט. */
    public double getDegrees() {
        return motor.getCurrentPosition() / TurretConstants.TICKS_PER_DEGREE;
    }

    /** מהירות הסיבוב, במעלות לשנייה. */
    public double getVelocity() {
        return motor.getVelocity() / TurretConstants.TICKS_PER_DEGREE;
    }

    /** היעד בפועל, אחרי הגבלה לתחום המותר. */
    public double getTargetDegrees() {
        return targetDegrees;
    }

    /** false אם הכיוון שביקשנו מחוץ לגבולות, והצריח עומד בגבול במקום זה. */
    public boolean isReachable() {
        return reachable;
    }

    /** true אם הצריח נתקע או שהאנקודר לא עובד. המנוע כבוי עד release(). */
    public boolean hasFault() {
        return fault;
    }

    /** true אם הצריח פונה לכיוון שביקשנו ועומד. */
    public boolean isOnTarget() {
        return active && reachable
                && Math.abs(targetDegrees - getDegrees()) <= TurretConstants.TOLERANCE_DEGREES
                && Math.abs(getVelocity()) <= TurretConstants.MAX_READY_SPEED;
    }

    // ---------- פונקציות עזר ----------

    /** מחפש זווית שהיא אותו כיוון ונמצאת בתוך הגבולות. NaN אם אין כזו. */
    private static double findInRange(double degrees) {
        double angle = Math.IEEEremainder(degrees, 360); // בין 180- ל-180
        for (double candidate : new double[]{angle, angle + 360, angle - 360}) {
            if (candidate >= TurretConstants.MIN_DEGREES && candidate <= TurretConstants.MAX_DEGREES) {
                return candidate;
            }
        }
        return Double.NaN;
    }

    /** true אם נותנים כוח כבר STALL_TIME_SEC שניות והצריח לא זז, או זז לכיוון ההפוך מהכוח. */
    private boolean isStalled(double angle, double power) {
        double direction = Math.signum(power);
        // כפול הכיוון: חיובי רק אם הצריח זז לאן שהכוח דוחף אותו
        double progress = (angle - stallStartDegrees) * direction;
        if (Math.abs(power) < TurretConstants.STALL_MIN_POWER
                || direction != stallDirection
                || progress >= TurretConstants.STALL_MIN_MOVE_DEGREES) {
            stallDirection = direction;
            stallStartDegrees = angle;
            stallTimer.reset();
            return false;
        }
        return stallTimer.seconds() > TurretConstants.STALL_TIME_SEC;
    }

    private void restartStallCheck() {
        stallStartDegrees = getDegrees();
        stallTimer.reset();
    }
}
