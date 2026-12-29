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
import org.firstinspires.ftc.teamcode.util.HiveAim;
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
 *   הדק ימני (RT)     – הפעלת השוטר. כשהצריח עוקב, המהירות משתנה לבד לפי המרחק
 *   הדק שמאלי (LT)    – עצירת השוטר
 *   X                 – כיבוי והדלקה של המעקב. כבוי = הצריח חוזר ל-0 (אחורה) ונשאר שם.
 *                       אם הצריח בתקלה: לחיצה מנקה אותה ומנסה שוב
 *
 * הצריח עוקב לבד אחרי ה-CELL הקרוב של הברית שלנו מרגע ▶, בלי ללחוץ על כלום.
 * אם המיקום לא ידוע (לא רץ אוטונומי), הוא מחכה ב-0 (אחורה) עד שמאפסים בפינה (share).
 *
 * gamepad2 – מפעיל:
 *   כתף שמאלית (LB)   – לחיצה ממושכת: מעצור פתוח (ירי). כשעוזבים – המעצור נסגר
 *   A                 – רמפת FLOWER למטה (כרגע כבוי: המנגנון לא מותקן)
 *   B                 – רמפת FLOWER למעלה (כרגע כבוי)
 *   D-pad שמאלה       – השוטר מסתובב אחורה ל-2 שניות (שחרור כדור תקוע)
 *
 * איך יורים: מפעילים שוטר (gamepad1 RT), ואז gamepad2 מחזיק LB (מעצור פתוח)
 *            ו-gamepad1 מחזיק RB (איסוף + הובלה דוחפים את הכדורים לשוטר).
 */
@TeleOp(name = "Main TeleOp", group = "MishMash")
public class MainTeleOp extends LinearOpMode {

    /** מוצג ב-telemetry, כדי לוודא שהקוד שעל הרובוט הוא הקוד העדכני. לשנות בכל עדכון. */
    private static final String CODE_VERSION = "2026-12-29 / 7";

    private Robot robot;
    private final HiveAim hiveAim = new HiveAim();
    private boolean trackingEnabled = true; // X מכבה ומדליק
    private final ActionRunner actions = new ActionRunner();
    private final MatchTimer matchTimer = new MatchTimer();

    /** האם יודעים איפה הרובוט: אחרי אוטונומי, או אחרי איפוס בפינה. */
    private boolean poseKnown = false;

    @Override
    public void runOpMode() {
        // ================= INIT =================
        // שימו לב: כאן לא מזיזים שום מנוע או סרבו! (חוק G403)
        robot = new Robot(hardwareMap, PoseStorage.currentPose);

        // הברית מגיעה מהאוטונומי. אם לא הרצנו אוטונומי (אימון) – בוחרים כאן.
        while (opModeInInit()) {
            if (gamepad1.xWasPressed()) PoseStorage.alliance = Alliance.BLUE;
            if (gamepad1.bWasPressed()) PoseStorage.alliance = Alliance.RED;
            if (gamepad1.aWasPressed()) robot.turret.zeroHere(); // לא מזיז, רק קובע שכאן 0
            telemetry.addData("גרסת קוד", CODE_VERSION);
            telemetry.addData("מצב", "מוכן – לחצו ▶");
            telemetry.addData("ברית (X=כחול, B=אדום)", PoseStorage.alliance);
            telemetry.addData("מיקום מהאוטונומי", PoseStorage.poseKnown ? "יש" : "אין – לאפס בפינה (SHARE) אחרי ▶");
            telemetry.addData("זווית הצריח", "%.0f°. 0 = הפוך מהאיסוף. לא מדויק? להציב ביד וללחוץ A",
                    robot.turret.getDegrees());
            telemetry.update();
        }

        if (isStopRequested()) return;

        // ================= START =================
        robot.start();
        poseKnown = PoseStorage.poseKnown;
        PoseStorage.poseKnown = false; // בפעם הבאה הרובוט כבר יהיה במקום אחר
        gamepad1.xWasPressed(); // "בולע" לחיצה שנשארה מה-INIT (בחירת ברית), כדי שלא תכבה את המעקב
        matchTimer.start();

        // ================= LOOP =================
        // הלולאה רצה עשרות פעמים בשנייה. אסור להשתמש כאן ב-sleep() – זה יקפיא את הנהיגה.
        while (opModeIsActive()) {
            robot.update();
            drive();
            aimTurret();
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
        }

        // בג'ויסטיק, "למעלה" הוא מספר שלילי – לכן המינוס
        double forward = applyDeadband(-gamepad1.left_stick_y);
        double left = applyDeadband(-gamepad1.left_stick_x);
        double turn = applyDeadband(-gamepad1.right_stick_x);

        robot.drive.driveFieldCentric(forward, left, turn);
    }

    /** הצריח: עוקב לבד אחרי ה-HIVE. הנהג רק נוסע. */
    private void aimTurret() {
        if (gamepad1.xWasPressed()) {
            if (robot.turret.hasFault()) {
                robot.turret.clearFault();
                trackingEnabled = true;
            } else {
                trackingEnabled = !trackingEnabled;
            }
        }
        if (isTracking()) {
            hiveAim.aim(robot.turret, PoseStorage.alliance, robot.drive.getPose(), robot.drive.getHeadingVelocity());
        } else {
            robot.turret.setTargetDegrees(0); // אחורה, הפוך מהאיסוף
        }
    }

    /** עוקבים רק אם המעקב דולק ויודעים איפה הרובוט. */
    private boolean isTracking() {
        return trackingEnabled && poseKnown;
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
        // הצריח עוקב? מתאימים את המהירות למרחק. לא מפעיל שוטר כבוי.
        // כשהמעקב כבוי השוטר נשאר במהירות האחרונה.
        if (isTracking()) {
            robot.shooter.adjustForDistance(HiveAim.distanceToNearestCell(robot.drive.getPose()));
        }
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
        telemetry.addData("צריח", turretStatus());
        telemetry.addData("זווית הצריח / יעד", "%.1f / %.1f",
                robot.turret.getDegrees(), robot.turret.getTargetDegrees());
        telemetry.addData("מרחק מה-HIVE", poseKnown
                ? String.format("%.1f", HiveAim.distanceToNearestCell(pose)) : "–");
        telemetry.addData("איסוף", robot.intake.getState());
        telemetry.addData("הובלה", robot.transfer.getState());
        telemetry.addData("שוטר (ticks/s)", "%.0f / %.0f",
                robot.shooter.getCurrentVelocity(), robot.shooter.getTargetVelocity());
        telemetry.addData("שוטר מוכן", robot.shooter.isReady());
        telemetry.addData("מעצור", robot.stopper.isOpen() ? "פתוח" : "סגור");
        telemetry.addData("FLOWER רמפה", !robot.flower.isInstalled() ? "לא מותקן" : robot.flower.isDown() ? "למטה" : "למעלה");
        telemetry.update();
    }

    /** מה הצריח עושה עכשיו, במילים. */
    private String turretStatus() {
        if (robot.turret.hasFault()) return "תקלה! X מנסה שוב";
        if (!trackingEnabled) return "מעקב כבוי, ב-0 (X מדליק)";
        if (!poseKnown) return "המיקום לא ידוע – לאפס בפינה (SHARE)";
        if (!robot.turret.isReachable()) return "הצריח לא מגיע לכיוון הזה – לסובב את הרובוט";
        return hiveAim.getCell() + (robot.turret.isOnTarget() ? " – מכוון" : " – מסתובב");
    }
}
