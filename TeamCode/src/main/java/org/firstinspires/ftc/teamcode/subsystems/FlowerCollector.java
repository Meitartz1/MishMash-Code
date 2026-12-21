package org.firstinspires.ftc.teamcode.subsystems;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.InstantAction;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.RobotConstants;

/**
 * איסוף מה-FLOWER – סרבו עם רמפה בקצה.
 *
 * הרמפה יורדת מתחת לפתח התחתון של ה-FLOWER, והכדורים מתגלגלים ממנה לתוך הרובוט.
 * חוק G418: מה-FLOWER מותר להוציא רק POLLEN, ורק מהפתח התחתון.
 *
 * בנוי בדיוק כמו BallStopper (ראו הסברים שם).
 */
public class FlowerCollector {

    private final Servo servo;
    private boolean down = false;

    public FlowerCollector(HardwareMap hardwareMap) {
        servo = hardwareMap.get(Servo.class, RobotConstants.FLOWER_SERVO);

        // TODO: אם הסרבו זז לכיוון ההפוך – לשנות ל-REVERSE
        servo.setDirection(Servo.Direction.FORWARD);

        // אין setPosition בבנאי – חוק G403.
    }

    /** מוריד את הרמפה לאיסוף מה-FLOWER. */
    public void down() {
        servo.setPosition(RobotConstants.FLOWER_DOWN_POSITION);
        down = true;
    }

    /** מרים את הרמפה (מצב נסיעה). */
    public void up() {
        servo.setPosition(RobotConstants.FLOWER_UP_POSITION);
        down = false;
    }

    public void toggle() {
        if (down) {
            up();
        } else {
            down();
        }
    }

    public boolean isDown() {
        return down;
    }

    public Action downAction() {
        return new InstantAction(() -> down());
    }

    public Action upAction() {
        return new InstantAction(() -> up());
    }
}
