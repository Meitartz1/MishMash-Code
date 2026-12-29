package org.firstinspires.ftc.teamcode.subsystems.turret;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * הכיול והקבועים של הצריח. הלוגיקה נמצאת ב-Turret.java.
 *
 * זוויות: 0 = הצריח פונה אחורה, הפוך מכיוון האיסוף. חיובי = נגד כיוון השעון במבט מלמעלה, כמו ב-Road Runner.
 * ערכים בלי final אפשר לשנות ב-FTC Dashboard תחת TurretConstants. השינוי זמני – ערך טוב מעתיקים לכאן.
 */
@Config
public class TurretConstants {

    // ---------- חומרה ----------
    public static final String TURRET_MOTOR = "turret"; // TODO: לוודא שזה השם ב-Robot Configuration
    /** סיבוב ביד נגד כיוון השעון (במבט מלמעלה) חייב להגדיל את הזווית. אם היא קטנה – להחליף ל-REVERSE. */
    public static final DcMotorSimple.Direction TURRET_DIRECTION = DcMotorSimple.Direction.FORWARD;

    /** כמה טיקים האנקודר סופר בסיבוב אחד של ציר המנוע: goBILDA 5203, 435RPM (תמסורת 13.7). */
    public static final double MOTOR_TICKS_PER_REVOLUTION = 384.5;
    /** גלגל של 24 שיניים מסובב גלגל של 96: המנוע מסתובב 4 פעמים על כל סיבוב של הצריח. */
    public static final double GEAR_RATIO = 96.0 / 24.0;
    /** כמה טיקים יש במעלה אחת של הצריח (בערך 4.27). */
    public static final double TICKS_PER_DEGREE = MOTOR_TICKS_PER_REVOLUTION * GEAR_RATIO / 360.0;

    /** לאן הצריח פונה ב-0, ביחס לחזית הרובוט (האיסוף). 180 = אחורה. */
    public static final double ZERO_DIRECTION_DEGREES = 180;
    /** איפה ציר הצריח ביחס למרכז הרובוט, באינצ'ים. שלילי = מאחורי המרכז (48 מ"מ). לרוחב הוא בדיוק באמצע. */
    public static final double TURRET_FORWARD_INCHES = -48 / 25.4;

    // ---------- גבולות תנועה, במעלות ----------
    // החלטת הצוות: 180 מעלות לכל צד, כלומר הצריח מגיע לכל כיוון. כשהיעד עובר את כיוון האיסוף,
    // הצריח עושה סיבוב כמעט שלם לצד השני, כדי שהכבלים לא יסתבכו.
    // TODO: לוודא ביד עם "Turret Test" שאין מעצור או כבל שנמתח לפני 180. אם יש – להקטין!
    /** הגבול עם כיוון השעון. */
    public static double MIN_DEGREES = -180;
    /** הגבול נגד כיוון השעון. */
    public static double MAX_DEGREES = 180;
    /** כמה שניות קדימה בודקים אם הצריח יעבור את הגבול. להגדיל אם הוא מחליק אל המעצור. */
    public static double LIMIT_LOOKAHEAD_SEC = 0.08;

    // ---------- בקר המיקום ----------
    // הערכים נבחרו בסימולציה (2026-12-29), אחרי שעל הרובוט הצריח היה איטי ונעצר 3 עד 5 מעלות לפני היעד.
    // TODO: לאשר על הרובוט. רועד בעמידה – להקטין את S. עובר את היעד – להגדיל את D.
    /** כוח לכל מעלה של שגיאה. גדול מדי = הצריח מתנדנד. */
    public static double TURRET_P = 0.025;
    /** בלם: מקטין את הכוח ככל שהצריח מסתובב מהר. להגדיל אם הוא עובר את היעד. */
    public static double TURRET_D = 0.0015;
    /** כוח קבוע שמתגבר על החיכוך. להגדיל אם הצריח נעצר לפני היעד. */
    public static double TURRET_S = 0.10;
    /** כוח לכל מעלה לשנייה של מהירות היעד, כדי לא לפגר כשהרובוט מסתובב. בכוח מלא הצריח עושה בערך 652. */
    public static double TURRET_F = 1.0 / 652;
    /** יעד מהיר מזה (מעלות לשנייה) נחשב "זז", ואז הצריח עוקב ברצף ולא נח. */
    public static double MOVING_TARGET_SPEED = 10;
    /** הכוח המרבי. להוריד ל-0.3 כשבודקים שינוי מכני, כי העצירה בתקיעה כבויה. */
    public static double TURRET_MAX_POWER = 0.6;

    /** שגיאה (במעלות) שמתחתיה הצריח נחשב מכוון. רק כשעוברים אותה הוא מתחיל לתקן שוב. */
    public static double TOLERANCE_DEGREES = 1.5;
    /** כשהשגיאה יורדת מתחת לזה הצריח מפסיק לתקן ונח. חייב להיות קטן מ-TOLERANCE_DEGREES. */
    public static double SETTLED_DEGREES = 0.7;
    /** מהירות (מעלות לשנייה) שמתחתיה הצריח נחשב עומד. */
    public static double MAX_READY_SPEED = 20;

    // ---------- הגנה: הצריח תקוע, או שכבל האנקודר מנותק ----------
    /**
     * false = הצריח ממשיך לנסות תמיד, גם כשהוא תקוע, ולא מתריע על תקלה (החלטת הצוות, 2026-12-29).
     * זהירות: כשזה כבוי ואנקודר הצריח מתנתק, הצריח יסתובב בלי לעצור, גם מעבר לגבולות!
     * true = עוצר את המנוע ומתריע.
     */
    public static boolean STALL_STOP_ENABLED = false;
    /** בודקים תקיעה רק כשהכוח גדול מזה. */
    public static double STALL_MIN_POWER = 0.12;
    /** אם בזמן הזה (בשניות) הצריח לא זז לכיוון הנכון לפחות STALL_MIN_MOVE_DEGREES – עוצרים. */
    public static double STALL_TIME_SEC = 0.3;
    public static double STALL_MIN_MOVE_DEGREES = 1.0;
}
