package org.firstinspires.ftc.teamcode.subsystems;

import com.acmerobotics.dashboard.config.Config;

/**
 * הכיול והקבועים של המצלמה (Limelight). הלוגיקה נמצאת ב-Vision.java.
 *
 * ערכים בלי final אפשר לשנות ב-FTC Dashboard תחת VisionConstants. השינוי זמני – ערך טוב מעתיקים לכאן.
 */
@Config
public class VisionConstants {

    // ---------- חומרה ----------
    public static final String LIMELIGHT = "limelight";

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

    // מיקומי ה-CELLS על המגרש, במטרים – מהקוד של הקבוצה. לא בשימוש (HiveLock מכוון לפי המצלמה).
    // (x, y) במערכת הצירים של ה-Limelight, (0,0) = מרכז המגרש
    // public static double RED_AUDIENCE_CELL_X = 0.4154,  RED_AUDIENCE_CELL_Y = -0.3237;
    // public static double RED_FAR_CELL_X = -0.4154,      RED_FAR_CELL_Y = -0.3237;
    // public static double BLUE_AUDIENCE_CELL_X = 0.4154, BLUE_AUDIENCE_CELL_Y = 0.3241;
    // public static double BLUE_FAR_CELL_X = -0.4154,     BLUE_FAR_CELL_Y = 0.3241;
}
