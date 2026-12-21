package org.firstinspires.ftc.teamcode.util;

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;

import java.util.function.BooleanSupplier;

/**
 * Action של "אם... אז... אחרת..." – בוחר בין שני רצפים בזמן הריצה.
 *
 * התנאי נבדק פעם אחת בלבד, ברגע שה-Action מתחיל (לא כשבונים אותו).
 * לכן אפשר להחליט לפי מה שהמצלמה רואה באמצע האוטונומי:
 *     new IfAction(() -> robot.vision.sees(cell), pathA, pathB)
 */
public class IfAction implements Action {

    private final BooleanSupplier condition;
    private final Action ifTrue;
    private final Action ifFalse;
    private Action chosen = null;

    public IfAction(BooleanSupplier condition, Action ifTrue, Action ifFalse) {
        this.condition = condition;
        this.ifTrue = ifTrue;
        this.ifFalse = ifFalse;
    }

    @Override
    public boolean run(@NonNull TelemetryPacket packet) {
        if (chosen == null) {
            chosen = condition.getAsBoolean() ? ifTrue : ifFalse;
        }
        return chosen.run(packet);
    }
}
