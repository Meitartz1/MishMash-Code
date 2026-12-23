package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.acmerobotics.roadrunner.InstantAction;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.SleepAction;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.subsystems.drivetrain.DrivetrainConstants;
import org.firstinspires.ftc.teamcode.subsystems.shooter.ShooterConstants;
import org.firstinspires.ftc.teamcode.util.ActionRunner;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.HiveLock;
import org.firstinspires.ftc.teamcode.util.MatchTimer;
import org.firstinspires.ftc.teamcode.util.PoseStorage;

/**
 * ה-TeleOp הראשי. שני נהגים. מיפוי הכפתורים זהה ל-TeleOp הקודם של הקבוצה.
 * אותו TeleOp משמש את שתי הבריתות (כמו קודם: TeleopRed ו-TeleopBlue היו זהים).
 *
 * gamepad1 – נהג:
 *   סטיק שמאלי        – נסיעה Field-Centric (קדימה = הרחק מהנהג, לא משנה לאן הרובוט מסתכל)
 *   סטיק ימני (X)     – סיבוב
 *   options           – איפוס כיוון בלבד, מכל מקום: לסובב את הרובוט כך שיסתכל הרחק מהנהג, ואז ללחוץ
 *   share             – איפוס כללי (מיקום וכיוון): להצמיד את הרובוט לפינה של ה-GARDEN שלנו, כשהאיסוף פונה
 *                       לצד של ה-LOADING ZONE של הברית השנייה, ואז ללחוץ. לא ללחוץ במקום אחר!
 *   כתף ימנית (RB)    – לחיצה ממושכת: איסוף (איסוף + הובלה פנימה)
 *   כתף שמאלית (LB)   – לחיצה ממושכת: הוצאה (איסוף + הובלה החוצה)
 *   הדק ימני (RT)     – הפעלת השוטר. כשנעולים על ה-HIVE, המהירות משתנה לבד לפי המרחק
 *   הדק שמאלי (LT)    – עצירת השוטר
 *   X                 – נעילה על ה-HIVE: הרובוט מסתובב ל-CELL הקרוב של הברית שלנו ונשאר מכוון
 *                       אליו, גם תוך כדי נסיעה עם הסטיק השמאלי. לפי האודומטריה, עם תיקון של המצלמה.
 *                       רטט = המיקום לא ידוע (לא אופס) וגם המצלמה לא רואה CELL שלנו.
 *                       ביטול: הזזת הסטיק הימני לכל כיוון. נעילה מחדש: רק בלחיצה נוספת
 *
 * gamepad2 – מפעיל:
 *   כתף שמאלית (LB)   – לחיצה ממושכת: מעצור פתוח (ירי). כשעוזבים – המעצור נסגר
 *   A                 – רמפת FLOWER למטה
 *   B                 – רמפת FLOWER למעלה
 *   D-pad שמאלה       – השוטר מסתובב אחורה ל-2 שניות (שחרור כדור תקוע)
 *
 * איך יורים: מפעילים שוטר (gamepad1 RT), ואז gamepad2 מחזיק LB (מעצור פתוח)
 *            ו-gamepad1 מחזיק RB (איסוף + הובלה דוחפים את הכדורים לשוטר).
 */
@TeleOp(name = "Main TeleOp", group = "MishMash")
public class MainTeleOp extends LinearOpMode {

    /** מוצג ב-telemetry, כדי לוודא שהקוד שעל הרובוט הוא הקוד העדכני. לשנות בכל עדכון. */
    private static final String CODE_VERSION = "2026-12-23 / 4";

    private Robot robot;
    private HiveLock hiveLock;
    private final ActionRunner actions = new ActionRunner();
    private final MatchTimer matchTimer = new MatchTimer();

    /** האם יודעים איפה הרובוט: אחרי אוטונומי, או אחרי איפוס בפינה. */
    private boolean poseKnown = false;

    // לבדיקת הנעילה: כמה פעמים נלחץ X (ריבוע ב-PS4), וכמה פעמים הסטיק הימני ביטל נעילה
    private int lockPresses = 0;
    private int lockCancels = 0;

    @Override
    public void runOpMode() {
        // ================= INIT =================
        // שימו לב: כאן לא מזיזים שום מנוע או סרבו! (חוק G403)
        robot = new Robot(hardwareMap, PoseStorage.currentPose);

        hiveLock = new HiveLock(robot.vision);

        // הברית מגיעה מהאוטונומי. אם לא הרצנו אוטונומי (אימון) – בוחרים כאן.
        while (opModeInInit()) {
            if (gamepad1.xWasPressed()) PoseStorage.alliance = Alliance.BLUE;
            if (gamepad1.bWasPressed()) PoseStorage.alliance = Alliance.RED;
            telemetry.addData("גרסת קוד", CODE_VERSION);
            telemetry.addData("מצב", "מוכן – לחצו ▶");
            telemetry.addData("ברית (X=כחול, B=אדום)", PoseStorage.alliance);
            telemetry.addData("מיקום מהאוטונומי", PoseStorage.poseKnown ? "יש" : "אין – לאפס בפינה (SHARE) אחרי ▶");
            telemetry.update();
        }

        if (isStopRequested()) return;

        // ================= START =================
        robot.start();
        poseKnown = PoseStorage.poseKnown;
        PoseStorage.poseKnown = false; // בפעם הבאה הרובוט כבר יהיה במקום אחר
        gamepad1.xWasPressed(); // "בולע" לחיצה שנשארה מה-INIT (בחירת ברית), כדי שלא תפעיל נעילה
        matchTimer.start();

        // ================= LOOP =================
        // הלולאה רצה עשרות פעמים בשנייה. אסור להשתמש כאן ב-sleep() – זה יקפיא את הנהיגה.
        while (opModeIsActive()) {
            robot.update();
            drive();
            driverMechanisms();
            operatorMechanisms();
            actions.update();
            matchTimer.update(gamepad1, gamepad2);
            showTelemetry();
        }

        // ================= STOP =================
        robot.stopAll();
    }

    /** נהיגה Field-Centric עם gamepad1. */
    private void drive() {
        // איפוס כיוון: הנהג מסובב את הרובוט כך שיסתכל הרחק ממנו, ולוחץ options
        if (gamepad1.optionsWasPressed()) {
            robot.drive.resetDriverForward();
        }
        // איפוס כללי: הרובוט צמוד לפינה של ה-GARDEN, ולוחצים share
        if (gamepad1.shareWasPressed()) {
            robot.drive.resetPoseInGardenCorner();
            poseKnown = true;
            hiveLock.unlock(); // הנעילה חושבה לפי המיקום הישן
        }

        // בג'ויסטיק, "למעלה" הוא מספר שלילי – לכן המינוס
        double forward = applyDeadband(-gamepad1.left_stick_y);
        double left = applyDeadband(-gamepad1.left_stick_x);
        double turn = applyDeadband(-gamepad1.right_stick_x);

        Pose2d pose = robot.drive.getPose();

        // נעילה על ה-HIVE: רק לחיצה חדשה על X (ריבוע ב-PS4) נועלת.
        // הסטיק השמאלי ממשיך להסיע כרגיל ולא מבטל.
        if (gamepad1.xWasPressed()) {
            lockPresses++;
            if (!hiveLock.lock(PoseStorage.alliance, pose, poseKnown)) {
                gamepad1.rumble(200); // לא יודעים איפה הרובוט, וגם המצלמה לא רואה CELL שלנו
            }
        }
        // כל תזוזה של הסטיק הימני, לכל כיוון, מבטלת לגמרי – עד הלחיצה הבאה על X
        boolean rightStickMoved = turn != 0 || applyDeadband(gamepad1.right_stick_y) != 0;
        if (rightStickMoved && hiveLock.isLocked()) {
            hiveLock.unlock();
            lockCancels++;
        }
        if (hiveLock.isLocked()) {
            turn = hiveLock.calculateTurn(pose, robot.drive.getHeadingVelocity());
        }

        robot.drive.driveFieldCentric(forward, left, turn);
    }

    /** gamepad1: איסוף והשוטר. */
    private void driverMechanisms() {
        // ----- איסוף + הובלה (לחיצה ממושכת) -----
        if (gamepad1.right_bumper) {
            robot.collect();
        } else if (gamepad1.left_bumper) {
            robot.eject();
        } else {
            robot.stopCollecting();
        }

        // ----- שוטר -----
        // right_trigger הוא מספר בין 0 ל-1 (כמה עמוק לחצו). מעל 0.5 = לחוץ.
        if (gamepad1.right_trigger > 0.5) {
            robot.shooter.spinUp();
        } else if (gamepad1.left_trigger > 0.5) {
            robot.shooter.stop();
        }
        // נעולים על ה-HIVE? מתאימים את המהירות למרחק. לא מפעיל שוטר כבוי.
        // אחרי ביטול הנעילה המרחק הוא NaN, ולכן השוטר נשאר במהירות האחרונה.
        robot.shooter.adjustForDistance(hiveLock.getDistanceInches(robot.drive.getPose()));
    }

    /** gamepad2: מעצור, FLOWER, שוטר אחורה. */
    private void operatorMechanisms() {
        // ----- מעצור (לחיצה ממושכת = פתוח) -----
        if (gamepad2.left_bumper) {
            robot.stopper.open();
        } else {
            robot.stopper.close();
        }

        // ----- FLOWER -----
        if (gamepad2.a) {
            robot.flower.down();
        }
        if (gamepad2.b) {
            robot.flower.up();
        }

        // ----- שוטר אחורה ל-2 שניות -----
        // דרך ActionRunner – כך הנהיגה ממשיכה לעבוד בזמן ההמתנה (בלי sleep)
        if (gamepad2.dpadLeftWasPressed()) {
            actions.add(new SequentialAction(
                    new InstantAction(() -> robot.shooter.reverse()),
                    new SleepAction(ShooterConstants.SHOOTER_REVERSE_TIME_SEC),
                    new InstantAction(() -> robot.shooter.stop())
            ));
        }
    }

    /** מחזיר 0 אם הסטיק כמעט במרכז – כדי שהרובוט לא יזחל לבד. */
    private double applyDeadband(double value) {
        return Math.abs(value) > DrivetrainConstants.STICK_DEADBAND ? value : 0.0;
    }

    private void showTelemetry() {
        Pose2d pose = robot.drive.getPose();
        telemetry.addData("גרסת קוד", CODE_VERSION);
        telemetry.addData("זמן שנותר", "%.0f", matchTimer.secondsLeft());
        telemetry.addData("FLOWER פתוח (דקה אחרונה)", matchTimer.isFlowerUnlocked());
        telemetry.addData("מיקום", "x=%.1f  y=%.1f  זווית=%.0f°",
                pose.position.x, pose.position.y, Math.toDegrees(pose.heading.toDouble()));
        telemetry.addData("ברית", PoseStorage.alliance);
        telemetry.addData("נעילה על HIVE", hiveLock.isLocked()
                ? hiveLock.getCell() + (hiveLock.isOnTarget() ? " – מכוון" : " – מסתובב")
                : "כבויה");
        telemetry.addData("כיוון לפי", poseKnown ? "אודומטריה + מצלמה" : "מצלמה בלבד – לאפס בפינה (SHARE)");
        double distance = hiveLock.getDistanceInches(pose);
        telemetry.addData("מרחק מה-HIVE", Double.isNaN(distance) ? "–" : String.format("%.1f", distance));
        telemetry.addData("תיקון המצלמה", "%.1f°", hiveLock.getCorrectionDegrees());
        telemetry.addData("נעילה: לחיצות / ביטולים", "%d / %d", lockPresses, lockCancels);
        telemetry.addData("X לחוץ | סטיק ימני", "%b | x=%.2f y=%.2f",
                gamepad1.x, gamepad1.right_stick_x, gamepad1.right_stick_y);
        telemetry.addData("איסוף", robot.intake.getState());
        telemetry.addData("הובלה", robot.transfer.getState());
        telemetry.addData("שוטר (ticks/s)", "%.0f / %.0f",
                robot.shooter.getCurrentVelocity(), robot.shooter.getTargetVelocity());
        telemetry.addData("שוטר מוכן", robot.shooter.isReady());
        telemetry.addData("מעצור", robot.stopper.isOpen() ? "פתוח" : "סגור");
        telemetry.addData("FLOWER רמפה", robot.flower.isDown() ? "למטה" : "למעלה");
        telemetry.update();
    }
}
