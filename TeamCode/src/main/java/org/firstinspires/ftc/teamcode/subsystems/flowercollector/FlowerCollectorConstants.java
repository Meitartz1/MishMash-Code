package org.firstinspires.ftc.teamcode.subsystems.flowercollector;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * הכיול והקבועים של רמפת ה-FLOWER. הלוגיקה נמצאת ב-FlowerCollector.java.
 *
 * ערכים בלי final אפשר לשנות ב-FTC Dashboard תחת FlowerCollectorConstants. השינוי זמני – ערך טוב מעתיקים לכאן.
 */
@Config
public class FlowerCollectorConstants {

    // ---------- חומרה ----------
    /**
     * האם המנגנון מותקן על הרובוט. כרגע לא (2026-12-29).
     * false = הקוד לא מחפש את הסרבו ב-config, וכל הפקודות ל-FLOWER לא עושות כלום.
     * כשהמנגנון יותקן: להחליף ל-true, ולהוסיף את הסרבו ל-Robot Configuration.
     */
    public static final boolean FLOWER_INSTALLED = false;
    public static final String FLOWER_SERVO = "servoflower";
    /** אם הסרבו זז לכיוון ההפוך – להחליף ל-REVERSE. */
    public static final Servo.Direction FLOWER_DIRECTION = Servo.Direction.FORWARD;

    // ---------- מיקום הסרבו, בין 0.0 ל-1.0 ----------
    public static double FLOWER_UP_POSITION = 0.8;    // מהקוד של הקבוצה – רמפה למעלה (נסיעה)
    public static double FLOWER_DOWN_POSITION = 0.34; // מהקוד של הקבוצה – רמפה למטה (איסוף מה-FLOWER)
}
