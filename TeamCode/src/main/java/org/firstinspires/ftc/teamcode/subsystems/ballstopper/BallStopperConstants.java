package org.firstinspires.ftc.teamcode.subsystems.ballstopper;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * הכיול והקבועים של מעצור הכדורים. הלוגיקה נמצאת ב-BallStopper.java.
 *
 * ערכים בלי final אפשר לשנות ב-FTC Dashboard תחת BallStopperConstants. השינוי זמני – ערך טוב מעתיקים לכאן.
 */
@Config
public class BallStopperConstants {

    // ---------- חומרה ----------
    public static final String STOPPER_SERVO = "stopper";
    /** אם הסרבו זז לכיוון ההפוך – להחליף ל-REVERSE. */
    public static final Servo.Direction STOPPER_DIRECTION = Servo.Direction.FORWARD;

    // ---------- מיקום הסרבו, בין 0.0 ל-1.0 ----------
    // בקוד של הקבוצה: "up" = סגור, "down" = פתוח לירי
    public static double STOPPER_CLOSED_POSITION = 0.55; // מהקוד של הקבוצה – חוסם את המעבר לירי
    public static double STOPPER_OPEN_POSITION = 0.4;    // מהקוד של הקבוצה – פתוח לירי

    // ---------- זמנים ----------
    /** כמה זמן (בשניות) מחכים שהסרבו של המעצור יגיע למקום. */
    public static double STOPPER_MOVE_TIME_SEC = 0.2; // TODO: לכוונן
}
