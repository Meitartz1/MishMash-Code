package org.firstinspires.ftc.teamcode.util;

import com.acmerobotics.roadrunner.Rotation2d;

import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.subsystems.Vision;

/**
 * נעילה על ה-HIVE: מחשב כמה לסובב את הרובוט כדי שהמצלמה (והשוטר) יפנו ל-CELL.
 * המצלמה והשוטר פונים לאותו כיוון (לאחור), לכן תג במרכז התמונה = השוטר מכוון.
 *
 * איך זה עובד, בכל סיבוב של הלולאה:
 *   1. תמונה חדשה מהמצלמה? מחשבים לאיזו זווית הרובוט צריך להסתובב (targetHeading).
 *   2. משווים לזווית הנוכחית מה-Pinpoint – ההפרש הוא השגיאה.
 *   3. ככל שהשגיאה גדולה יותר – מסובבים חזק יותר.
 *
 * למה גם Pinpoint ולא רק מצלמה? המצלמה איטית מהלולאה, ולפעמים מאבדת את התג לרגע.
 * ה-Pinpoint ממלא את הזמן שבין תמונה לתמונה. לא צריך לדעת איפה הרובוט במגרש – רק את הזווית שלו.
 *
 * הנעילה נשארת פעילה גם אחרי שהגענו ליעד, ולכן היא עוקבת כשהרובוט או ה-HIVE זזים.
 * המחלקה הזו רק מחשבת. מי שמזיז את המנועים הוא ה-TeleOp.
 */
public class HiveLock {

    private final Vision vision;

    private boolean locked = false;
    private Alliance alliance;
    private Vision.Cell cell;           // ה-CELL שעליו נעולים כרגע
    private Rotation2d targetHeading;   // הזווית שהרובוט צריך להגיע אליה
    private double lastFrameTimestamp;  // כדי לא להשתמש באותה תמונה פעמיים
    private double errorDegrees;

    public HiveLock(Vision vision) {
        this.vision = vision;
    }

    /**
     * מנסה להינעל על CELL של הברית שלנו.
     *
     * @return true אם הצליח, false אם המצלמה לא רואה כרגע CELL שלנו
     */
    public boolean lock(Alliance alliance, Rotation2d robotHeading) {
        this.alliance = alliance;
        cell = null;
        lastFrameTimestamp = Double.NaN; // NaN לא שווה לאף מספר, אז התמונה הבאה תיחשב חדשה
        locked = updateTarget(robotHeading);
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

    /** true אם נעולים, המצלמה רואה את ה-CELL, והשגיאה קטנה מספיק. */
    public boolean isOnTarget() {
        return locked
                && vision.hasFreshFrame()
                && vision.sees(cell)
                && Math.abs(errorDegrees) <= RobotConstants.AIM_TOLERANCE_DEGREES;
    }

    /**
     * מחשב את כוח הסיבוב. לקרוא בכל סיבוב של הלולאה כל עוד נעולים.
     *
     * @param robotHeading    הזווית הנוכחית של הרובוט (מה-Pinpoint)
     * @param headingVelocity מהירות הסיבוב הנוכחית, ברדיאנים לשנייה
     * @return כוח סיבוב. חיובי = נגד כיוון השעון, כמו ב-Road Runner
     */
    public double calculateTurn(Rotation2d robotHeading, double headingVelocity) {
        // אם המצלמה איבדה את התג – ממשיכים לשמור על הזווית האחרונה עד שנראה אותו שוב
        updateTarget(robotHeading);

        // minus של שתי זוויות מחזיר תמיד את הדרך הקצרה (בין -180° ל-180°)
        errorDegrees = Math.toDegrees(targetHeading.minus(robotHeading));

        // P: כוח לפי גודל השגיאה. D: בלם לפי מהירות הסיבוב, כדי לא לעבור את היעד.
        double power = RobotConstants.AIM_P * errorDegrees
                - RobotConstants.AIM_D * Math.toDegrees(headingVelocity);

        // כוח קטן קבוע שמתגבר על החיכוך. רק כשעוד לא הגענו – אחרת הרובוט ירעד סביב היעד.
        if (Math.abs(errorDegrees) > RobotConstants.AIM_TOLERANCE_DEGREES) {
            power += Math.signum(errorDegrees) * RobotConstants.AIM_S;
        }

        double max = RobotConstants.AIM_MAX_POWER;
        return Math.max(-max, Math.min(max, power));
    }

    /**
     * מעדכן את זווית היעד לפי תמונה חדשה.
     *
     * @return true אם היעד עודכן
     */
    private boolean updateTarget(Rotation2d robotHeading) {
        double timestamp = vision.getFrameTimestamp();
        if (!vision.hasFreshFrame() || timestamp == lastFrameTimestamp) {
            return false;
        }

        // כשה-HIVE מתהפך, ה-CELL הקודם נעלם מהתמונה ועוברים ל-CELL השני של הברית
        Vision.Cell visibleCell = vision.findAllianceCell(alliance, cell);
        if (visibleCell == null) {
            return false;
        }
        double tx = vision.getTargetXDegrees(visibleCell);
        if (Double.isNaN(tx)) {
            return false;
        }

        cell = visibleCell;
        lastFrameTimestamp = timestamp;
        // tx חיובי = ה-CELL מימין למרכז = צריך להסתובב ימינה (עם כיוון השעון).
        // ב-Road Runner "ימינה" הוא שלילי, לכן מחסרים.
        // זה נכון גם כשהמצלמה פונה לאחור: כשהרובוט מסתובב ימינה, גם המצלמה מסתובבת ימינה.
        double turnDegrees = -(tx - RobotConstants.AIM_OFFSET_DEGREES);
        targetHeading = robotHeading.plus(Math.toRadians(turnDegrees));
        return true;
    }
}
