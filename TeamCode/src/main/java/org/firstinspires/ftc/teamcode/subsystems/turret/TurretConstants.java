package org.firstinspires.ftc.teamcode.subsystems.turret;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * הכיול והקבועים של הצריח. הלוגיקה נמצאת ב-Turret.java.
 *
 * זוויות: 0 = הצריח פונה קדימה (לכיוון האיסוף). חיובי = שמאלה, כמו ב-Road Runner.
 * ערכים בלי final אפשר לשנות ב-FTC Dashboard תחת TurretConstants. השינוי זמני – ערך טוב מעתיקים לכאן.
 */
@Config
public class TurretConstants {

    // ---------- חומרה ----------
    public static final String TURRET_MOTOR = "turret"; // TODO: לוודא שזה השם ב-Robot Configuration
    /** אם סיבוב ביד שמאלה מקטין את הזווית במסך – להחליף ל-REVERSE. */
    public static final DcMotorSimple.Direction TURRET_DIRECTION = DcMotorSimple.Direction.FORWARD; // TODO: לבדוק

    /** כמה טיקים האנקודר סופר בסיבוב אחד של ציר המנוע: goBILDA 5203, 435RPM (תמסורת 13.7). */
    public static final double MOTOR_TICKS_PER_REVOLUTION = 384.5;
    /** גלגל של 24 שיניים מסובב גלגל של 96: המנוע מסתובב 4 פעמים על כל סיבוב של הצריח. */
    public static final double GEAR_RATIO = 96.0 / 24.0;
    /** כמה טיקים יש במעלה אחת של הצריח (בערך 4.27). */
    public static final double TICKS_PER_DEGREE = MOTOR_TICKS_PER_REVOLUTION * GEAR_RATIO / 360.0;

    // ---------- גבולות תנועה, במעלות ----------
    // TODO: למדוד עם התוכנית "Turret Test" ולעדכן! 45 הוא ערך זמני ובטוח, לא הטווח האמיתי.
    // להשאיר 5 מעלות לפחות לפני המעצור המכני בכל צד.
    /** הגבול ימינה. */
    public static double MIN_DEGREES = -45;
    /** הגבול שמאלה. */
    public static double MAX_DEGREES = 45;

    // ---------- בקר המיקום ----------
    // TODO: כל הערכים הם ניחוש התחלתי – לכוונן על הרובוט
    /** כוח לכל מעלה של שגיאה. גדול מדי = הצריח מתנדנד. */
    public static double TURRET_P = 0.015;
    /** בלם: מקטין את הכוח ככל שהצריח מסתובב מהר. להגדיל אם הוא עובר את היעד. */
    public static double TURRET_D = 0.001;
    /** כוח קבוע שמתגבר על החיכוך. להגדיל אם הצריח נעצר לפני היעד. */
    public static double TURRET_S = 0.04;
    /** הכוח המרבי. נמוך בכוונה לבדיקות הראשונות. */
    public static double TURRET_MAX_POWER = 0.3;

    /** שגיאה (במעלות) שמתחתיה הצריח נחשב מכוון. רק כשעוברים אותה הוא מתחיל לתקן שוב. */
    public static double TOLERANCE_DEGREES = 1.5;
    /** כשהשגיאה יורדת מתחת לזה הצריח מפסיק לתקן ונח. חייב להיות קטן מ-TOLERANCE_DEGREES. */
    public static double SETTLED_DEGREES = 0.7;
    /** מהירות (מעלות לשנייה) שמתחתיה הצריח נחשב עומד. */
    public static double MAX_READY_SPEED = 20;

    // ---------- הגנה: הצריח תקוע, או שכבל האנקודר מנותק ----------
    /** בודקים תקיעה רק כשהכוח גדול מזה. */
    public static double STALL_MIN_POWER = 0.12;
    /** אם בזמן הזה (בשניות) הצריח לא זז לכיוון הנכון לפחות STALL_MIN_MOVE_DEGREES – עוצרים. */
    public static double STALL_TIME_SEC = 0.3;
    public static double STALL_MIN_MOVE_DEGREES = 1.0;
}
