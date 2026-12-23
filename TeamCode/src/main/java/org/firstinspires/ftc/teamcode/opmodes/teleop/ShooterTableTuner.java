package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.acmerobotics.roadrunner.Pose2d;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.subsystems.drivetrain.DrivetrainConstants;
import org.firstinspires.ftc.teamcode.subsystems.shooter.ShooterConstants;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.HiveLock;
import org.firstinspires.ftc.teamcode.util.PoseStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * תוכנית מדידה (לא למשחק): מוצאים באיזו מהירות שוטר הכדורים נכנסים מכל מרחק,
 * וממלאים את SHOT_TABLE ב-ShooterConstants. הכול בשלט אחד (gamepad1).
 *
 * איך מודדים:
 *   1. ב-INIT בוחרים ברית: X (ריבוע) = כחול, B (עיגול) = אדום. לוחצים ▶.
 *   2. מצמידים את הרובוט לפינה של ה-GARDEN שלנו (כמו ב-TeleOp) ולוחצים share.
 *   3. נוסעים לנקודת ירי ולוחצים X (ריבוע): הרובוט מתכוון, והמרחק מופיע במסך.
 *   4. RT מפעיל את השוטר. מחכים ל"שוטר מוכן: true" ויורים: מחזיקים LB (מעצור פתוח) ואז RB.
 *   5. משנים מהירות עם החצים עד שהכדורים נכנסים כמה פעמים ברצף, ולוחצים A (איקס) לשמירה.
 *   6. חוזרים על 3-5 מכמה מרחקים, ומעתיקים את השורות מהמסך ל-SHOT_TABLE.
 *
 * הכפתורים:
 *   סטיק שמאלי / ימני – נסיעה / סיבוב (הסיבוב מבטל את הנעילה)
 *   options / share   – איפוס כיוון / איפוס כללי בפינה
 *   X                 – נעילה על ה-HIVE
 *   RB / LB           – החזקה: איסוף והובלה פנימה / פתיחת המעצור
 *   RT / LT           – הפעלת השוטר / עצירה
 *   חצים              – מהירות: למעלה/למטה 50, ימינה/שמאלה 10
 *   A / Y             – שמירת מדידה / מחיקת המדידה האחרונה
 */
@TeleOp(name = "Shooter Table Tuner", group = "Tuning")
public class ShooterTableTuner extends LinearOpMode {

    private static final double BIG_STEP = 50;
    private static final double SMALL_STEP = 10;
    private static final double MIN_VELOCITY = 500;
    private static final double MAX_VELOCITY = 3000;

    /** המדידות: {מרחק, מהירות}. static = נשמרות גם אם מפעילים את התוכנית שוב, עד שהרובוט נכבה. */
    private static final List<double[]> samples = new ArrayList<>();

    private Robot robot;
    private HiveLock hiveLock;
    private boolean poseKnown = false; // רק אחרי share. בלי מיקום אין מרחק.
    private double velocity = ShooterConstants.SHOOTER_TARGET_VELOCITY;

    @Override
    public void runOpMode() {
        robot = new Robot(hardwareMap, PoseStorage.currentPose);
        hiveLock = new HiveLock(robot.vision);

        while (opModeInInit()) {
            if (gamepad1.xWasPressed()) PoseStorage.alliance = Alliance.BLUE;
            if (gamepad1.bWasPressed()) PoseStorage.alliance = Alliance.RED;
            telemetry.addData("ברית (X=כחול, B=אדום)", PoseStorage.alliance);
            showSamples();
            telemetry.update();
        }
        if (isStopRequested()) return;

        robot.start();
        gamepad1.xWasPressed(); // "בולע" לחיצה שנשארה מה-INIT, כדי שלא תפעיל נעילה

        while (opModeIsActive()) {
            robot.update();
            drive();
            shoot();
            tune();
            showTelemetry();
        }
        robot.stopAll();
    }

    private void drive() {
        if (gamepad1.optionsWasPressed()) {
            robot.drive.resetDriverForward();
        }
        if (gamepad1.shareWasPressed()) {
            robot.drive.resetPoseInGardenCorner();
            poseKnown = true;
            hiveLock.unlock();
        }

        double forward = applyDeadband(-gamepad1.left_stick_y);
        double left = applyDeadband(-gamepad1.left_stick_x);
        double turn = applyDeadband(-gamepad1.right_stick_x);
        Pose2d pose = robot.drive.getPose();

        if (gamepad1.xWasPressed() && !hiveLock.lock(PoseStorage.alliance, pose, poseKnown)) {
            gamepad1.rumble(200);
        }
        if (turn != 0) {
            hiveLock.unlock();
        }
        if (hiveLock.isLocked()) {
            turn = hiveLock.calculateTurn(pose, robot.drive.getHeadingVelocity());
        }
        robot.drive.driveFieldCentric(forward, left, turn);
    }

    private void shoot() {
        if (gamepad1.right_bumper) {
            robot.collect();
        } else {
            robot.stopCollecting();
        }
        if (gamepad1.left_bumper) {
            robot.stopper.open();
        } else {
            robot.stopper.close();
        }
        if (gamepad1.right_trigger > 0.5) {
            robot.shooter.spinUp(velocity);
        } else if (gamepad1.left_trigger > 0.5) {
            robot.shooter.stop();
        }
    }

    private void tune() {
        if (gamepad1.dpadUpWasPressed()) velocity += BIG_STEP;
        if (gamepad1.dpadDownWasPressed()) velocity -= BIG_STEP;
        if (gamepad1.dpadRightWasPressed()) velocity += SMALL_STEP;
        if (gamepad1.dpadLeftWasPressed()) velocity -= SMALL_STEP;
        velocity = Range.clip(velocity, MIN_VELOCITY, MAX_VELOCITY);
        robot.shooter.adjustVelocity(velocity); // משפיע רק אם השוטר כבר מסתובב

        if (gamepad1.aWasPressed()) {
            double distance = distance();
            if (Double.isNaN(distance)) {
                gamepad1.rumble(200); // אין מרחק: לא אופס בפינה, או שלא נעולים
            } else {
                samples.add(new double[]{distance, velocity});
            }
        }
        if (gamepad1.yWasPressed() && !samples.isEmpty()) {
            samples.remove(samples.size() - 1);
        }
    }

    private double distance() {
        return hiveLock.getDistanceInches(robot.drive.getPose());
    }

    private double applyDeadband(double value) {
        return Math.abs(value) > DrivetrainConstants.STICK_DEADBAND ? value : 0.0;
    }

    private void showTelemetry() {
        double distance = distance();
        telemetry.addData("ברית", PoseStorage.alliance);
        if (!poseKnown) {
            telemetry.addData("מרחק", "לא ידוע – לאפס בפינה (share)");
        } else if (Double.isNaN(distance)) {
            telemetry.addData("מרחק", "לא נעולים – ללחוץ X (ריבוע)");
        } else {
            telemetry.addData("מרחק", "%.1f אינץ'", distance);
        }
        telemetry.addData("מכוון", hiveLock.isOnTarget());
        telemetry.addData("מהירות נבחרת", "%.0f", velocity);
        telemetry.addData("מהירות בפועל", "%.0f", robot.shooter.getCurrentVelocity());
        telemetry.addData("שוטר מוכן", robot.shooter.isReady());
        showSamples();
        telemetry.update();
    }

    /** מציג את המדידות בדיוק בצורה שמעתיקים ל-SHOT_TABLE. */
    private void showSamples() {
        telemetry.addData("מדידות (להעתיק ל-SHOT_TABLE)", samples.size());
        for (double[] sample : samples) {
            // Locale.US = נקודה עשרונית ולא פסיק, כדי שיהיה אפשר להעתיק לקוד
            telemetry.addLine(String.format(Locale.US, "{%.1f, %.0f},", sample[0], sample[1]));
        }
    }
}
