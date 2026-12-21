package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.acmerobotics.roadrunner.InstantAction;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.PoseVelocity2d;
import com.acmerobotics.roadrunner.Rotation2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.SleepAction;
import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.util.ActionRunner;
import org.firstinspires.ftc.teamcode.util.MatchTimer;
import org.firstinspires.ftc.teamcode.util.PoseStorage;

/**
 * ה-TeleOp הראשי. שני נהגים. מיפוי הכפתורים זהה ל-TeleOp הקודם של הקבוצה.
 * אותו TeleOp משמש את שתי הבריתות (כמו קודם: TeleopRed ו-TeleopBlue היו זהים).
 *
 * gamepad1 – נהג:
 *   סטיק שמאלי        – נסיעה Field-Centric (קדימה = הרחק מהנהג, לא משנה לאן הרובוט מסתכל)
 *   סטיק ימני (X)     – סיבוב
 *   options           – איפוס כיוון: לסובב את הרובוט כך שיסתכל הרחק מהנהג, ואז ללחוץ
 *   כתף ימנית (RB)    – לחיצה ממושכת: איסוף (איסוף + הובלה פנימה)
 *   כתף שמאלית (LB)   – לחיצה ממושכת: הוצאה (איסוף + הובלה החוצה)
 *   הדק ימני (RT)     – הפעלת השוטר
 *   הדק שמאלי (LT)    – עצירת השוטר
 *   X                 – (בעתיד) כיוון אוטומטי ל-HIVE – עוד לא קיים בקוד החדש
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

    /**
     * הכיוון (ברדיאנים, במערכת הצירים של Road Runner) ש"קדימה" של הנהג מצביע אליו.
     * 90° – כמו בקוד הקודם של הקבוצה, לשתי הבריתות.
     * (המסלולים האוטונומיים כתובים באותה מערכת צירים לשתי הבריתות – ראו MainAuto.)
     */
    public static double DRIVER_FORWARD_HEADING = Math.toRadians(90);

    private Robot robot;
    private final ActionRunner actions = new ActionRunner();
    private final MatchTimer matchTimer = new MatchTimer();

    /** הכיוון ש"קדימה" של הנהג מצביע אליו, ביחס למגרש. משתנה כשלוחצים options. */
    private double driverForwardHeading = DRIVER_FORWARD_HEADING;

    @Override
    public void runOpMode() {
        // ================= INIT =================
        // שימו לב: כאן לא מזיזים שום מנוע או סרבו! (חוק G403)
        robot = new Robot(hardwareMap, PoseStorage.currentPose);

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
            driverForwardHeading = robot.drive.localizer.getPose().heading.toDouble();
        }

        // TODO (בעתיד): gamepad1.x – כיוון אוטומטי ל-HIVE עם ה-Limelight.
        //       כשיהיה: כל עוד הכיוון האוטומטי פעיל, הוא שולט בסיבוב,
        //       ותזוזה של סטיק מבטלת אותו – כמו בקוד הקודם.

        // בג'ויסטיק, "למעלה" הוא מספר שלילי – לכן המינוס
        double forward = applyDeadband(-gamepad1.left_stick_y);
        double left = applyDeadband(-gamepad1.left_stick_x);
        double turn = applyDeadband(-gamepad1.right_stick_x);

        // Field-Centric: מסובבים את הכיוון שהנהג ביקש בזווית שבין "קדימה של הנהג" ל"קדימה של הרובוט".
        // כך "קדימה" בסטיק תמיד מרחיק את הרובוט מהנהג.
        double robotHeading = robot.drive.localizer.getPose().heading.toDouble();
        Vector2d driverInput = new Vector2d(forward, left);
        Vector2d robotInput = Rotation2d.exp(driverForwardHeading - robotHeading).times(driverInput);

        robot.drive.setDrivePowers(new PoseVelocity2d(robotInput, turn));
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
                    new SleepAction(RobotConstants.SHOOTER_REVERSE_TIME_SEC),
                    new InstantAction(() -> robot.shooter.stop())
            ));
        }
    }

    /** מחזיר 0 אם הסטיק כמעט במרכז – כדי שהרובוט לא יזחל לבד. */
    private double applyDeadband(double value) {
        return Math.abs(value) > RobotConstants.STICK_DEADBAND ? value : 0.0;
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
        telemetry.update();
    }
}
