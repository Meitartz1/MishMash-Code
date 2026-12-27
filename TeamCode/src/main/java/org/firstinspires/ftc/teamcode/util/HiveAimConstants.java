package org.firstinspires.ftc.teamcode.util;

import com.acmerobotics.dashboard.config.Config;

/**
 * הקבועים של הכיוון ל-HIVE. הלוגיקה נמצאת ב-HiveAim.java, והבקר של הצריח ב-Turret.java.
 *
 * ערכים בלי final אפשר לשנות ב-FTC Dashboard תחת HiveAimConstants. השינוי זמני – ערך טוב מעתיקים לכאן.
 */
@Config
public class HiveAimConstants {

    // ---------- איפה ה-CELLS, באינצ'ים מאמצע המגרש ----------
    // מהקוד הקודם של הקבוצה (0.4154 ו-0.324 מטר). במערכת הצירים שלנו (ראו MainAuto) ה-CELLS של
    // הברית שלנו תמיד ב-(16.35, -12.75) וב-(-16.35, -12.75), גם באדום וגם בכחול.
    public static double CELL_X_INCHES = 16.35;
    public static double CELL_Y_INCHES = -12.75;
    /** הצריח צריך לעבור את אמצע המגרש בכמות הזו כדי לעבור ל-CELL השני. */
    public static double CELL_SWITCH_INCHES = 4.0;

    /** תיקון קבוע אם הכדורים סוטים הצידה, במעלות. חיובי = לירות יותר שמאלה. */
    public static double AIM_OFFSET_DEGREES = 0.0;
}
