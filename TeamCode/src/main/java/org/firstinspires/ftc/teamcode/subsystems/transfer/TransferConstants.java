package org.firstinspires.ftc.teamcode.subsystems.transfer;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * הכיול והקבועים של ההובלה. הלוגיקה נמצאת ב-Transfer.java.
 *
 * ערכים בלי final אפשר לשנות ב-FTC Dashboard תחת TransferConstants. השינוי זמני – ערך טוב מעתיקים לכאן.
 */
@Config
public class TransferConstants {

    // ---------- חומרה ----------
    public static final String TRANSFER_MOTOR = "transfer";
    /** אם ההובלה מוציאה כדורים במקום להעביר לשוטר – להחליף ל-FORWARD. */
    public static final DcMotorSimple.Direction TRANSFER_DIRECTION = DcMotorSimple.Direction.REVERSE;

    // ---------- עוצמה, בין -1.0 ל-1.0 ----------
    public static double TRANSFER_FEED_POWER = 1.0;     // מהקוד של הקבוצה – מעביר כדורים לירי
    public static double TRANSFER_REVERSE_POWER = -1.0; // מהקוד של הקבוצה
}
