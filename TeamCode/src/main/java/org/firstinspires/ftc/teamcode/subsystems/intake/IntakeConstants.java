package org.firstinspires.ftc.teamcode.subsystems.intake;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * הכיול והקבועים של האיסוף. הלוגיקה נמצאת ב-Intake.java.
 *
 * ערכים בלי final אפשר לשנות ב-FTC Dashboard תחת IntakeConstants. השינוי זמני – ערך טוב מעתיקים לכאן.
 */
@Config
public class IntakeConstants {

    // ---------- חומרה ----------
    public static final String INTAKE_MOTOR = "intake";
    /** אם הכדורים יוצאים במקום להיכנס – להחליף ל-FORWARD. */
    public static final DcMotorSimple.Direction INTAKE_DIRECTION = DcMotorSimple.Direction.REVERSE;

    // ---------- עוצמה, בין -1.0 ל-1.0 ----------
    public static double INTAKE_POWER = 1.0;          // מהקוד של הקבוצה
    public static double INTAKE_REVERSE_POWER = -0.6; // מהקוד של הקבוצה – להוצאת כדור תקוע
    public static double INTAKE_AUTO_POWER = 0.6;     // מהקוד של הקבוצה – עוצמת איסוף באוטונומי
}
