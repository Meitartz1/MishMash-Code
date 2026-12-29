package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.turret.Turret;
import org.firstinspires.ftc.teamcode.subsystems.turret.TurretConstants;

/**
 * תוכנית בדיקה לצריח בלבד (לא למשחק). לא משתמשת ב-Robot, ולכן צריך רק את מנוע הצריח ב-config.
 *
 * שלב א – מדידה ביד (המנוע משוחרר):
 *   1. מציבים את הצריח בדיוק אחורה, הפוך מהאיסוף, ולוחצים INIT ואז ▶. הכיוון הזה הוא 0.
 *   2. מסובבים ביד נגד כיוון השעון (במבט מלמעלה). הזווית חייבת לגדול. אם היא קטנה – לשנות את TURRET_DIRECTION.
 *   3. מסובבים ביד רבע סיבוב. הזווית צריכה להיות בערך 90. אחרת יחס התמסורת שגוי.
 *   4. מסובבים ביד לכל צד עד 180. אם יש מעצור או כבל נמתח לפני כן – לעצור, ולהקטין את הגבול ב-TurretConstants.
 *
 * שלב ב – תנועה (רק אחרי ששלב א הצליח):
 *   A (איקס)        – הפעלת הבקר. הצריח הולך ל-0
 *   B (עיגול)       – שחרור המנוע. גם מנקה תקלה
 *   חץ שמאלה/ימינה  – היעד זז 15 מעלות
 *   חץ למעלה        – חזרה ל-0
 *
 * בהפעלה הראשונה: ידיים וכבלים רחוק מהצריח, ומישהו מוכן ללחוץ Stop.
 */
@TeleOp(name = "Turret Test", group = "Tuning")
public class TurretTest extends LinearOpMode {

    private static final double STEP_DEGREES = 15;

    @Override
    public void runOpMode() {
        Turret turret = new Turret(hardwareMap);
        turret.release();

        telemetry.addLine("להציב את הצריח בדיוק אחורה (הפוך מהאיסוף), ואז ▶");
        telemetry.update();
        waitForStart();
        if (isStopRequested()) return;

        turret.zeroHere();
        turret.release();

        boolean running = false;
        double request = 0;
        double mostRight = 0;
        double mostLeft = 0;

        while (opModeIsActive()) {
            if (gamepad1.aWasPressed()) {
                running = true;
                request = 0;
            }
            if (gamepad1.bWasPressed()) {
                running = false;
                turret.release();
            }
            if (gamepad1.dpadLeftWasPressed()) request += STEP_DEGREES;
            if (gamepad1.dpadRightWasPressed()) request -= STEP_DEGREES;
            if (gamepad1.dpadUpWasPressed()) request = 0;

            if (running) {
                turret.setTargetDegrees(request);
            }
            turret.update();

            double angle = turret.getDegrees();
            mostRight = Math.min(mostRight, angle);
            mostLeft = Math.max(mostLeft, angle);

            telemetry.addData("מצב", turret.hasFault() ? "תקלה! תקוע, זז הפוך, או אנקודר מנותק. B לניקוי"
                    : running ? "הבקר פועל (B = שחרור)" : "משוחרר, אפשר לסובב ביד (A = הפעלה)");
            telemetry.addData("זווית (נגד השעון = חיובי)", "%.1f", angle);
            telemetry.addData("הכי נמוך / הכי גבוה", "%.1f / %.1f", mostRight, mostLeft);
            telemetry.addData("גבולות בקוד", "%.0f / %.0f",
                    TurretConstants.MIN_DEGREES, TurretConstants.MAX_DEGREES);
            telemetry.addData("ביקשנו / יעד בפועל", "%.0f / %.0f", request, turret.getTargetDegrees());
            telemetry.addData("בתוך הגבולות", turret.isReachable());
            telemetry.addData("מהירות (מעלות לשנייה)", "%.0f", turret.getVelocity());
            telemetry.addData("מכוון", turret.isOnTarget());
            telemetry.update();
        }
        turret.stop();
    }
}
