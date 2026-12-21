package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.PoseVelocity2d;
import com.acmerobotics.roadrunner.Rotation2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.util.ActionRunner;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.MatchTimer;
import org.firstinspires.ftc.teamcode.util.PoseStorage;

/**
 * ה-TeleOp הראשי. שני נהגים:
 *
 * gamepad1 – נהג (הנעה, Field-Centric):
 *   סטיק שמאלי      – נסיעה (קדימה = הרחק מהנהג, תמיד, לא משנה לאן הרובוט מסתכל)
 *   סטיק ימני (X)   – סיבוב
 *   הדק ימני        – מצב איטי
 *   options         – איפוס כיוון: לסובב את הרובוט כך שיסתכל הרחק מהנהג, ואז ללחוץ
 *
 * gamepad2 – מפעיל (מנגנונים):
 *   כתף ימנית (RB)  – איסוף: הדלקה / כיבוי
 *   כתף שמאלית (LB) – לחיצה ממושכת: הוצאת כדורים (איסוף + הובלה אחורה)
 *   A               – רצף ירי מלא
 *   Y               – סיבוב השוטר מראש (כדי שהירי יהיה מהיר יותר)
 *   B               – ביטול רצף הירי: עוצר שוטר, הובלה ואיסוף וסוגר את המעצור
 *   X               – רמפת FLOWER: למטה / למעלה
 *
 * TODO: לשנות את הכפתורים לפי מה שהנהגים מעדיפים.
 */
@TeleOp(name = "Main TeleOp", group = "MishMash")
public class MainTeleOp extends LinearOpMode {

    // TODO: לכוונן – לאיזה כיוון (ברדיאנים, במערכת הצירים של Road Runner) "קדימה" של הנהג
    //       מצביע בכל ברית. אפשר תמיד לתקן תוך כדי משחק עם כפתור options.
    public static double RED_DRIVER_FORWARD_HEADING = Math.toRadians(90);
    public static double BLUE_DRIVER_FORWARD_HEADING = Math.toRadians(-90);

    private Robot robot;
    private final ActionRunner actions = new ActionRunner();
    private final MatchTimer matchTimer = new MatchTimer();

    /** הכיוון ש"קדימה" של הנהג מצביע אליו, ביחס למגרש. */
    private double driverForwardHeading;

    @Override
    public void runOpMode() {
        // ================= INIT =================
        // שימו לב: כאן לא מזיזים שום מנוע או סרבו! (חוק G403)
        robot = new Robot(hardwareMap, PoseStorage.currentPose);

        driverForwardHeading = (PoseStorage.alliance == Alliance.RED)
                ? RED_DRIVER_FORWARD_HEADING
                : BLUE_DRIVER_FORWARD_HEADING;

        telemetry.addData("ברית", PoseStorage.alliance);
        telemetry.addData("מצב", "מוכן – לחצו ▶");
        telemetry.update();

        waitForStart();

        // ================= START =================
        robot.start();
        matchTimer.start();

        // ================= LOOP =================
        // הלולאה רצה עשרות פעמים בשנייה. אסור להשתמש כאן ב-sleep() – זה יקפיא את הנהיגה.
        while (opModeIsActive()) {
            robot.update();
            drive();
            mechanisms();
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
            driverForwardHeading = robot.drive.localizer.getPose().heading.toDouble();
        }

        // בג'ויסטיק, "למעלה" הוא מספר שלילי – לכן המינוס
        double forward = -gamepad1.left_stick_y;
        double left = -gamepad1.left_stick_x;
        double turn = -gamepad1.right_stick_x;

        // מצב איטי
        if (gamepad1.right_trigger > 0.5) {
            forward *= RobotConstants.SLOW_MODE_MULTIPLIER;
            left *= RobotConstants.SLOW_MODE_MULTIPLIER;
            turn *= RobotConstants.SLOW_MODE_MULTIPLIER;
        }

        // Field-Centric: מסובבים את הכיוון שהנהג ביקש בזווית שבין "קדימה של הנהג" ל"קדימה של הרובוט".
        // כך "קדימה" בסטיק תמיד מרחיק את הרובוט מהנהג.
        double robotHeading = robot.drive.localizer.getPose().heading.toDouble();
        Vector2d driverInput = new Vector2d(forward, left);
        Vector2d robotInput = Rotation2d.exp(driverForwardHeading - robotHeading).times(driverInput);

        robot.drive.setDrivePowers(new PoseVelocity2d(robotInput, turn));
    }

    /** הפעלת המנגנונים עם gamepad2. */
    private void mechanisms() {
        // ----- איסוף -----
        // WasPressed = true רק בסיבוב שבו הכפתור נלחץ (לא כל עוד מחזיקים). כך לחיצה אחת = פעולה אחת.
        if (gamepad2.rightBumperWasPressed()) {
            robot.intake.toggle();
        }

        // הוצאת כדורים – כל עוד מחזיקים
        if (gamepad2.left_bumper) {
            robot.intake.reverse();
            robot.transfer.reverse();
        } else if (gamepad2.leftBumperWasReleased()) {
            robot.intake.off();
            robot.transfer.off();
        }

        // ----- ירי -----
        if (gamepad2.aWasPressed() && !actions.isBusy()) {
            actions.add(robot.shootAction());
        }
        if (gamepad2.yWasPressed()) {
            robot.shooter.spinUp();
        }
        if (gamepad2.bWasPressed()) {
            actions.clear();
            robot.shooter.stop();
            robot.transfer.off();
            robot.intake.off();
            robot.stopper.close();
        }

        // ----- FLOWER -----
        if (gamepad2.xWasPressed()) {
            robot.flower.toggle();
        }
    }

    private void showTelemetry() {
        Pose2d pose = robot.drive.localizer.getPose();
        telemetry.addData("זמן שנותר", "%.0f", matchTimer.secondsLeft());
        telemetry.addData("FLOWER פתוח (דקה אחרונה)", matchTimer.isFlowerUnlocked());
        telemetry.addData("מיקום", "x=%.1f  y=%.1f  זווית=%.0f°",
                pose.position.x, pose.position.y, Math.toDegrees(pose.heading.toDouble()));
        telemetry.addData("איסוף", robot.intake.getState());
        telemetry.addData("הובלה", robot.transfer.getState());
        telemetry.addData("שוטר (ticks/s)", "%.0f / %.0f",
                robot.shooter.getCurrentVelocity(), robot.shooter.getTargetVelocity());
        telemetry.addData("שוטר מוכן", robot.shooter.isReady());
        telemetry.addData("מעצור", robot.stopper.isOpen() ? "פתוח" : "סגור");
        telemetry.addData("FLOWER רמפה", robot.flower.isDown() ? "למטה" : "למעלה");
        telemetry.addData("רצף ירי רץ", actions.isBusy());
        telemetry.update();
    }
}
