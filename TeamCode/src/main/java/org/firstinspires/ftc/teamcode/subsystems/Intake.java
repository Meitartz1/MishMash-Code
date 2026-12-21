package org.firstinspires.ftc.teamcode.subsystems;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.InstantAction;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.RobotConstants;

/**
 * מערכת האיסוף – מנוע DC שאוסף כדורי POLLEN מהרצפה.
 *
 * זו התבנית שכל תת-מערכת (subsystem) בפרויקט בנויה לפיה:
 *   1. משתנים    – הרכיבים (מנועים / סרבואים) והמצב הנוכחי.
 *   2. בנאי      – מוצא את הרכיבים ב-hardwareMap ומגדיר אותם. לא מזיז כלום! (חוק G403)
 *   3. פקודות    – פונקציות פשוטות כמו on() / off().
 *   4. Actions   – אותן פקודות בצורה ש-Road Runner מבין, לשימוש באוטונומי ובטלאופ.
 *
 * חוק G407: מותר להחזיק עד 4 כדורים. כשיהיה חיישן לספירת כדורים – נוסיף כאן עצירה אוטומטית.
 */
public class Intake {

    /**
     * enum = רשימה סגורה של אפשרויות. המערכת תמיד באחד המצבים האלה, ורק באחד.
     */
    public enum State {
        OFF,     // כבוי
        INTAKE,  // אוסף פנימה
        REVERSE  // מוציא החוצה (לכדור תקוע)
    }

    // ---------- 1. משתנים ----------
    // private = רק המחלקה הזו יכולה לגעת במשתנה. כך אף אחד לא מפעיל את המנוע "מבחוץ" בטעות.
    private final DcMotorEx motor;
    private State state = State.OFF;

    /** העוצמה של מצב INTAKE. ב-TeleOp: INTAKE_POWER, באוטונומי: INTAKE_AUTO_POWER. */
    private double collectPower = RobotConstants.INTAKE_POWER;

    // ---------- 2. בנאי (constructor) ----------
    // נקרא פעם אחת, כשכותבים: new Intake(hardwareMap)
    public Intake(HardwareMap hardwareMap) {
        // מחפשים מנוע בשם שמוגדר ב-RobotConstants. אם השם לא קיים ב-config – תופיע שגיאה.
        motor = hardwareMap.get(DcMotorEx.class, RobotConstants.INTAKE_MOTOR);

        // הכיוון מהקוד של הקבוצה. אם המנוע מסתובב לכיוון ההפוך – לשנות ל-FORWARD
        motor.setDirection(DcMotorSimple.Direction.REVERSE);

        // FLOAT = כשהעוצמה 0 המנוע מסתובב חופשי (לא בולם)
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // שימו לב: אין כאן setPower! הבנאי רץ ב-init, ושם אסור להזיז כלום (G403).
    }

    // ---------- 3. פקודות ----------
    /** מפעיל את האיסוף פנימה. */
    public void on() {
        setState(State.INTAKE);
    }

    /** מכבה את האיסוף. */
    public void off() {
        setState(State.OFF);
    }

    /** מוציא כדורים החוצה. */
    public void reverse() {
        setState(State.REVERSE);
    }

    /** מחליף בין דולק לכבוי – נוח לכפתור אחד בגיימפד. */
    public void toggle() {
        if (state == State.INTAKE) {
            off();
        } else {
            on();
        }
    }

    /** קובע את העוצמה של מצב האיסוף (למשל עוצמה נמוכה יותר באוטונומי). */
    public void setCollectPower(double power) {
        collectPower = power;
        if (state == State.INTAKE) {
            motor.setPower(collectPower); // אם האיסוף כבר דולק – מעדכנים מיד
        }
    }

    /** קובע מצב ומעדכן את המנוע מיד. */
    public void setState(State newState) {
        // אם המצב לא השתנה – לא שולחים שוב פקודה למנוע (חוסך זמן בלולאה)
        if (newState == state) {
            return;
        }
        state = newState;

        // switch = בוחר מה לעשות לפי הערך של state
        switch (state) {
            case INTAKE:
                motor.setPower(collectPower);
                break;
            case REVERSE:
                motor.setPower(RobotConstants.INTAKE_REVERSE_POWER);
                break;
            case OFF:
            default:
                motor.setPower(0);
                break;
        }
    }

    public State getState() {
        return state;
    }

    // ---------- 4. Actions (ל-Road Runner) ----------
    // InstantAction = פעולה שמתבצעת מיד ומסתיימת. () -> on() אומר "כשהפעולה רצה – תקרא ל-on()".
    public Action onAction() {
        return new InstantAction(() -> on());
    }

    public Action offAction() {
        return new InstantAction(() -> off());
    }

    public Action reverseAction() {
        return new InstantAction(() -> reverse());
    }
}
