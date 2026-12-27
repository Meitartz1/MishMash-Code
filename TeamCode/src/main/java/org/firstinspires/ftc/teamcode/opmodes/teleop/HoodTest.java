package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.subsystems.hood.Hood;
import org.firstinspires.ftc.teamcode.subsystems.hood.HoodConstants;

/**
 * תוכנית מדידה להוד (לא למשחק): מוצאת את מיקומי הסרבו ב-43 וב-73 מעלות.
 * לא משתמשת ב-Robot, ולכן צריך רק את הסרבו Hood ב-config.
 *
 * זהירות: בלחיצה הראשונה על A הסרבו קופץ למיקום שבמסך במהירות מלאה, כי הוא לא יודע מאיפה הוא מתחיל.
 * לכן בפעם הראשונה מנתקים את החיבור המכני בין הסרבו להוד, ומחברים כשהסרבו כבר במיקום בטוח.
 *
 *   A (איקס)            – הפעלת הסרבו
 *   B (עיגול)           – שחרור הסרבו (עצירה)
 *   חץ ימינה / שמאלה    – צעד גדול (0.01)
 *   חץ למעלה / למטה     – צעד עדין (0.002)
 *   X (ריבוע)           – שמירת המיקום הנוכחי כ-43 מעלות
 *   Y (משולש)           – שמירת המיקום הנוכחי כ-73 מעלות
 *   RB (R1)             – מעבר לאמצע בין השניים. שם מד הזווית צריך להראות 58 מעלות
 */
@TeleOp(name = "Hood Test", group = "Tuning")
public class HoodTest extends LinearOpMode {

    private static final double START_POSITION = 0.5;
    private static final double BIG_STEP = 0.01;
    private static final double SMALL_STEP = 0.002;

    @Override
    public void runOpMode() {
        Hood hood = new Hood(hardwareMap);

        telemetry.addLine("הסרבו לא יזוז עד שלוחצים A (איקס) אחרי ▶");
        telemetry.addLine("בפעם הראשונה: לנתק את החיבור בין הסרבו להוד");
        telemetry.update();
        waitForStart();
        if (isStopRequested()) return;

        boolean running = false;
        double position = START_POSITION;
        double lowPosition = Double.NaN;  // המיקום ב-43 מעלות
        double highPosition = Double.NaN; // המיקום ב-73 מעלות

        while (opModeIsActive()) {
            if (gamepad1.dpadRightWasPressed()) position += BIG_STEP;
            if (gamepad1.dpadLeftWasPressed()) position -= BIG_STEP;
            if (gamepad1.dpadUpWasPressed()) position += SMALL_STEP;
            if (gamepad1.dpadDownWasPressed()) position -= SMALL_STEP;

            // קוראים את כל הכפתורים בכל סיבוב, כדי שלחיצה כשהסרבו כבוי לא תישמר לאחר כך
            boolean saveLow = gamepad1.xWasPressed();
            boolean saveHigh = gamepad1.yWasPressed();
            boolean goToMiddle = gamepad1.rightBumperWasPressed();
            boolean bothSaved = !Double.isNaN(lowPosition) && !Double.isNaN(highPosition);
            if (running && goToMiddle && bothSaved) {
                position = (lowPosition + highPosition) / 2;
            }
            position = Range.clip(position, 0, 1);

            if (gamepad1.aWasPressed()) {
                running = true;
            }
            if (gamepad1.bWasPressed()) {
                running = false;
                hood.release();
            }
            if (running) {
                hood.setPosition(position);
                if (saveLow) lowPosition = position;
                if (saveHigh) highPosition = position;
            }

            telemetry.addData("מצב", running ? "הסרבו פועל (B = שחרור)" : "הסרבו כבוי (A = הפעלה, יקפוץ למיקום!)");
            telemetry.addData("מיקום", "%.3f", position);
            telemetry.addData("ב-" + (int) HoodConstants.MIN_DEGREES + " מעלות (X)", format(lowPosition));
            telemetry.addData("ב-" + (int) HoodConstants.MAX_DEGREES + " מעלות (Y)", format(highPosition));
            telemetry.addLine("RB = אמצע. מד הזווית צריך להראות 58");
            telemetry.update();
        }
        hood.release();
    }

    private static String format(double position) {
        return Double.isNaN(position) ? "עוד לא נשמר" : String.format("%.3f", position);
    }
}
