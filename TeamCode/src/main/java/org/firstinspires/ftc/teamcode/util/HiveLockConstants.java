package org.firstinspires.ftc.teamcode.util;

import com.acmerobotics.dashboard.config.Config;

/**
 * הכיול והקבועים של הנעילה על ה-HIVE. הלוגיקה נמצאת ב-HiveLock.java.
 *
 * ערכים בלי final אפשר לשנות ב-FTC Dashboard תחת HiveLockConstants. השינוי זמני – ערך טוב מעתיקים לכאן.
 */
@Config
public class HiveLockConstants {

    // P, הכוח המרבי והסטייה המותרת – מהקוד הקודם של הקבוצה (LimelightTuning).
    // שני ערכים משם לא הועתקו בכוונה, כי הם מגבירים רעידה בנעילה רציפה כמו שלנו:
    //   TURN_KD = 0            – בלי בלם
    //   MIN_TURN_POWER = 0.40  – "בעיטה" חזקה על כל סטייה קטנה (שם הסיבוב היה חד-פעמי)
    // TODO: לכוונן את D ואת S על הרובוט
    /** כוח סיבוב לכל מעלה של שגיאה. גדול מדי = הרובוט מתנדנד, קטן מדי = איטי. */
    public static double AIM_P = 0.015; // מהקוד של הקבוצה
    /** בלם: מקטין את הכוח ככל שמסתובבים מהר. להגדיל אם הרובוט עובר את היעד. */
    public static double AIM_D = 0.001;
    /** כוח קבוע שמתגבר על החיכוך. להגדיל אם הרובוט נעצר קצת לפני היעד. */
    public static double AIM_S = 0.08;
    /** כוח הסיבוב המרבי בזמן נעילה. */
    public static double AIM_MAX_POWER = 0.8; // מהקוד של הקבוצה
    /** שגיאה (במעלות) שמתחתיה נחשבים "מכוונים". רק כשעוברים אותה הרובוט מתחיל לתקן שוב. */
    public static double AIM_TOLERANCE_DEGREES = 2.0; // מהקוד של הקבוצה
    /** כשהשגיאה (במעלות) יורדת מתחת לזה, הרובוט מפסיק לתקן ונח. חייב להיות קטן מ-AIM_TOLERANCE_DEGREES. */
    public static double AIM_SETTLED_DEGREES = 1.0; // TODO: לכוונן
    /** תיקון קבוע אם הכדורים סוטים הצידה, במעלות. חיובי = לירות יותר שמאלה. */
    public static double AIM_OFFSET_DEGREES = 0.0;

    // ---------- איפה ה-CELLS, באינצ'ים מאמצע המגרש ----------
    // מהקוד הקודם של הקבוצה (0.4154 ו-0.324 מטר). במערכת הצירים שלנו (ראו MainAuto) ה-CELLS של
    // הברית שלנו תמיד ב-(16.35, -12.75) וב-(-16.35, -12.75), גם באדום וגם בכחול.
    public static double CELL_X_INCHES = 16.35;
    public static double CELL_Y_INCHES = -12.75;
    /** הרובוט צריך לעבור את אמצע המגרש בכמות הזו כדי שהנעילה תעבור ל-CELL השני. */
    public static double CELL_SWITCH_INCHES = 4.0;

    // ---------- שילוב המצלמה ----------
    /** איזה חלק מהטעות כל תמונה מתקנת, בין 0 ל-1. קטן = חלק יותר, גדול = מגיב מהר יותר. */
    public static double CAMERA_WEIGHT = 0.15; // TODO: לכוונן
    /** בסיבוב מהיר מזה (מעלות לשנייה) מתעלמים מהמצלמה. */
    public static double CAMERA_MAX_TURN_SPEED = 60;
}
