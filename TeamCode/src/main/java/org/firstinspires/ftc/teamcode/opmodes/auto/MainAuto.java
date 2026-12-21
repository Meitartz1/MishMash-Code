package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.ParallelAction;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.subsystems.Vision;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.PoseStorage;

/**
 * האוטונומי הראשי – OpMode אחד לכל המצבים.
 *
 * ב-INIT (לפני ▶) בוחרים עם gamepad1:
 *   X = ברית כחולה,  B = ברית אדומה
 *   D-pad שמאלה = התחלה בצד הקהל,  D-pad ימינה = התחלה בצד הרחוק
 * והמצלמה מציגה לאן ה-HIVE נוטה.
 *
 * כל המיקומים כתובים פעם אחת לברית הכחולה. לברית האדומה הם "משתקפים" אוטומטית (forAlliance).
 *
 * TODO: כל המספרים כאן הם דוגמה! למדוד על המגרש ולעדכן.
 *       מערכת הצירים של Road Runner: (0,0) = מרכז המגרש, יחידות = אינצ'ים, זווית ברדיאנים.
 */
@Autonomous(name = "Main Auto", group = "MishMash", preselectTeleOp = "Main TeleOp")
public class MainAuto extends LinearOpMode {

    /** מאיפה הרובוט מתחיל. */
    public enum StartPosition {
        AUDIENCE, // צד הקהל
        FAR       // הצד הרחוק מהקהל
    }

    // ===================== מיקומים (לברית הכחולה) =====================
    // TODO: למדוד ולעדכן את כל המיקומים
    private static final Pose2d BLUE_START_AUDIENCE = new Pose2d(-60, -12, Math.toRadians(0));
    private static final Pose2d BLUE_START_FAR = new Pose2d(60, -12, Math.toRadians(180));
    /** נקודת ירי ל-HIVE. */
    private static final Vector2d BLUE_SHOOT_POSITION = new Vector2d(-24, -24);
    private static final double BLUE_SHOOT_HEADING = Math.toRadians(45);
    /** חנייה ב-LOADING ZONE. */
    private static final Vector2d BLUE_PARK_POSITION = new Vector2d(0, -60);

    // ===================== בחירות ב-INIT =====================
    private Alliance alliance = Alliance.BLUE;
    private StartPosition startPosition = StartPosition.AUDIENCE;

    @Override
    public void runOpMode() {
        // ================= INIT =================
        // רק בחירות וקריאה מהמצלמה – שום דבר לא זז (חוק G403 ו-G401)
        Robot robot = new Robot(hardwareMap, new Pose2d(0, 0, 0));

        // opModeInInit() = true כל עוד לא לחצו ▶
        while (opModeInInit()) {
            if (gamepad1.xWasPressed()) alliance = Alliance.BLUE;
            if (gamepad1.bWasPressed()) alliance = Alliance.RED;
            if (gamepad1.dpadLeftWasPressed()) startPosition = StartPosition.AUDIENCE;
            if (gamepad1.dpadRightWasPressed()) startPosition = StartPosition.FAR;

            telemetry.addData("ברית (X=כחול, B=אדום)", alliance);
            telemetry.addData("התחלה (D-pad ←/→)", startPosition);
            telemetry.addData("HIVE", robot.vision.detectHiveTilt(alliance));
            telemetry.addData("תגים שנראים", robot.vision.getVisibleTagCount());
            telemetry.update();
        }

        if (isStopRequested()) return;

        // ================= START =================
        // מזהים את ה-HIVE פעם אחרונה, ממש ברגע ההתחלה
        Vision.HiveTilt hiveTilt = robot.vision.detectHiveTilt(alliance);

        Pose2d startPose = forAlliance(
                startPosition == StartPosition.AUDIENCE ? BLUE_START_AUDIENCE : BLUE_START_FAR);
        robot.drive.localizer.setPose(startPose);
        robot.start();

        // בונים ומריצים את המסלול. runBlocking מחכה עד שהכל נגמר.
        // withUpdates – בקר השוטר מתעדכן לאורך כל האוטונומי
        Actions.runBlocking(robot.withUpdates(buildAuto(robot, startPose, hiveTilt)));

        // ================= END =================
        robot.stopAll();
        // שומרים את המיקום והברית בשביל ה-TeleOp
        PoseStorage.currentPose = robot.drive.localizer.getPose();
        PoseStorage.alliance = alliance;
    }

    /**
     * בונה את רצף האוטונומי.
     * TODO: זו דוגמה – לבנות את המסלול האמיתי לפי האסטרטגיה של הקבוצה.
     */
    private Action buildAuto(Robot robot, Pose2d startPose, Vision.HiveTilt hiveTilt) {
        Pose2d shootPose = forAlliance(new Pose2d(BLUE_SHOOT_POSITION, BLUE_SHOOT_HEADING));
        Vector2d parkPosition = forAlliance(new Pose2d(BLUE_PARK_POSITION, 0)).position;

        // TODO: לבחור נקודת ירי לפי hiveTilt (ה-CELL שפונה למעלה), למשל:
        //       if (hiveTilt == Vision.HiveTilt.FAR_UP) { shootPose = ...; }

        // נסיעה לנקודת הירי
        Action driveToShoot = robot.drive.actionBuilder(startPose)
                .strafeToLinearHeading(shootPose.position, shootPose.heading)
                .build();

        // נסיעה לחנייה
        Action driveToPark = robot.drive.actionBuilder(shootPose)
                .strafeTo(parkPosition)
                .build();

        return new SequentialAction(
                // ParallelAction = מריץ כמה פעולות בו-זמנית: נוסעים ובמקביל מסובבים את השוטר
                new ParallelAction(
                        driveToShoot,
                        robot.shooter.spinUpAction()
                ),
                robot.shootAction(),     // יורים את 4 הכדורים הטעונים
                robot.shooter.stopAction(),
                driveToPark              // חנייה ב-LOADING ZONE
        );
    }

    /**
     * ממיר מיקום של הברית הכחולה למיקום של הברית שלנו.
     * TODO: לבדוק על המגרש! ההנחה: הצד האדום הוא שיקוף של הכחול (y הופך סימן, הזווית הופכת סימן).
     */
    private Pose2d forAlliance(Pose2d bluePose) {
        if (alliance == Alliance.BLUE) {
            return bluePose;
        }
        return new Pose2d(
                bluePose.position.x,
                -bluePose.position.y,
                -bluePose.heading.toDouble());
    }
}
