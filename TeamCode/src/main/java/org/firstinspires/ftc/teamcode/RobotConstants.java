package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;

/**
 * כל המספרים והשמות של הרובוט במקום אחד.
 *
 * למה? כדי שלא נצטרך לחפש מספרים בתוך הקוד. רוצים לשנות מהירות ירי או מיקום סרבו?
 * משנים רק כאן.
 *
 * {@code @Config} – מאפשר לשנות את הערכים מ-FTC Dashboard (בדפדפן, בכתובת
 * http://192.168.43.1:8080/dash) בזמן שהרובוט רץ, בלי לצרוב מחדש.
 * שימו לב: שינוי ב-Dashboard הוא זמני. ערך טוב שמצאתם – העתיקו לכאן.
 *
 * public static – משתנה ששייך למחלקה עצמה (לא לאובייקט), וכל הקוד יכול לקרוא אותו:
 * RobotConstants.INTAKE_POWER
 *
 * final – קבוע שאי אפשר לשנות (משמש לשמות ב-config, שלא אמורים להשתנות בזמן ריצה).
 */
@Config
public class RobotConstants {

    // =====================================================================
    // שמות רכיבים ב-Robot Configuration
    // TODO: לשנות לשמות המדויקים שמופיעים ב-Robot Configuration על ה-Control Hub
    // (שמות ההנעה וה-Pinpoint נמצאים ב-MecanumDrive.java וב-PinpointLocalizer.java)
    // =====================================================================
    public static final String INTAKE_MOTOR = "intake";
    public static final String TRANSFER_MOTOR = "transfer";
    public static final String SHOOTER_LEFT_MOTOR = "shooterLeft";
    public static final String SHOOTER_RIGHT_MOTOR = "shooterRight";
    public static final String FLOWER_SERVO = "flower";
    public static final String STOPPER_SERVO = "stopper";
    public static final String LIMELIGHT = "limelight";

    // =====================================================================
    // איסוף (Intake) – עוצמה בין -1.0 ל-1.0
    // =====================================================================
    public static double INTAKE_POWER = 1.0;          // TODO: לכוונן
    public static double INTAKE_REVERSE_POWER = -0.6; // TODO: לכוונן – להוצאת כדור תקוע

    // =====================================================================
    // הובלה (Transfer) – עוצמה בין -1.0 ל-1.0
    // =====================================================================
    public static double TRANSFER_FEED_POWER = 1.0;     // TODO: לכוונן – מעביר כדורים לירי
    public static double TRANSFER_REVERSE_POWER = -0.5; // TODO: לכוונן

    // =====================================================================
    // ירי (Shooter) – flywheel עם בקרת מהירות
    // =====================================================================
    /** כמה "טיקים" האנקודר סופר בסיבוב אחד של המנוע. 28 = מנוע goBILDA/REV בלי תיבת הילוכים. */
    public static double SHOOTER_TICKS_PER_REV = 28; // TODO: לבדוק לפי סוג המנוע
    /** מהירות היעד בסיבובים לדקה (RPM). */
    public static double SHOOTER_TARGET_RPM = 3500;  // TODO: לכוונן לפי מרחק הירי
    /** כמה RPM מותר לסטות מהיעד ועדיין להיחשב "מוכן לירי". */
    public static double SHOOTER_RPM_TOLERANCE = 100; // TODO: לכוונן
    /** אחרי כמה שניות מוותרים על ההמתנה למהירות (כדי שהאוטונומי לא ייתקע). */
    public static double SHOOTER_SPINUP_TIMEOUT_SEC = 2.0;

    // מקדמי PIDF לבקרת המהירות (רצים על ה-Hub עצמו)
    // TODO: לכייל עם FTC Dashboard – קודם F, אחר כך P
    public static double SHOOTER_P = 10;
    public static double SHOOTER_I = 0;
    public static double SHOOTER_D = 0;
    public static double SHOOTER_F = 14;

    // =====================================================================
    // Flower – סרבו עם רמפה. מיקום סרבו: מספר בין 0.0 ל-1.0
    // =====================================================================
    public static double FLOWER_UP_POSITION = 0.2;   // TODO: לכוונן – רמפה למעלה (נסיעה)
    public static double FLOWER_DOWN_POSITION = 0.8; // TODO: לכוונן – רמפה למטה (איסוף מה-FLOWER)

    // =====================================================================
    // מעצור כדורים – סרבו. מיקום: מספר בין 0.0 ל-1.0
    // =====================================================================
    public static double STOPPER_CLOSED_POSITION = 0.3; // TODO: לכוונן – חוסם את המעבר לירי
    public static double STOPPER_OPEN_POSITION = 0.7;   // TODO: לכוונן – פתוח לירי

    // =====================================================================
    // רצף ירי
    // =====================================================================
    /** כמה זמן (בשניות) ההובלה דוחפת כדורים לשוטר ברצף ירי אחד. */
    public static double SHOOT_FEED_TIME_SEC = 1.5; // TODO: לכוונן – מספיק ל-4 כדורים
    /** כמה זמן (בשניות) מחכים שהסרבו של המעצור יגיע למקום. */
    public static double STOPPER_MOVE_TIME_SEC = 0.2; // TODO: לכוונן

    // =====================================================================
    // Limelight
    // =====================================================================
    /** מספר ה-pipeline ב-Limelight שמוגדר לזיהוי AprilTags (36h11). */
    public static int LIMELIGHT_APRILTAG_PIPELINE = 0; // TODO: לבדוק בממשק של ה-Limelight

    // =====================================================================
    // TeleOp – נהיגה
    // =====================================================================
    /** עוצמת נסיעה במצב איטי (כשלוחצים על ההדק הימני של gamepad1). */
    public static double SLOW_MODE_MULTIPLIER = 0.4; // TODO: לכוונן לפי הנהג
}
