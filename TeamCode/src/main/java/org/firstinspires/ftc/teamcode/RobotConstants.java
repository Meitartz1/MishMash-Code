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
    // השמות לקוחים מה-Robot Configuration של הרובוט הנוכחי (הקוד הקודם של הקבוצה).
    // שמות ההנעה (fl, fr, bl, br) וה-Pinpoint (pinpoint) נמצאים ב-MecanumDrive.java
    // וב-PinpointLocalizer.java.
    // מנגנון חדש שעוד לא מחובר לרובוט – להוסיף כאן את השם שלו בהערה עד שיחובר.
    // =====================================================================
    public static final String INTAKE_MOTOR = "intake";
    public static final String TRANSFER_MOTOR = "transfer";
    public static final String SHOOTER_LEFT_MOTOR = "ShooterL";  // המנוע עם כבל האנקודר
    public static final String SHOOTER_RIGHT_MOTOR = "ShooterR";
    public static final String FLOWER_SERVO = "servoflower";
    public static final String STOPPER_SERVO = "stopper";
    public static final String LIMELIGHT = "limelight";

    // =====================================================================
    // איסוף (Intake) – עוצמה בין -1.0 ל-1.0
    // =====================================================================
    public static double INTAKE_POWER = 1.0;          // מהקוד של הקבוצה
    public static double INTAKE_REVERSE_POWER = -0.6; // מהקוד של הקבוצה – להוצאת כדור תקוע
    public static double INTAKE_AUTO_POWER = 0.6;     // מהקוד של הקבוצה – עוצמת איסוף באוטונומי

    // =====================================================================
    // הובלה (Transfer) – עוצמה בין -1.0 ל-1.0
    // =====================================================================
    public static double TRANSFER_FEED_POWER = 1.0;     // מהקוד של הקבוצה – מעביר כדורים לירי
    public static double TRANSFER_REVERSE_POWER = -1.0; // מהקוד של הקבוצה

    // =====================================================================
    // ירי (Shooter) – flywheel עם בקרת מהירות
    // מהירות נמדדת ב-ticks לשנייה (כמה "טיקים" האנקודר סופר בשנייה), כמו בקוד של הקבוצה.
    // רק ל-ShooterL יש כבל אנקודר – המהירות נמדדת ממנו, ושני המנועים מקבלים אותו כוח.
    // =====================================================================
    /** מהירות היעד ב-ticks לשנייה. */
    public static double SHOOTER_TARGET_VELOCITY = 1680; // מהקוד של הקבוצה (TeleOp)
    /** כמה ticks לשנייה מותר לסטות מהיעד ועדיין להיחשב "מוכן לירי". */
    public static double SHOOTER_VELOCITY_TOLERANCE = 50; // מהקוד של הקבוצה
    /** אחרי כמה שניות מוותרים על ההמתנה למהירות (כדי שהאוטונומי לא ייתקע). */
    public static double SHOOTER_SPINUP_TIMEOUT_SEC = 4.0;

    // מקדמי PIDF – מהקוד של הקבוצה. החישוב נעשה בקוד שלנו (Shooter.update).
    public static double SHOOTER_P = 0.065;
    public static double SHOOTER_I = 0;
    public static double SHOOTER_D = 0;
    public static double SHOOTER_F = 0.0007570;
    /** כוח מינימלי שמתגבר על חיכוך. */
    public static double SHOOTER_S = 0.0;
    /** מתח הסוללה שאליו כוילו המקדמים. בסוללה חזקה יותר – הכוח מוקטן בהתאם, ולהפך. */
    public static double SHOOTER_IDEAL_VOLTAGE = 11.5;

    // =====================================================================
    // Flower – סרבו עם רמפה. מיקום סרבו: מספר בין 0.0 ל-1.0
    // =====================================================================
    public static double FLOWER_UP_POSITION = 0.8;    // מהקוד של הקבוצה – רמפה למעלה (נסיעה)
    public static double FLOWER_DOWN_POSITION = 0.34; // מהקוד של הקבוצה – רמפה למטה (איסוף מה-FLOWER)

    // =====================================================================
    // מעצור כדורים – סרבו. מיקום: מספר בין 0.0 ל-1.0
    // =====================================================================
    // בקוד של הקבוצה: "up" = סגור, "down" = פתוח לירי
    public static double STOPPER_CLOSED_POSITION = 0.55; // מהקוד של הקבוצה – חוסם את המעבר לירי
    public static double STOPPER_OPEN_POSITION = 0.4;    // מהקוד של הקבוצה – פתוח לירי

    // =====================================================================
    // רצף ירי
    // =====================================================================
    /** כמה זמן (בשניות) ההובלה דוחפת כדורים לשוטר ברצף ירי אחד (ברירת מחדל). */
    public static double SHOOT_FEED_TIME_SEC = 1.5;
    /** כמה זמן (בשניות) מחכים שהסרבו של המעצור יגיע למקום. */
    public static double STOPPER_MOVE_TIME_SEC = 0.2; // TODO: לכוונן

    // =====================================================================
    // Limelight
    // =====================================================================
    /** מספר ה-pipeline ב-Limelight שמוגדר לזיהוי AprilTags (36h11). */
    public static int LIMELIGHT_APRILTAG_PIPELINE = 0; // מהקוד של הקבוצה

    // כיול ההתקנה של המצלמה – מהקוד של הקבוצה (LimelightTuning)
    /** זווית ההטיה של המצלמה כלפי מעלה, במעלות. */
    public static double CAMERA_PITCH_DEGREES = 30.0;
    /** גובה העדשה מהרצפה, במטרים. */
    public static double CAMERA_LENS_HEIGHT_METERS = 0.31;
    /** גובה ה-AprilTags של ה-CELL מהרצפה, במטרים. */
    public static double HIVE_TAG_HEIGHT_METERS = 1.2722;
    /** מיקום המצלמה ביחס למרכז הרובוט, במטרים (שלילי = אחורה / שמאלה). */
    public static final double CAMERA_FORWARD_METERS = -0.15;
    public static final double CAMERA_RIGHT_METERS = -0.05;
    /** לאן המצלמה מסתכלת, במעלות. 180 = המצלמה פונה לאחור! */
    public static final double CAMERA_YAW_DEGREES = 180.0;
    public static final double CAMERA_ROLL_DEGREES = 0.0;

    /** תמונה ישנה יותר מזה (באלפיות שנייה) לא משמשת לכיוון. */
    public static long LIMELIGHT_MAX_STALENESS_MS = 100;

    // =====================================================================
    // נעילה על ה-HIVE (HiveLock) – כל הערכים הם ניחוש התחלתי. TODO: לכוונן על הרובוט
    // =====================================================================
    /** כוח סיבוב לכל מעלה של שגיאה. גדול מדי = הרובוט מתנדנד, קטן מדי = איטי. */
    public static double AIM_P = 0.015;
    /** בלם: מקטין את הכוח ככל שמסתובבים מהר. להגדיל אם הרובוט עובר את היעד. */
    public static double AIM_D = 0.001;
    /** כוח קבוע שמתגבר על החיכוך. להגדיל אם הרובוט נעצר קצת לפני היעד. */
    public static double AIM_S = 0.08;
    /** כוח הסיבוב המרבי בזמן נעילה. */
    public static double AIM_MAX_POWER = 0.6;
    /** שגיאה (במעלות) שמתחתיה נחשבים "מכוונים". */
    public static double AIM_TOLERANCE_DEGREES = 1.5;
    /** תיקון קבוע אם הכדורים סוטים הצידה, במעלות. חיובי = לירות יותר שמאלה. */
    public static double AIM_OFFSET_DEGREES = 0.0;

    // מיקומי ה-CELLS על המגרש, במטרים – מהקוד של הקבוצה. לא בשימוש (HiveLock מכוון לפי המצלמה).
    // (x, y) במערכת הצירים של ה-Limelight, (0,0) = מרכז המגרש
    // public static double RED_AUDIENCE_CELL_X = 0.4154,  RED_AUDIENCE_CELL_Y = -0.3237;
    // public static double RED_FAR_CELL_X = -0.4154,      RED_FAR_CELL_Y = -0.3237;
    // public static double BLUE_AUDIENCE_CELL_X = 0.4154, BLUE_AUDIENCE_CELL_Y = 0.3241;
    // public static double BLUE_FAR_CELL_X = -0.4154,     BLUE_FAR_CELL_Y = 0.3241;

    // =====================================================================
    // TeleOp – נהיגה
    // =====================================================================
    /** סטיק שזז פחות מזה נחשב "לא זז" (deadband) – מונע זחילה של הרובוט. */
    public static double STICK_DEADBAND = 0.1; // מהקוד של הקבוצה
    /** כמה זמן (בשניות) השוטר מסתובב אחורה בלחיצה על D-pad שמאלה (gamepad2). */
    public static double SHOOTER_REVERSE_TIME_SEC = 2.0; // מהקוד של הקבוצה

    // =====================================================================
    // אוטונומי – מהירות ירי לכל מסלול (ticks לשנייה), מהקוד של הקבוצה
    // =====================================================================
    public static double AUTO_TWO_TIP_SHOOTER_VELOCITY = 1650;
    public static double AUTO_ONE_TIP_SHOOTER_VELOCITY = 1680;
    public static double AUTO_WAIT_FOR_PARTNER_SHOOTER_VELOCITY = 1650;
}
