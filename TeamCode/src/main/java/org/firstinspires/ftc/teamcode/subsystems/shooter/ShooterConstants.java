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
    // רק ל-ShooterL יש כבל אנקודר – המהירות נמדדת ממנו, ושני המנועים מקבלים אותו כוח.
    public static final String SHOOTER_LEFT_MOTOR = "ShooterL";  // המנוע עם כבל האנקודר
    public static final String SHOOTER_RIGHT_MOTOR = "ShooterR";
    public static final DcMotorSimple.Direction SHOOTER_LEFT_DIRECTION = DcMotorSimple.Direction.FORWARD;
    public static final DcMotorSimple.Direction SHOOTER_RIGHT_DIRECTION = DcMotorSimple.Direction.FORWARD;

    // ---------- מהירות, ב-ticks לשנייה (כמה "טיקים" האנקודר סופר בשנייה) ----------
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
    /** מתח נמוך מזה נחשב שגיאת חיישן, ולא משמש לחישוב. */
    public static double SHOOTER_MIN_VOLTAGE = 8.0;

    // ---------- סיבוב אחורה ----------
    /** כמה זמן (בשניות) השוטר מסתובב אחורה בלחיצה על D-pad שמאלה (gamepad2). */
    public static double SHOOTER_REVERSE_TIME_SEC = 2.0; // מהקוד של הקבוצה
}
