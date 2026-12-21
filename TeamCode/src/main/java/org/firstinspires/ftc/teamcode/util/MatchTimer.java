package org.firstinspires.ftc.teamcode.util;

import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * שעון ל-TeleOp (2 דקות), עם רטט לנהגים ברגעים חשובים:
 *   1:00 נשארה – מותר להכניס NECTAR ל-FLOWER (חוק G410), ניקוד FLOWER נפתח.
 *   0:20 נשארו – זמן לחזור ל-LOADING ZONE ל-PARK.
 */
public class MatchTimer {

    public static final double TELEOP_SECONDS = 120;
    public static final double FLOWER_UNLOCK_SECONDS_LEFT = 60;
    public static final double PARK_WARNING_SECONDS_LEFT = 20;

    private final ElapsedTime timer = new ElapsedTime();
    private boolean flowerRumbleDone = false;
    private boolean parkRumbleDone = false;

    /** לקרוא פעם אחת, כשה-TeleOp מתחיל (אחרי waitForStart). */
    public void start() {
        timer.reset();
        flowerRumbleDone = false;
        parkRumbleDone = false;
    }

    /** כמה שניות נשארו ב-TeleOp. */
    public double secondsLeft() {
        return Math.max(0, TELEOP_SECONDS - timer.seconds());
    }

    /** true בדקה האחרונה – אז מותר NECTAR ל-FLOWER. */
    public boolean isFlowerUnlocked() {
        return secondsLeft() <= FLOWER_UNLOCK_SECONDS_LEFT;
    }

    /** לקרוא בכל סיבוב של הלולאה. מרטיט את הגיימפדים פעם אחת בכל רגע חשוב. */
    public void update(Gamepad gamepad1, Gamepad gamepad2) {
        if (!flowerRumbleDone && isFlowerUnlocked()) {
            gamepad1.rumbleBlips(2);
            gamepad2.rumbleBlips(2);
            flowerRumbleDone = true;
        }
        if (!parkRumbleDone && secondsLeft() <= PARK_WARNING_SECONDS_LEFT) {
            gamepad1.rumbleBlips(3);
            gamepad2.rumbleBlips(3);
            parkRumbleDone = true;
        }
    }
}
