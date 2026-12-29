package org.firstinspires.ftc.teamcode.subsystems.flowercollector;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.InstantAction;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * איסוף מה-FLOWER – סרבו עם רמפה בקצה.
 *
 * הרמפה יורדת מתחת לפתח התחתון של ה-FLOWER, והכדורים מתגלגלים ממנה לתוך הרובוט.
 * חוק G418: מה-FLOWER מותר להוציא רק POLLEN, ורק מהפתח התחתון.
 *
 * בנוי בדיוק כמו BallStopper (ראו הסברים שם).
 *
 * אפשר לכבות את כל המנגנון עם FLOWER_INSTALLED ב-FlowerCollectorConstants.
 */
public class FlowerCollector {

    private final Servo servo; // null = המנגנון לא מותקן
    private boolean down = false;
    /** האם כבר שלחנו פקודה לסרבו. עד הפקודה הראשונה הסרבו לא מקבל כוח. */
    private boolean commanded = false;

    public FlowerCollector(HardwareMap hardwareMap) {
        if (!FlowerCollectorConstants.FLOWER_INSTALLED) {
            servo = null;
            return;
        }
        servo = hardwareMap.get(Servo.class, FlowerCollectorConstants.FLOWER_SERVO);

        // הכיוון מוגדר ב-FlowerCollectorConstants
        servo.setDirection(FlowerCollectorConstants.FLOWER_DIRECTION);

        // אין setPosition בבנאי – חוק G403.
    }

    /** מוריד את הרמפה לאיסוף מה-FLOWER. */
    public void down() {
        if (servo == null || (commanded && down)) {
            return; // לא מותקן, או כבר למטה – לא שולחים שוב (TeleOp קורא לזה כל עוד הכפתור לחוץ)
        }
        servo.setPosition(FlowerCollectorConstants.FLOWER_DOWN_POSITION);
        down = true;
        commanded = true;
    }

    /** מרים את הרמפה (מצב נסיעה). */
    public void up() {
        if (servo == null || (commanded && !down)) {
            return; // לא מותקן, או כבר למעלה – לא שולחים שוב
        }
        servo.setPosition(FlowerCollectorConstants.FLOWER_UP_POSITION);
        down = false;
        commanded = true;
    }

    public void toggle() {
        if (down) {
            up();
        } else {
            down();
        }
    }

    /** האם המנגנון מותקן על הרובוט. */
    public boolean isInstalled() {
        return servo != null;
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
