package org.firstinspires.ftc.teamcode.util;

import com.acmerobotics.roadrunner.Pose2d;

/**
 * "זיכרון" שעובר מהאוטונומי ל-TeleOp.
 *
 * משתנה static נשאר בזיכרון גם אחרי שה-OpMode נגמר (כל עוד האפליקציה לא נסגרה).
 * כך ה-TeleOp יודע איפה הרובוט עמד בסוף האוטונומי, ובאיזו ברית אנחנו.
 */
public class PoseStorage {

    /** המיקום האחרון של הרובוט. האוטונומי שומר כאן בסוף הריצה. */
    public static Pose2d currentPose = new Pose2d(0, 0, 0);

    /** האם currentPose אמין, כלומר האוטונומי הגיע לסופו ושמר אותו. ה-TeleOp מאפס את זה אחרי שהשתמש בו. */
    public static boolean poseKnown = false;

    /** הברית שנבחרה באוטונומי. */
    public static Alliance alliance = Alliance.BLUE;
}
