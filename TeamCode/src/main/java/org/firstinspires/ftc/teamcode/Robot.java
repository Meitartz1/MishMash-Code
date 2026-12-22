package org.firstinspires.ftc.teamcode;

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.InstantAction;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.SleepAction;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.subsystems.BallStopper;
import org.firstinspires.ftc.teamcode.subsystems.BallStopperConstants;
import org.firstinspires.ftc.teamcode.subsystems.FlowerCollector;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Transfer;
import org.firstinspires.ftc.teamcode.subsystems.Vision;

/**
 * "הרובוט" – מחזיק את כל תתי-המערכות במקום אחד.
 *
 * כל OpMode (TeleOp או אוטונומי) מתחיל כך:
 *     Robot robot = new Robot(hardwareMap, startPose);
 * ומקבל את כל המנגנונים מוכנים: robot.intake, robot.shooter וכו'.
 *
 * כאן נמצאים גם רצפים שמשלבים כמה מנגנונים יחד (כמו רצף הירי).
 */
public class Robot {

    // public final = כל OpMode יכול להשתמש בהם, אבל אי אפשר להחליף אותם באובייקט אחר
    public final MecanumDrive drive;
    public final Intake intake;
    public final Transfer transfer;
    public final Shooter shooter;
    public final FlowerCollector flower;
    public final BallStopper stopper;
    public final Vision vision;

    /** מהירות הסיבוב של הרובוט, ברדיאנים לשנייה. מתעדכנת ב-update(). */
    private double headingVelocity = 0;

    /**
     * יוצר את כל תתי-המערכות. נקרא ב-init – ולכן לא מזיז שום דבר (חוק G403).
     *
     * @param startPose המיקום שהרובוט מתחיל בו על המגרש (Road Runner צריך לדעת אותו)
     */
    public Robot(HardwareMap hardwareMap, Pose2d startPose) {
        // MecanumDrive מגיע מ-Road Runner. הוא גם מפעיל bulk reads (קריאה מהירה מה-Hub).
        drive = new MecanumDrive(hardwareMap, startPose);
        intake = new Intake(hardwareMap);
        transfer = new Transfer(hardwareMap);
        shooter = new Shooter(hardwareMap);
        flower = new FlowerCollector(hardwareMap);
        stopper = new BallStopper(hardwareMap);
        vision = new Vision(hardwareMap);
    }

    /**
     * לקרוא פעם אחת מיד אחרי שלוחצים ▶ (אחרי waitForStart).
     * כאן שולחים את הפקודות הראשונות לסרבואים – רק עכשיו מותר להם לזוז.
     */
    public void start() {
        stopper.close(); // ברירת מחדל: מעצור סגור (מצב איסוף)
        flower.up();     // רמפה למעלה (מצב נסיעה)
    }

    /** לקרוא בכל סיבוב של הלולאה ב-TeleOp. */
    public void update() {
        // מעדכן את המיקום מה-Pinpoint, ומקבל בחזרה את מהירות הרובוט
        headingVelocity = drive.updatePoseEstimate().angVel;
        shooter.update(); // בקר המהירות של השוטר
    }

    public double getHeadingVelocity() {
        return headingVelocity;
    }

    /**
     * עוטף Action של האוטונומי כך שבכל צעד שלו גם בקר השוטר מתעדכן.
     * בלי זה השוטר לא היה שומר על מהירות בזמן נסיעה באוטונומי.
     * (את המיקום לא צריך לעדכן כאן – Road Runner מעדכן אותו בעצמו בזמן נסיעה.)
     *
     * דוגמה: Actions.runBlocking(robot.withUpdates(autoSequence));
     */
    public Action withUpdates(Action action) {
        return new Action() {
            @Override
            public boolean run(@NonNull TelemetryPacket packet) {
                shooter.update();
                return action.run(packet);
            }
        };
    }

    /** עוצר את כל המנגנונים (חוק G404 – הרובוט עוצר בסוף המשחק). */
    public void stopAll() {
        intake.off();
        transfer.off();
        shooter.stop();
    }

    // =====================================================================
    // רצפים (Actions) שמשלבים כמה מנגנונים
    // =====================================================================

    // ---------- איסוף ----------

    /** איסוף: האיסוף וההובלה מכניסים כדורים (המעצור סגור, אז הכדורים נעצרים לפני השוטר). */
    public void collect() {
        intake.on();
        transfer.feed();
    }

    /** הוצאה: האיסוף וההובלה מוציאים כדורים החוצה. */
    public void eject() {
        intake.reverse();
        transfer.reverse();
    }

    /** עוצר את האיסוף וההובלה. */
    public void stopCollecting() {
        intake.off();
        transfer.off();
    }

    public Action collectAction() {
        return new InstantAction(() -> collect());
    }

    public Action stopCollectingAction() {
        return new InstantAction(() -> stopCollecting());
    }

    /** ירי עם זמן הזנה ברירת מחדל (RobotConstants.SHOOT_FEED_TIME_SEC). */
    public Action shootAction() {
        return shootAction(RobotConstants.SHOOT_FEED_TIME_SEC);
    }

    /**
     * רצף ירי מלא. עובד גם באוטונומי וגם ב-TeleOp.
     *
     *   1. מסובבים את השוטר ומחכים שיגיע למהירות.
     *   2. פותחים את המעצור.
     *   3. ההובלה והאיסוף דוחפים יחד את הכדורים לשוטר.
     *      (האיסוף עוזר לדחוף את הכדורים האחרונים אל ההובלה.)
     *   4. עוצרים את ההובלה, מחזירים את האיסוף למצב שהיה לפני הירי, וסוגרים את המעצור.
     *
     * SequentialAction = מריץ את הפעולות אחת אחרי השנייה, לפי הסדר.
     * אם השוטר כבר מסתובב (למשל במהירות של מסלול אוטונומי) – הרצף לא משנה את המהירות.
     * השוטר נשאר מסתובב בסוף, כדי שהירי הבא יהיה מהיר. לעצור עם shooter.stop().
     *
     * @param feedTimeSec כמה שניות ההובלה דוחפת כדורים לשוטר
     */
    public Action shootAction(double feedTimeSec) {
        return new SequentialAction(
                shooter.ensureSpinningAction(),
                shooter.waitUntilReadyAction(),
                stopper.openAction(),
                new SleepAction(BallStopperConstants.STOPPER_MOVE_TIME_SEC),
                // זוכרים אם האיסוף היה דולק לפני הירי, ואז מדליקים אותו
                new InstantAction(() -> {
                    intakeStateBeforeShot = intake.getState();
                    intake.on();
                }),
                transfer.feedAction(),
                new SleepAction(feedTimeSec),
                transfer.offAction(),
                // מחזירים את האיסוף למצב שהיה לפני הירי (דולק / כבוי)
                new InstantAction(() -> intake.setState(intakeStateBeforeShot)),
                stopper.closeAction()
        );
    }

    /** מצב האיסוף לפני רצף הירי – כדי להחזיר אותו בסוף. */
    private Intake.State intakeStateBeforeShot = Intake.State.OFF;
}
