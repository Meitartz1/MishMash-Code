package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.util.Alliance;

/**
 * האוטונומיים של הברית הכחולה. כל מחלקה פנימית כאן היא שורה אחת ברשימה ב-Driver Station.
 *
 * אין כאן לוגיקה: כל תוכנית רק בוחרת ברית ומסלול. המסלולים עצמם נמצאים ב-MainAuto.
 *
 * extends MainAuto = "אני MainAuto, עם כל מה שיש בו".
 * super(...)       = מעביר ל-MainAuto את הברית והמסלול.
 */
public class BlueAutos {

    @Autonomous(name = "Blue - Two Tip", group = "Blue", preselectTeleOp = "Main TeleOp")
    public static class TwoTip extends MainAuto {
        public TwoTip() {
            super(Alliance.BLUE, Routine.TWO_TIP_AND_PARK);
        }
    }

    @Autonomous(name = "Blue - One Tip", group = "Blue", preselectTeleOp = "Main TeleOp")
    public static class OneTip extends MainAuto {
        public OneTip() {
            super(Alliance.BLUE, Routine.ONE_TIP_AND_PARK);
        }
    }

    @Autonomous(name = "Blue - Wait For Partner", group = "Blue", preselectTeleOp = "Main TeleOp")
    public static class WaitForPartner extends MainAuto {
        public WaitForPartner() {
            super(Alliance.BLUE, Routine.WAIT_FOR_PARTNER);
        }
    }

    @Autonomous(name = "Blue - Forward", group = "Blue", preselectTeleOp = "Main TeleOp")
    public static class Forward extends MainAuto {
        public Forward() {
            super(Alliance.BLUE, Routine.FORWARD);
        }
    }
}
