package org.firstinspires.ftc.teamcode.subsystems;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.InstantAction;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.RobotConstants;

/**
 * מערכת ההובלה – מנוע DC שמעביר כדורים מהאיסוף אל השוטר.
 * בנויה בדיוק כמו Intake (ראו הסברים שם).
 *
 * ההובלה עובדת יחד עם המעצור (BallStopper):
 *   - באיסוף: המעצור סגור, ההובלה יכולה לרוץ ולאסוף כדורים עד המעצור.
 *   - בירי:   המעצור פתוח, ההובלה דוחפת את הכדורים לשוטר.
 */
public class Transfer {

    public enum State {
        OFF,
        FEED,    // מעביר כדורים לכיוון השוטר
        REVERSE  // מחזיר כדורים אחורה
    }

    private final DcMotorEx motor;
    private State state = State.OFF;

    public Transfer(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, RobotConstants.TRANSFER_MOTOR);

        // הכיוון מהקוד של הקבוצה. אם המנוע מסתובב לכיוון ההפוך – לשנות ל-REVERSE
        motor.setDirection(DcMotorSimple.Direction.FORWARD);

        // BRAKE = כשהעוצמה 0 המנוע בולם, כדי שכדורים לא יתגלגלו לבד לשוטר
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public void feed() {
        setState(State.FEED);
    }

    public void off() {
        setState(State.OFF);
    }

    public void reverse() {
        setState(State.REVERSE);
    }

    public void setState(State newState) {
        // אם המצב לא השתנה – לא שולחים שוב פקודה למנוע
        if (newState == state) {
            return;
        }
        state = newState;
        switch (state) {
            case FEED:
                motor.setPower(RobotConstants.TRANSFER_FEED_POWER);
                break;
            case REVERSE:
                motor.setPower(RobotConstants.TRANSFER_REVERSE_POWER);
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

    public Action feedAction() {
        return new InstantAction(() -> feed());
    }

    public Action offAction() {
        return new InstantAction(() -> off());
    }

    public Action reverseAction() {
        return new InstantAction(() -> reverse());
    }
}
