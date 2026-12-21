package org.firstinspires.ftc.teamcode.util;

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.qualcomm.robotcore.util.ElapsedTime;

import java.util.function.BooleanSupplier;

/**
 * Action שמחכה עד שתנאי מתקיים – או עד שעובר זמן מקסימלי (timeout), מה שקורה קודם.
 *
 * BooleanSupplier = "פונקציה שמחזירה true/false". כותבים אותה כך:
 *     new WaitUntilAction(() -> robot.vision.sees(cell), 20.0)
 * הפונקציה נבדקת שוב ושוב, בכל צעד של ה-Action.
 */
public class WaitUntilAction implements Action {

    private final BooleanSupplier condition;
    private final double timeoutSec;
    private ElapsedTime timer = null;

    public WaitUntilAction(BooleanSupplier condition, double timeoutSec) {
        this.condition = condition;
        this.timeoutSec = timeoutSec;
    }

    @Override
    public boolean run(@NonNull TelemetryPacket packet) {
        if (timer == null) {
            timer = new ElapsedTime(); // מתחילים לספור בפעם הראשונה
        }
        boolean done = condition.getAsBoolean() || timer.seconds() > timeoutSec;
        return !done; // true = עוד מחכים
    }
}
