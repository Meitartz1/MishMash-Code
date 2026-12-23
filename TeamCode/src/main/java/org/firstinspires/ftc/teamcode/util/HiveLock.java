package org.firstinspires.ftc.teamcode.util;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Rotation2d;

import org.firstinspires.ftc.teamcode.subsystems.vision.Vision;

/**
 * נעילה על ה-HIVE: מחשב כמה לסובב את הרובוט כדי שהשוטר יפנה ל-CELL.
 * השוטר והמצלמה פונים לאחור, לכן מכוונים את הגב של הרובוט.
 *
 * הכיוון משלב שני מקורות:
 *   1. אודומטריה (Pinpoint) – יודעים איפה הרובוט ואיפה ה-CELL, ומחשבים את הזווית ביניהם.
 *      עובד גם כשלא רואים את התגים, אבל סוטה עם הזמן.
 *   2. מצלמה – כשרואים תגים של אותו CELL, מודדים בכמה האודומטריה טועה (correction)
 *      ומתקנים בעדינות. "בעדינות" = כל תמונה מתקנת רק חלק מהטעות, כדי שרעש לא ירעיד את הרובוט.
 *
 * לא יודעים איפה הרובוט (לא רץ אוטונומי ולא לחצו איפוס)? מכוונים לפי המצלמה בלבד.
 *
 * הנעילה נשארת פעילה גם אחרי שהגענו ליעד, ולכן היא עוקבת כשהרובוט נוסע.
 * המחלקה הזו רק מחשבת. מי שמזיז את המנועים הוא ה-TeleOp.
 */
public class HiveLock {

    private final Vision vision;

    private boolean locked = false;
    private boolean useOdometry;
    private Alliance alliance;
    private Vision.Cell cell;             // ה-CELL שעליו נעולים כרגע
    private Rotation2d cameraOnlyHeading; // נקודת הייחוס כשאין אודומטריה
    private double correctionDegrees;     // התיקון של המצלמה
    private boolean hasCorrection;
    private double lastFrameTimestamp;    // כדי לא להשתמש באותה תמונה פעמיים
    private double errorDegrees;
    private boolean settled;              // הגענו ליעד והרובוט נח

    public HiveLock(Vision vision) {
        this.vision = vision;
    }

    /**
     * מנסה להינעל על ה-CELL הקרוב של הברית שלנו.
     *
     * @param pose      המיקום של הרובוט
     * @param poseKnown האם המיקום אמין (אחרי אוטונומי, או אחרי איפוס בפינה)
     * @return false אם המיקום לא ידוע וגם המצלמה לא רואה CELL שלנו – אין לאן לכוון
     */
    public boolean lock(Alliance alliance, Pose2d pose, boolean poseKnown) {
        this.alliance = alliance;
        useOdometry = poseKnown;
        cameraOnlyHeading = pose.heading;
        settled = false;
        cell = useOdometry ? nearestCell(pose) : vision.findAllianceCell(alliance, null);
        forgetCorrection();
        locked = useOdometry || (cell != null && vision.hasFreshFrame());
        if (locked) {
            updateCorrection(pose, 0);
        }
        return locked;
    }

    /** מבטל את הנעילה. */
    public void unlock() {
        locked = false;
    }

    public boolean isLocked() {
        return locked;
    }

    /** ה-CELL שעליו נעולים (null אם עוד לא ננעלנו אף פעם). */
    public Vision.Cell getCell() {
        return cell;
    }

    /** true אם נעולים והשגיאה קטנה מספיק. */
    public boolean isOnTarget() {
        return locked && Math.abs(errorDegrees) <= HiveLockConstants.AIM_TOLERANCE_DEGREES;
    }

    /**
     * המרחק באינצ'ים ממרכז הרובוט ל-CELL שעליו נעולים.
     * NaN אם לא נעולים, או אם המיקום לא ידוע (נעילה לפי מצלמה בלבד).
     */
    public double getDistanceInches(Pose2d pose) {
        if (!locked || !useOdometry) {
            return Double.NaN;
        }
        // hypot = משפט פיתגורס: האורך של הקו הישר בין שתי הנקודות
        return Math.hypot(cellX(cell) - pose.position.x, HiveLockConstants.CELL_Y_INCHES - pose.position.y);
    }

    /**
     * המרחק באינצ'ים ממיקום כלשהו ל-CELL הקרוב של הברית שלנו, בלי קשר לנעילה. בשימוש באוטונומי.
     * static = שייך למחלקה ולא לאובייקט, ולכן קוראים לו בלי ליצור HiveLock.
     */
    public static double distanceToNearestCell(Pose2d pose) {
        // שני ה-CELLS באותו מרחק מהאמצע, אחד בכל צד. abs מתייחס לשני הצדדים אותו דבר.
        return Math.hypot(HiveLockConstants.CELL_X_INCHES - Math.abs(pose.position.x),
                HiveLockConstants.CELL_Y_INCHES - pose.position.y);
    }

    /** בכמה מעלות המצלמה מתקנת את האודומטריה. גדול = המיקום סטה, כדאי לאפס בפינה. */
    public double getCorrectionDegrees() {
        return correctionDegrees;
    }

    /**
     * מחשב את כוח הסיבוב. לקרוא בכל סיבוב של הלולאה כל עוד נעולים.
     *
     * @param pose            המיקום הנוכחי של הרובוט (מה-Pinpoint)
     * @param headingVelocity מהירות הסיבוב הנוכחית, ברדיאנים לשנייה
     * @return כוח סיבוב. חיובי = נגד כיוון השעון, כמו ב-Road Runner
     */
    public double calculateTurn(Pose2d pose, double headingVelocity) {
        if (useOdometry) {
            Vision.Cell nearest = nearestCell(pose);
            if (nearest != cell) {
                cell = nearest;
                forgetCorrection(); // התיקון נמדד מול ה-CELL הקודם
            }
        }
        updateCorrection(pose, headingVelocity);

        // minus של שתי זוויות מחזיר תמיד את הדרך הקצרה (בין -180° ל-180°)
        Rotation2d target = baseHeading(pose).plus(
                Math.toRadians(correctionDegrees + HiveLockConstants.AIM_OFFSET_DEGREES));
        errorDegrees = Math.toDegrees(target.minus(pose.heading));

        // הגענו? עוצרים לגמרי. מתחילים לתקן שוב רק כשהשגיאה עוברת את הסטייה המותרת.
        // בלי זה הרובוט היה מתקן בלי סוף שגיאות קטנטנות – כלומר רועד.
        double absError = Math.abs(errorDegrees);
        if (absError <= HiveLockConstants.AIM_SETTLED_DEGREES) {
            settled = true;
        } else if (absError > HiveLockConstants.AIM_TOLERANCE_DEGREES) {
            settled = false;
        }
        if (settled) {
            return 0;
        }

        // P: כוח לפי גודל השגיאה. D: בלם לפי מהירות הסיבוב. S: מתגבר על החיכוך.
        double power = HiveLockConstants.AIM_P * errorDegrees
                - HiveLockConstants.AIM_D * Math.toDegrees(headingVelocity)
                + HiveLockConstants.AIM_S * Math.signum(errorDegrees);

        double max = HiveLockConstants.AIM_MAX_POWER;
        return Math.max(-max, Math.min(max, power));
    }

    /** הזווית לפני התיקון של המצלמה. */
    private Rotation2d baseHeading(Pose2d pose) {
        if (!useOdometry) {
            return cameraOnlyHeading;
        }
        // atan2 מחזיר את הזווית מהרובוט אל ה-CELL. מוסיפים 180° כי יורים מהגב.
        double dx = cellX(cell) - pose.position.x;
        double dy = HiveLockConstants.CELL_Y_INCHES - pose.position.y;
        return Rotation2d.exp(Math.atan2(dy, dx) + Math.PI);
    }

    /** אם יש תמונה חדשה של ה-CELL שלנו – מעדכן את התיקון של המצלמה. */
    private void updateCorrection(Pose2d pose, double headingVelocity) {
        double timestamp = vision.getFrameTimestamp();
        if (!vision.hasFreshFrame() || timestamp == lastFrameTimestamp) {
            return;
        }
        lastFrameTimestamp = timestamp;

        // התמונה מגיעה באיחור קטן. בסיבוב מהיר האיחור הזה הוא טעות של כמה מעלות – לא משתמשים בה.
        if (Math.abs(Math.toDegrees(headingVelocity)) > HiveLockConstants.CAMERA_MAX_TURN_SPEED) {
            return;
        }

        if (!useOdometry) {
            // כשה-HIVE מתהפך, ה-CELL הקודם נעלם מהתמונה ועוברים ל-CELL השני של הברית
            Vision.Cell visible = vision.findAllianceCell(alliance, cell);
            if (visible == null) {
                return;
            }
            cell = visible;
        }
        double tx = vision.getTargetXDegrees(cell);
        if (Double.isNaN(tx)) {
            return; // לא רואים את ה-CELL שלנו – ממשיכים עם התיקון האחרון
        }

        // tx חיובי = ה-CELL מימין למרכז = צריך להסתובב ימינה. ב-Road Runner ימינה הוא שלילי.
        Rotation2d cameraHeading = pose.heading.plus(Math.toRadians(-tx));
        double measured = Math.toDegrees(cameraHeading.minus(baseHeading(pose)));
        if (hasCorrection) {
            correctionDegrees += HiveLockConstants.CAMERA_WEIGHT * (measured - correctionDegrees);
        } else {
            correctionDegrees = measured; // המדידה הראשונה – לוקחים אותה במלואה
            hasCorrection = true;
        }
    }

    private void forgetCorrection() {
        correctionDegrees = 0;
        hasCorrection = false;
        lastFrameTimestamp = Double.NaN; // NaN לא שווה לאף מספר, אז התמונה הבאה תיחשב חדשה
    }

    /**
     * ה-CELL של הברית שלנו שהכי קרוב לרובוט.
     *
     * שני ה-CELLS באותו y, ולכן הקרוב נקבע רק לפי הצד: x חיובי או שלילי.
     * מערכת הצירים של הכחול מסובבת ב-180° (ראו MainAuto), ולכן גם השמות מתחלפים:
     *   x חיובי: RED_AUDIENCE / BLUE_FAR,   x שלילי: RED_FAR / BLUE_AUDIENCE
     */
    private Vision.Cell nearestCell(Pose2d pose) {
        Vision.Cell positive = (alliance == Alliance.RED) ? Vision.Cell.RED_AUDIENCE : Vision.Cell.BLUE_FAR;
        Vision.Cell negative = (alliance == Alliance.RED) ? Vision.Cell.RED_FAR : Vision.Cell.BLUE_AUDIENCE;

        // ליד האמצע נשארים על ה-CELL הנוכחי, כדי לא לקפוץ הלוך ושוב בין השניים
        boolean alreadyAiming = locked && (cell == positive || cell == negative);
        if (alreadyAiming && Math.abs(pose.position.x) < HiveLockConstants.CELL_SWITCH_INCHES) {
            return cell;
        }
        return pose.position.x >= 0 ? positive : negative;
    }

    private double cellX(Vision.Cell cell) {
        boolean positive = cell == Vision.Cell.RED_AUDIENCE || cell == Vision.Cell.BLUE_FAR;
        return positive ? HiveLockConstants.CELL_X_INCHES : -HiveLockConstants.CELL_X_INCHES;
    }
}
