package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.util.Alliance;

/**
 * האוטונומיים של הברית האדומה. כל מחלקה פנימית כאן היא שורה אחת ברשימה ב-Driver Station.
 *
 * אין כאן לוגיקה: כל תוכנית רק בוחרת ברית ומסלול. המסלולים עצמם נמצאים ב-MainAuto.
 *
 * extends MainAuto = "אני MainAuto, עם כל מה שיש בו".
 * super(...)       = מעביר ל-MainAuto את הברית והמסלול.
 */
public class RedAutos {

    @Autonomous(name = "Red - Two Tip", group = "Red", preselectTeleOp = "Main TeleOp")
    public static class TwoTip extends MainAuto {
        public TwoTip() {
            super(Alliance.RED, Routine.TWO_TIP_AND_PARK);
        }
    }

    @Autonomous(name = "Red - One Tip", group = "Red", preselectTeleOp = "Main TeleOp")
    public static class OneTip extends MainAuto {
        public OneTip() {
            super(Alliance.RED, Routine.ONE_TIP_AND_PARK);
        }
    }

    @Autonomous(name = "Red - Wait For Partner", group = "Red", preselectTeleOp = "Main TeleOp")
    public static class WaitForPartner extends MainAuto {
        public WaitForPartner() {
            super(Alliance.RED, Routine.WAIT_FOR_PARTNER);
        }
    }

    @Autonomous(name = "Red - Forward", group = "Red", preselectTeleOp = "Main TeleOp")
    public static class Forward extends MainAuto {
        public Forward() {
            super(Alliance.RED, Routine.FORWARD);
        }
    }
}
