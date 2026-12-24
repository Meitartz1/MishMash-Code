package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;

/**
 * קבועים של הרובוט כולו – רק מה שלא שייך למערכת אחת.
 *
 * לכל מערכת יש מחלקת כיול משלה, ליד המחלקה עצמה:
 *   Intake → IntakeConstants,  Shooter → ShooterConstants,  וכן הלאה.
 *   הלוגיקה במחלקה הראשונה, המספרים והשמות בשנייה. רוצים לכוונן? פותחים רק את ה-Constants.
 *
 * {@code @Config} – מאפשר לשנות את הערכים מ-FTC Dashboard (בדפדפן, בכתובת
 * http://192.168.43.1:8080/dash) בזמן שהרובוט רץ, בלי לצרוב מחדש.
 * שימו לב: שינוי ב-Dashboard הוא זמני. ערך טוב שמצאתם – העתיקו לקוד.
 *
 * public static – משתנה ששייך למחלקה עצמה (לא לאובייקט), וכל הקוד יכול לקרוא אותו:
 * RobotConstants.SHOOT_FEED_TIME_SEC
 *
 * final – קבוע שאי אפשר לשנות (משמש לשמות ב-config ולכיווני מנועים).
 *
 * ההנעה: שמות המנועים, הכיוונים והכיול נמצאים ב-MecanumDrive.java וב-PinpointLocalizer.java (Road Runner).
 */
@Config
public class RobotConstants {

    // =====================================================================
    // רצף ירי (Robot.shootAction)
    // =====================================================================
    /** כמה זמן (בשניות) ההובלה דוחפת כדורים לשוטר ברצף ירי אחד (ברירת מחדל). */
    public static double SHOOT_FEED_TIME_SEC = 1.5;
}
