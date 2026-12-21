package org.firstinspires.ftc.teamcode.util;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;

import java.util.ArrayList;
import java.util.List;

/**
 * מריץ Actions של Road Runner בתוך TeleOp – בלי לעצור את הנהיגה.
 *
 * באוטונומי משתמשים ב-Actions.runBlocking(...) שמחכה עד שהפעולה נגמרת.
 * ב-TeleOp אסור לחכות (הנהג חייב לשלוט ברובוט כל הזמן), אז:
 *   - כשלוחצים כפתור – מוסיפים Action לרשימה (add).
 *   - בכל סיבוב של הלולאה – מריצים צעד אחד מכל Action ברשימה (update).
 *   - Action שסיים – יוצא מהרשימה.
 *
 * כך אותו רצף ירי (Robot.shootAction) עובד גם באוטונומי וגם ב-TeleOp.
 */
public class ActionRunner {

    private final FtcDashboard dashboard = FtcDashboard.getInstance();
    private List<Action> running = new ArrayList<>();

    /** מוסיף Action להרצה. */
    public void add(Action action) {
        running.add(action);
    }

    /** true אם יש Action שעדיין רץ. */
    public boolean isBusy() {
        return !running.isEmpty();
    }

    /** מבטל את כל ה-Actions שרצים. */
    public void clear() {
        running.clear();
    }

    /** לקרוא בכל סיבוב של הלולאה. */
    public void update() {
        TelemetryPacket packet = new TelemetryPacket();
        List<Action> stillRunning = new ArrayList<>();
        for (Action action : running) {
            // run() מחזיר true אם ה-Action עוד לא סיים
            if (action.run(packet)) {
                stillRunning.add(action);
            }
        }
        running = stillRunning;
        dashboard.sendTelemetryPacket(packet);
    }
}
