package org.firstinspires.ftc.teamcode.subsystems;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.InstantAction;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.RobotConstants;

/**
 * מעצור כדורים – סרבו שחוסם או פותח את המעבר מההובלה לשוטר.
 *
 *   סגור – באיסוף (ברירת המחדל), כדי שכדורים לא ייכנסו לשוטר.
 *   פתוח – בירי.
 *
 * סרבו רגיל (לא רציף) זז למיקום בין 0.0 ל-1.0 ונשאר שם.
 */
public class BallStopper {

    private final Servo servo;
    private boolean open = false;
    /** האם כבר שלחנו פקודה לסרבו. עד הפקודה הראשונה הסרבו לא מקבל כוח. */
    private boolean commanded = false;

    public BallStopper(HardwareMap hardwareMap) {
        servo = hardwareMap.get(Servo.class, RobotConstants.STOPPER_SERVO);

        // TODO: אם הסרבו זז לכיוון ההפוך – לשנות ל-REVERSE
        servo.setDirection(Servo.Direction.FORWARD);

        // שימו לב: אין כאן setPosition! סרבו מקבל כוח רק בפקודה הראשונה,
        // וב-init אסור לסרבו לזוז (חוק G403). את המעצור סוגרים ב-start.
    }

    /** פותח את המעבר לשוטר. */
    public void open() {
        if (commanded && open) {
            return; // כבר פתוח – לא שולחים שוב (TeleOp קורא לזה בכל סיבוב)
        }
        servo.setPosition(RobotConstants.STOPPER_OPEN_POSITION);
        open = true;
        commanded = true;
    }

    /** סוגר את המעבר לשוטר. */
    public void close() {
        if (commanded && !open) {
            return; // כבר סגור – לא שולחים שוב
        }
        servo.setPosition(RobotConstants.STOPPER_CLOSED_POSITION);
        open = false;
        commanded = true;
    }

    public boolean isOpen() {
        return open;
    }

    public Action openAction() {
        return new InstantAction(() -> open());
    }

    public Action closeAction() {
        return new InstantAction(() -> close());
    }
}
