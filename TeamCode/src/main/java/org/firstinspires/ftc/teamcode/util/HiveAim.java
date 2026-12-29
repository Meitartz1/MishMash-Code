package org.firstinspires.ftc.teamcode.util;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Vector2d;

import org.firstinspires.ftc.teamcode.subsystems.turret.Turret;
import org.firstinspires.ftc.teamcode.subsystems.turret.TurretConstants;
import org.firstinspires.ftc.teamcode.subsystems.vision.Vision;

/**
 * מכוון את הצריח ל-CELL הקרוב של הברית שלנו, לפי האודומטריה (Pinpoint).
 *
 * איך זה עובד, בכל סיבוב של הלולאה:
 *   1. יודעים איפה הרובוט ולאן הוא פונה, ולכן יודעים איפה ציר הצריח.
 *   2. מחשבים את הכיוון מהצריח ל-CELL, ביחס למגרש.
 *   3. מחסירים את הזווית של הרובוט, ומקבלים את הזווית של הצריח ביחס לרובוט.
 *      ה-0 של הצריח פונה אחורה, ולכן מחסירים גם 180 (ZERO_DIRECTION_DEGREES).
 *
 * עובד רק כשהמיקום ידוע (אחרי אוטונומי, או אחרי איפוס בפינה).
 * TODO: תיקון מהמצלמה, שנמצאת עכשיו על הצריח (שלב 4).
 */
public class HiveAim {

    private Vision.Cell cell; // ה-CELL שאליו מכוונים. null = עוד לא כיוונו

    /**
     * שולח לצריח את הזווית הנכונה. לקרוא בכל סיבוב של הלולאה.
     *
     * @param headingVelocity מהירות הסיבוב של הרובוט, ברדיאנים לשנייה
     */
    public void aim(Turret turret, Alliance alliance, Pose2d pose, double headingVelocity) {
        cell = nearestCell(alliance, turretPosition(pose).x);
        // הרובוט מסתובב שמאלה? הצריח צריך להסתובב ימינה באותה מהירות כדי להישאר על ה-CELL. לכן המינוס.
        turret.setTargetDegrees(getTurretDegrees(pose), -Math.toDegrees(headingVelocity));
    }

    /** ה-CELL שאליו מכוונים (null אם עוד לא כיוונו). */
    public Vision.Cell getCell() {
        return cell;
    }

    /** הזווית שהצריח צריך לפנות אליה, ביחס ל-0 שלו (אחורה). חיובי = נגד כיוון השעון. */
    private double getTurretDegrees(Pose2d pose) {
        Vector2d toCell = cellPosition().minus(turretPosition(pose));
        double fieldAngle = Math.atan2(toCell.y, toCell.x); // הכיוון ל-CELL ביחס למגרש
        return Math.toDegrees(fieldAngle - pose.heading.toDouble())
                - TurretConstants.ZERO_DIRECTION_DEGREES + HiveAimConstants.AIM_OFFSET_DEGREES;
    }

    /**
     * המרחק באינצ'ים מציר הצריח ל-CELL הקרוב של הברית שלנו.
     * static = שייך למחלקה ולא לאובייקט, ולכן קוראים לו בלי ליצור HiveAim.
     */
    public static double distanceToNearestCell(Pose2d pose) {
        Vector2d turret = turretPosition(pose);
        // שני ה-CELLS באותו מרחק מהאמצע, אחד בכל צד. abs מתייחס לשני הצדדים אותו דבר.
        // hypot = משפט פיתגורס: האורך של הקו הישר בין שתי הנקודות
        return Math.hypot(HiveAimConstants.CELL_X_INCHES - Math.abs(turret.x),
                HiveAimConstants.CELL_Y_INCHES - turret.y);
    }

    /** איפה ציר הצריח נמצא על המגרש. הוא לא במרכז הרובוט, ולכן הוא זז כשהרובוט מסתובב. */
    private static Vector2d turretPosition(Pose2d pose) {
        return pose.times(new Vector2d(TurretConstants.TURRET_FORWARD_INCHES, 0));
    }

    /**
     * ה-CELL של הברית שלנו שהכי קרוב לצריח.
     *
     * שני ה-CELLS באותו y, ולכן הקרוב נקבע רק לפי הצד: x חיובי או שלילי.
     * מערכת הצירים של הכחול מסובבת ב-180° (ראו MainAuto), ולכן גם השמות מתחלפים:
     *   x חיובי: RED_AUDIENCE / BLUE_FAR,   x שלילי: RED_FAR / BLUE_AUDIENCE
     */
    private Vision.Cell nearestCell(Alliance alliance, double x) {
        Vision.Cell positive = (alliance == Alliance.RED) ? Vision.Cell.RED_AUDIENCE : Vision.Cell.BLUE_FAR;
        Vision.Cell negative = (alliance == Alliance.RED) ? Vision.Cell.RED_FAR : Vision.Cell.BLUE_AUDIENCE;

        // ליד האמצע נשארים על ה-CELL הנוכחי, כדי שהצריח לא יקפוץ הלוך ושוב בין השניים
        boolean alreadyAiming = cell == positive || cell == negative;
        if (alreadyAiming && Math.abs(x) < HiveAimConstants.CELL_SWITCH_INCHES) {
            return cell;
        }
        return x >= 0 ? positive : negative;
    }

    private Vector2d cellPosition() {
        boolean positive = cell == Vision.Cell.RED_AUDIENCE || cell == Vision.Cell.BLUE_FAR;
        double x = positive ? HiveAimConstants.CELL_X_INCHES : -HiveAimConstants.CELL_X_INCHES;
        return new Vector2d(x, HiveAimConstants.CELL_Y_INCHES);
    }
}
