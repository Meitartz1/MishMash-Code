package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.util.Alliance;

import java.util.ArrayList;
import java.util.List;

/**
 * מצלמת Limelight 3A – מזהה AprilTags על ה-CELLS של ה-HIVE.
 *
 * על התחתית של כל CELL יש 4 AprilTags (משפחת 36h11), פונים כלפי מטה:
 *   CELL אדום, צד רחוק מהקהל : 30-33
 *   CELL אדום, צד הקהל       : 34-37
 *   CELL כחול, צד הקהל       : 38-41
 *   CELL כחול, צד רחוק מהקהל : 42-45
 *
 * שימושים:
 *   באוטונומי – לזהות לאן ה-HIVE נוטה ולבחור מסלול.
 *   ב-TeleOp – נעילת הסיבוב של הרובוט על ה-HIVE (ראו HiveLock).
 *
 * הפעלת המצלמה ב-init מותרת – היא לא מזיזה שום חלק ברובוט.
 */
public class Vision {

    /** ה-CELLS במגרש. כל אחד מזוהה לפי טווח ה-IDs שלו. */
    public enum Cell {
        RED_FAR(30, 33),
        RED_AUDIENCE(34, 37),
        BLUE_AUDIENCE(38, 41),
        BLUE_FAR(42, 45);

        public final int firstId;
        public final int lastId;

        Cell(int firstId, int lastId) {
            this.firstId = firstId;
            this.lastId = lastId;
        }

        /** true אם ה-ID שייך ל-CELL הזה. */
        public boolean contains(int id) {
            return id >= firstId && id <= lastId;
        }

        /** מחזיר את ה-CELL שה-ID שייך אליו, או null אם ה-ID לא של אף CELL. */
        public static Cell fromId(int id) {
            for (Cell cell : values()) {
                if (cell.contains(id)) {
                    return cell;
                }
            }
            return null;
        }
    }

    /** לאן ה-HIVE של הברית שלנו נוטה – איזה CELL פונה למעלה. */
    public enum HiveTilt {
        AUDIENCE_UP, // ה-CELL שבצד הקהל פונה למעלה
        FAR_UP,      // ה-CELL שבצד הרחוק מהקהל פונה למעלה
        UNKNOWN      // המצלמה לא ראתה מספיק
    }

    private final Limelight3A limelight;

    public Vision(HardwareMap hardwareMap) {
        limelight = hardwareMap.get(Limelight3A.class, RobotConstants.LIMELIGHT);
        limelight.pipelineSwitch(RobotConstants.LIMELIGHT_APRILTAG_PIPELINE);
        limelight.start(); // מתחיל לקבל תוצאות מהמצלמה
    }

    /** כל ה-CELLS שהמצלמה רואה כרגע (רשימה ריקה אם לא רואה כלום). */
    public List<Cell> getVisibleCells() {
        List<Cell> cells = new ArrayList<>();
        for (LLResultTypes.FiducialResult tag : getVisibleTags()) {
            Cell cell = Cell.fromId(tag.getFiducialId());
            if (cell != null && !cells.contains(cell)) {
                cells.add(cell);
            }
        }
        return cells;
    }

    /** true אם המצלמה רואה כרגע לפחות תג אחד של ה-CELL הזה. */
    public boolean sees(Cell cell) {
        return getVisibleCells().contains(cell);
    }

    /**
     * מזהה לאן ה-HIVE של הברית שלנו נוטה.
     *
     * TODO: לבדוק על המגרש! ההנחה כאן: ה-CELL שהמצלמה רואה הוא ה-CELL שפונה למעלה
     *       (כי כשה-CELL למעלה, התחתית שלו עם התגים גלויה למצלמה שמסתכלת כלפי מעלה).
     *       אם במציאות זה הפוך – להחליף בין AUDIENCE_UP ל-FAR_UP.
     *       שימו לב: לפי הכיול של הקבוצה המצלמה פונה לאחור (CAMERA_YAW_DEGREES = 180).
     */
    public HiveTilt detectHiveTilt(Alliance alliance) {
        Cell audienceCell = (alliance == Alliance.RED) ? Cell.RED_AUDIENCE : Cell.BLUE_AUDIENCE;
        Cell farCell = (alliance == Alliance.RED) ? Cell.RED_FAR : Cell.BLUE_FAR;

        List<Cell> visible = getVisibleCells();
        boolean seesAudience = visible.contains(audienceCell);
        boolean seesFar = visible.contains(farCell);

        if (seesAudience && !seesFar) {
            return HiveTilt.AUDIENCE_UP;
        }
        if (seesFar && !seesAudience) {
            return HiveTilt.FAR_UP;
        }
        return HiveTilt.UNKNOWN; // לא רואים, או רואים את שניהם
    }

    /**
     * כמה מעלות ה-CELL נמצא ימינה (חיובי) או שמאלה (שלילי) ממרכז התמונה.
     * ממוצע של כל התגים שרואים מה-CELL, כדי לכוון לאמצע שלו ולא לתג בודד.
     * מחזיר Double.NaN אם ה-CELL לא נראה.
     */
    public double getTargetXDegrees(Cell cell) {
        double sum = 0;
        int count = 0;
        for (LLResultTypes.FiducialResult tag : getVisibleTags()) {
            if (cell.contains(tag.getFiducialId())) {
                sum += tag.getTargetXDegrees();
                count++;
            }
        }
        return count > 0 ? sum / count : Double.NaN;
    }

    /**
     * מוצא CELL של הברית שלנו שהמצלמה רואה כרגע.
     *
     * @param current ה-CELL שכבר נעולים עליו (או null). אם עדיין רואים אותו – נשארים עליו,
     *                כדי שהרובוט לא יקפוץ בין שני CELLS.
     * @return ה-CELL, או null אם לא רואים אף CELL שלנו
     */
    public Cell findAllianceCell(Alliance alliance, Cell current) {
        Cell audienceCell = (alliance == Alliance.RED) ? Cell.RED_AUDIENCE : Cell.BLUE_AUDIENCE;
        Cell farCell = (alliance == Alliance.RED) ? Cell.RED_FAR : Cell.BLUE_FAR;

        List<Cell> visible = getVisibleCells();
        if (current != null && visible.contains(current)) {
            return current;
        }
        boolean seesAudience = visible.contains(audienceCell);
        boolean seesFar = visible.contains(farCell);
        if (seesAudience && seesFar) {
            // רואים את שניהם – בוחרים את הקרוב יותר למרכז התמונה
            boolean audienceIsCloser = Math.abs(getTargetXDegrees(audienceCell))
                    <= Math.abs(getTargetXDegrees(farCell));
            return audienceIsCloser ? audienceCell : farCell;
        }
        if (seesAudience) {
            return audienceCell;
        }
        return seesFar ? farCell : null;
    }

    /** true אם התמונה האחרונה חדשה מספיק. false אם המצלמה נתקעה או התנתקה. */
    public boolean hasFreshFrame() {
        LLResult result = limelight.getLatestResult();
        return result != null && result.getStaleness() <= RobotConstants.LIMELIGHT_MAX_STALENESS_MS;
    }

    /** חותמת הזמן של התמונה האחרונה. משתנה רק כשמגיעה תמונה חדשה. */
    public double getFrameTimestamp() {
        LLResult result = limelight.getLatestResult();
        return result == null ? Double.NaN : result.getTimestamp();
    }

    /** כמה תגים המצלמה רואה כרגע – שימושי ל-telemetry. */
    public int getVisibleTagCount() {
        return getVisibleTags().size();
    }

    public void stop() {
        limelight.stop();
    }

    private List<LLResultTypes.FiducialResult> getVisibleTags() {
        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) {
            return new ArrayList<>();
        }
        return result.getFiducialResults();
    }
}
