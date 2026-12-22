package org.firstinspires.ftc.teamcode.util;

import com.acmerobotics.dashboard.config.Config;

/**
 * הכיול והקבועים של הנעילה על ה-HIVE. הלוגיקה נמצאת ב-HiveLock.java.
 *
 * ערכים בלי final אפשר לשנות ב-FTC Dashboard תחת HiveLockConstants. השינוי זמני – ערך טוב מעתיקים לכאן.
 */
@Config
public class HiveLockConstants {

    // TODO: כל הערכים הם ניחוש התחלתי – לכוונן על הרובוט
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
}
