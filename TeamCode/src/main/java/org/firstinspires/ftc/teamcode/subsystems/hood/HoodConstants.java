package org.firstinspires.ftc.teamcode.subsystems.hood;

import com.acmerobotics.dashboard.config.Config;

/**
 * הכיול והקבועים של ההוד (זווית הירי). הלוגיקה נמצאת ב-Hood.java.
 *
 * TODO: אחרי המדידה עם "Hood Test" יתווספו כאן מיקומי הסרבו ב-43 וב-73 מעלות.
 */
@Config
public class HoodConstants {

    public static final String HOOD_SERVO = "Hood";

    /** הזווית הנמוכה והגבוהה של ההוד, במעלות (מהאפיון של הצוות). */
    public static final double MIN_DEGREES = 43;
    public static final double MAX_DEGREES = 73;
}
