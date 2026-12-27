package org.firstinspires.ftc.teamcode.subsystems.hood;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.util.Range;

/**
 * ההוד: סרבו שקובע את זווית הירי.
 *
 * כרגע הוא עובד רק במיקום סרבו (0 עד 1). המרה ממעלות למיקום תתווסף אחרי המדידה עם "Hood Test".
 *
 * הסרבו לא מדווח איפה הוא באמת. getPosition() מחזיר רק את המיקום האחרון שביקשנו.
 */
public class Hood {

    private final ServoImplEx servo;
    private double position = Double.NaN; // NaN = עוד לא ביקשנו שום מיקום

    /** לא מזיז את הסרבו. */
    public Hood(HardwareMap hardwareMap) {
        servo = hardwareMap.get(ServoImplEx.class, HoodConstants.HOOD_SERVO);
    }

    /** מזיז את הסרבו למיקום בין 0 ל-1. הסרבו נוסע לשם במהירות מלאה! */
    public void setPosition(double newPosition) {
        position = Range.clip(newPosition, 0, 1);
        servo.setPosition(position);
        if (!servo.isPwmEnabled()) {
            servo.setPwmEnable();
        }
    }

    /** מפסיק לשלוח פקודה לסרבו. ברוב הסרבואים זה משחרר אותו. */
    public void release() {
        servo.setPwmDisable();
    }

    /** המיקום האחרון שביקשנו, או NaN אם עוד לא ביקשנו. */
    public double getPosition() {
        return position;
    }
}
