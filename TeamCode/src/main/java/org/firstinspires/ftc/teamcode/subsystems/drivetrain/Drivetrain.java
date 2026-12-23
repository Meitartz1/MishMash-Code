package org.firstinspires.ftc.teamcode.subsystems.drivetrain;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.PoseVelocity2d;
import com.acmerobotics.roadrunner.Rotation2d;
import com.acmerobotics.roadrunner.TrajectoryActionBuilder;
import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;

/**
 * ההנעה – ארבעה גלגלי Mecanum, עם מיקום מה-Pinpoint.
 *
 * המחלקה הזו עוטפת את MecanumDrive של Road Runner: היא מחזיקה אותו בפנים ומשתמשת בו,
 * בלי לשנות אותו. שאר הקוד שלנו מדבר רק עם Drivetrain.
 *
 *   ב-TeleOp   – driveFieldCentric(...): נסיעה לפי הסטיקים.
 *   באוטונומי – actionBuilder(...): בניית מסלול של Road Runner, בדיוק כמו שאתם מכירים.
 */
public class Drivetrain {

    private final MecanumDrive roadRunner;

    /** הכיוון ש"קדימה" של הנהג מצביע אליו, ביחס למגרש. משתנה ב-resetDriverForward. */
    private Rotation2d driverForward = defaultDriverForward();

    /** מהירות הסיבוב של הרובוט, ברדיאנים לשנייה. מתעדכנת ב-update(). */
    private double headingVelocity = 0;

    /** @param startPose המיקום שהרובוט מתחיל בו על המגרש */
    public Drivetrain(HardwareMap hardwareMap, Pose2d startPose) {
        // MecanumDrive גם מפעיל bulk reads (קריאה מהירה מה-Hub). הוא לא מזיז כלום ב-init.
        roadRunner = new MecanumDrive(hardwareMap, startPose);
    }

    // ===================== פקודות =====================

    /**
     * לקרוא בכל סיבוב של הלולאה ב-TeleOp: מעדכן את המיקום ואת המהירות מה-Pinpoint.
     * באוטונומי לא צריך – Road Runner מעדכן בעצמו בזמן נסיעה.
     */
    public void update() {
        headingVelocity = roadRunner.updatePoseEstimate().angVel;
    }

    /**
     * נסיעה Field-Centric: "קדימה" תמיד מרחיק את הרובוט מהנהג, לא משנה לאן הרובוט מסתכל.
     * כל הערכים בין -1.0 ל-1.0.
     *
     * @param forward חיובי = הרחק מהנהג
     * @param left    חיובי = שמאלה מהנהג
     * @param turn    חיובי = סיבוב נגד כיוון השעון
     */
    public void driveFieldCentric(double forward, double left, double turn) {
        // מסובבים את הכיוון שהנהג ביקש בזווית שבין "קדימה של הנהג" ל"קדימה של הרובוט"
        Vector2d driverInput = new Vector2d(forward, left);
        Vector2d robotInput = getHeading().inverse().times(driverForward).times(driverInput);
        roadRunner.setDrivePowers(new PoseVelocity2d(robotInput, turn));
    }

    /**
     * איפוס כיוון: מעכשיו "קדימה" של הנהג הוא הכיוון שהרובוט מסתכל אליו.
     * לא משנה את המיקום ואת הזווית במגרש, ולכן לא משפיע על הנעילה על ה-HIVE.
     */
    public void resetDriverForward() {
        driverForward = getHeading();
    }

    /**
     * איפוס מיקום. לקרוא רק כשהרובוט צמוד לשני הקירות בפינה של ה-GARDEN שלנו,
     * והאיסוף פונה לצד של ה-LOADING ZONE של הברית השנייה (90°).
     * אחרי זה גם המיקום, גם הזווית וגם "קדימה" של הנהג נכונים.
     *
     * הפינה היא ב-(72, -72) לשתי הבריתות, כי מערכת הצירים של הכחול מסובבת (ראו MainAuto).
     * מרכז הרובוט רחוק מהקירות חצי רוחב בציר x וחצי אורך בציר y, כי הרובוט פונה לאורך y.
     */
    public void resetPoseInGardenCorner() {
        double x = DrivetrainConstants.FIELD_HALF_INCHES - DrivetrainConstants.ROBOT_WIDTH_INCHES / 2;
        double y = -(DrivetrainConstants.FIELD_HALF_INCHES - DrivetrainConstants.ROBOT_LENGTH_INCHES / 2);
        setPose(new Pose2d(x, y, Math.toRadians(DrivetrainConstants.CORNER_HEADING_DEGREES)));
        driverForward = defaultDriverForward(); // מבטל איפוס כיוון קודם, כי הוא חושב לפי הזווית הישנה
    }

    /** "קדימה" הרגיל, כשהזווית של הרובוט במגרש נכונה. */
    private static Rotation2d defaultDriverForward() {
        return Rotation2d.exp(Math.toRadians(DrivetrainConstants.DRIVER_FORWARD_DEGREES));
    }

    /** עוצר את ארבעת הגלגלים. */
    public void stop() {
        roadRunner.setDrivePowers(new PoseVelocity2d(new Vector2d(0, 0), 0));
    }

    /** קובע איפה הרובוט נמצא על המגרש (למשל בתחילת האוטונומי). */
    public void setPose(Pose2d pose) {
        roadRunner.localizer.setPose(pose);
    }

    // ===================== מידע =====================

    /** המיקום והזווית של הרובוט על המגרש. */
    public Pose2d getPose() {
        return roadRunner.localizer.getPose();
    }

    /** הזווית של הרובוט על המגרש. */
    public Rotation2d getHeading() {
        return getPose().heading;
    }

    /** מהירות הסיבוב, ברדיאנים לשנייה. */
    public double getHeadingVelocity() {
        return headingVelocity;
    }

    // ===================== Actions =====================

    /** מתחיל לבנות מסלול של Road Runner שיוצא מהנקודה beginPose. */
    public TrajectoryActionBuilder actionBuilder(Pose2d beginPose) {
        return roadRunner.actionBuilder(beginPose);
    }
}
