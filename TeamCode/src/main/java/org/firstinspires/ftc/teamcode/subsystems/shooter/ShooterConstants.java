package org.firstinspires.ftc.teamcode.subsystems.shooter;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * הכיול והקבועים של השוטר. הלוגיקה נמצאת ב-Shooter.java.
 *
 * ערכים בלי final אפשר לשנות ב-FTC Dashboard תחת ShooterConstants. השינוי זמני – ערך טוב מעתיקים לכאן.
 */
@Config
public class ShooterConstants {

    // ---------- חומרה ----------
    // מנוע אחד, וחייב להיות לו כבל אנקודר: ממנו נמדדת המהירות.
    public static final String SHOOTER_MOTOR = "ShooterL"; // TODO: לוודא שזה השם ב-Robot Configuration
    public static final DcMotorSimple.Direction SHOOTER_DIRECTION = DcMotorSimple.Direction.FORWARD; // TODO: לבדוק

    // ---------- מהירות, ב-ticks לשנייה (כמה "טיקים" האנקודר סופר בשנייה) ----------
    /** מהירות היעד ב-ticks לשנייה. */
    public static double SHOOTER_TARGET_VELOCITY = 1680; // מהקוד של הקבוצה (TeleOp)
    /** כמה ticks לשנייה מותר לסטות מהיעד ועדיין להיחשב "מוכן לירי". */
    public static double SHOOTER_VELOCITY_TOLERANCE = 50; // מהקוד של הקבוצה
    /** אחרי כמה שניות מוותרים על ההמתנה למהירות (כדי שהאוטונומי לא ייתקע). */
    public static double SHOOTER_SPINUP_TIMEOUT_SEC = 4.0;

    /**
     * מהירות לפי מרחק: {מרחק באינצ'ים ממרכז הרובוט ל-CELL, מהירות ב-ticks לשנייה}.
     * בין השורות הקוד מחשב לבד (אינטרפולציה). בשימוש ב-TeleOp כשנעולים על ה-HIVE והשוטר פועל, ובכל ירי באוטונומי.
     * הטבלה לא מופיעה ב-Dashboard. משנים אותה כאן.
     */
    // TODO: נמדד עם השוטר הקודם (שני מנועים, בלי הוד). צריך למדוד מחדש.
    // נמדד על הרובוט ב-2026-12-23 עם התוכנית "Shooter Table Tuner".
    // TODO: לבדוק שוב את 27.6 (מהירות גבוהה יותר מ-35.3), ולמדוד גם בין 41 ל-58 ומעבר ל-58.
    public static final double[][] SHOT_TABLE = {
            {27.6, 1530},
            {35.3, 1300},
            {41.2, 1300},
            {58.1, 1790},
    };

    // TODO: המקדמים כוילו לשני מנועים. עם מנוע אחד לבדוק שוב, ולהעלות את F אם המהירות נשארת מתחת ליעד.
    // מקדמי PIDF – מהקוד של הקבוצה. החישוב נעשה בקוד שלנו (Shooter.update).
    public static double SHOOTER_P = 0.065;
    public static double SHOOTER_I = 0;
    public static double SHOOTER_D = 0;
    public static double SHOOTER_F = 0.0007570;
    /** כוח מינימלי שמתגבר על חיכוך. */
    public static double SHOOTER_S = 0.0;
    /** מתח הסוללה שאליו כוילו המקדמים. בסוללה חזקה יותר – הכוח מוקטן בהתאם, ולהפך. */
    public static double SHOOTER_IDEAL_VOLTAGE = 11.5;
    /** מתח נמוך מזה נחשב שגיאת חיישן, ולא משמש לחישוב. */
    public static double SHOOTER_MIN_VOLTAGE = 8.0;

    // ---------- סיבוב אחורה ----------
    /** כמה זמן (בשניות) השוטר מסתובב אחורה בלחיצה על D-pad שמאלה (gamepad2). */
    public static double SHOOTER_REVERSE_TIME_SEC = 2.0; // מהקוד של הקבוצה
}
