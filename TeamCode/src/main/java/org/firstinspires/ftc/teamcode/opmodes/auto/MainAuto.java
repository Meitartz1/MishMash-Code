package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.acmerobotics.roadrunner.AccelConstraint;
import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.InstantAction;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.ProfileAccelConstraint;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.SleepAction;
import com.acmerobotics.roadrunner.TranslationalVelConstraint;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.VelConstraint;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.subsystems.intake.IntakeConstants;
import org.firstinspires.ftc.teamcode.subsystems.vision.Vision;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.HiveLock;
import org.firstinspires.ftc.teamcode.util.IfAction;
import org.firstinspires.ftc.teamcode.util.PoseStorage;
import org.firstinspires.ftc.teamcode.util.WaitUntilAction;

/**
 * הבסיס של כל האוטונומיים: כל המסלולים וכל הלוגיקה נמצאים כאן, פעם אחת.
 *
 * המחלקה הזו לא מופיעה ב-Driver Station. מה שמופיע שם הן התוכניות שב-RedAutos.java
 * וב-BlueAutos.java. כל תוכנית רק אומרת איזו ברית ואיזה מסלול.
 * הבחירה נעשית ברשימה ב-Driver Station, ואסור לגעת בשלט אחרי INIT –
 * לכן אין כאן אף קריאה ל-gamepad.
 *
 * abstract = מחלקה שאי אפשר להריץ לבד, רק לבנות עליה מחלקות אחרות (extends).
 *
 * המסלולים הועברו מהקוד הקודם של הקבוצה (רק הנקודות, הזמנים והסדר – הלוגיקה כתובה מחדש):
 *   TWO_TIP_AND_PARK  ← RedTwoTipAndPark / BlueTwoTipAndPark
 *   ONE_TIP_AND_PARK  ← RedOneTipAndPark
 *   WAIT_FOR_PARTNER  ← teambetterthanus / teambetterthanusblue
 *   FORWARD           ← forward
 *
 * ===================== למה אותן נקודות לשתי הבריתות? =====================
 * המגרש סימטרי בסיבוב של 180° (ה-GARDENS בפינות מנוגדות).
 * הרובוט יודע רק איך הוא זז ביחס לנקודת ההתחלה שאמרנו לו. לכן אם הרובוט הכחול עומד
 * במקום "המסובב" של הרובוט האדום, ואומרים לו את אותה נקודת התחלה – הוא יעשה בדיוק
 * את המסלול המסובב, הנכון לצד הכחול. כך עבד גם הקוד הקודם (אותן נקודות לאדום ולכחול).
 * מה שכן משתנה לפי ברית: איזה CELL המצלמה מחפשת (ראו forAlliance).
 * גם ה-TeleOp משתמש באותה מערכת צירים לשתי הבריתות.
 * ======================================================================
 *
 * כל הנקודות באינצ'ים, זוויות במעלות (Math.toRadians ממיר לרדיאנים).
 */
public abstract class MainAuto extends LinearOpMode {

    /** המסלולים האפשריים. */
    public enum Routine {
        TWO_TIP_AND_PARK,
        ONE_TIP_AND_PARK,
        WAIT_FOR_PARTNER,
        FORWARD
    }

    // ===================== נקודות התחלה =====================
    /** התחלה ליד ה-GARDEN – למסלולי TWO_TIP / ONE_TIP. */
    private static final Pose2d START_GARDEN_SIDE = new Pose2d(62, -13, Math.toRadians(0));
    /** התחלה בצד השני – למסלולי WAIT_FOR_PARTNER / FORWARD. */
    private static final Pose2d START_FAR_SIDE = new Pose2d(-68, -16, Math.toRadians(180));

    // ===================== נסיעה איטית =====================
    // מהירות מקסימלית 30 אינץ'/שנייה, תאוצה 15 – לקטעים שצריך בהם דיוק (GARDEN, FLOWER, חנייה)
    private static final VelConstraint SLOW_VEL = new TranslationalVelConstraint(30.0);
    private static final AccelConstraint SLOW_ACCEL = new ProfileAccelConstraint(-15.0, 15.0);

    // ===================== זמנים (בשניות) – מהקוד של הקבוצה =====================
    private static final double FIRST_SHOT_FEED_TIME = 3.0;
    private static final double SHOT_FEED_TIME = 1.0;
    private static final double LAST_SHOT_FEED_TIME = 1.5;
    private static final double HIVE_CHECK_WAIT = 2.0;      // זמן למצלמה לראות את ה-HIVE
    private static final double PARTNER_TIMEOUT = 20.0;     // WAIT_FOR_PARTNER: עד מתי מחכים לשותף
    private static final double HIVE_SETTLE_TIME = 3.0;     // WAIT_FOR_PARTNER: זמן ל-HIVE להתייצב
    private static final double FORWARD_TARGET_X = 6.7;     // FORWARD: לאן נוסעים

    // ===================== נקבע לפי התוכנית שנבחרה ב-Driver Station =====================
    private final Alliance alliance;
    private final Routine routine;

    private Robot robot;
    /** שעון מתחילת האוטונומי (מהרגע שלחצו ▶). */
    private final ElapsedTime autoTimer = new ElapsedTime();

    /** נקרא מהתוכניות שב-RedAutos וב-BlueAutos. */
    protected MainAuto(Alliance alliance, Routine routine) {
        this.alliance = alliance;
        this.routine = routine;
    }

    @Override
    public void runOpMode() {
        // ================= INIT =================
        // רק בניית המסלול וקריאה מהמצלמה – שום דבר לא זז (חוקים G401, G403)
        robot = new Robot(hardwareMap, START_GARDEN_SIDE);

        // בונים את המסלול כבר ב-INIT: חישוב המסלולים לוקח זמן, ולא רוצים לבזבז אותו אחרי ▶.
        Action plannedRoutine = buildRoutine(routine);

        // opModeInInit() = true כל עוד לא לחצו ▶
        while (opModeInInit()) {
            telemetry.addData("ברית", alliance);
            telemetry.addData("מסלול", routine);
            telemetry.addData("CELLS שהמצלמה רואה", robot.vision.getVisibleCells());
            telemetry.update();
        }

        if (isStopRequested()) return;

        // ================= START =================
        autoTimer.reset();
        // שומרים את הברית ל-TeleOp כבר עכשיו – כך היא עוברת גם אם האוטונומי נעצר באמצע
        PoseStorage.alliance = alliance;
        PoseStorage.poseKnown = false; // יהיה true רק כשנשמור מיקום בסוף
        robot.drive.setPose(startPoseFor(routine));
        robot.start();
        robot.intake.setCollectPower(IntakeConstants.INTAKE_AUTO_POWER);

        // withUpdates – בקר השוטר מתעדכן לאורך כל האוטונומי
        Actions.runBlocking(robot.withUpdates(plannedRoutine));

        // ================= END =================
        robot.stopAll();
        // שומרים את המיקום בשביל ה-TeleOp
        PoseStorage.currentPose = robot.drive.getPose();
        PoseStorage.poseKnown = true;
    }

    private Pose2d startPoseFor(Routine r) {
        if (r == Routine.WAIT_FOR_PARTNER || r == Routine.FORWARD) {
            return START_FAR_SIDE;
        }
        return START_GARDEN_SIDE;
    }

    private Action buildRoutine(Routine r) {
        switch (r) {
            case ONE_TIP_AND_PARK:
                return oneTipAndPark();
            case WAIT_FOR_PARTNER:
                return waitForPartner();
            case FORWARD:
                return forward();
            case TWO_TIP_AND_PARK:
            default:
                return twoTipAndPark();
        }
    }

    // =====================================================================
    // TWO_TIP_AND_PARK
    // ירי של 4 הכדורים הטעונים → איסוף מה-GARDEN → בדיקת HIVE → אחד משני מסלולים → חנייה
    // =====================================================================
    private Action twoTipAndPark() {
        Pose2d shootPose = new Pose2d(59, -13, Math.toRadians(0));
        Pose2d gardenPose = new Pose2d(59, -62, Math.toRadians(0));
        Pose2d gardenExitPose = new Pose2d(55, -59, Math.toRadians(0));
        Pose2d hiveCheckPose = new Pose2d(55, -13, Math.toRadians(0));

        Action toShoot = robot.drive.actionBuilder(START_GARDEN_SIDE)
                .setTangent(Math.toRadians(180))
                .splineToLinearHeading(shootPose, Math.toRadians(180))
                .build();
        Action toGarden = robot.drive.actionBuilder(shootPose)
                .setTangent(Math.toRadians(250))
                .splineToLinearHeading(gardenPose, Math.toRadians(0))
                .build();
        Action gardenExit = robot.drive.actionBuilder(gardenPose)
                .setTangent(Math.toRadians(180))
                .splineToLinearHeading(gardenExitPose, Math.toRadians(180))
                .build();
        Action gardenAgain = robot.drive.actionBuilder(gardenExitPose)
                .setTangent(Math.toRadians(0))
                .splineToLinearHeading(gardenPose, Math.toRadians(180), SLOW_VEL, SLOW_ACCEL)
                .build();
        Action toHiveCheck = robot.drive.actionBuilder(gardenPose)
                .setTangent(Math.toRadians(180))
                .splineToLinearHeading(hiveCheckPose, Math.toRadians(0))
                .build();

        // ---------- מסלול A: המצלמה רואה את ה-CELL → יורים מכאן, ואז FLOWER קרוב ----------
        Pose2d closeFlowerPose = new Pose2d(17, -60, Math.toRadians(270));
        Pose2d closeFlowerExitPose = new Pose2d(17, -50, Math.toRadians(270));
        Pose2d closeFlowerEnterPose = new Pose2d(17, -57, Math.toRadians(270));
        Pose2d secondShootPoseA = new Pose2d(-52, -13, Math.toRadians(180));

        Action toCloseFlower = robot.drive.actionBuilder(hiveCheckPose)
                .setTangent(Math.toRadians(200))
                .splineToLinearHeading(closeFlowerPose, Math.toRadians(250), SLOW_VEL, SLOW_ACCEL)
                .build();
        Action closeFlowerExit = robot.drive.actionBuilder(closeFlowerPose)
                .setTangent(Math.toRadians(90))
                .splineToLinearHeading(closeFlowerExitPose, Math.toRadians(90))
                .build();
        Action closeFlowerEnter = robot.drive.actionBuilder(closeFlowerExitPose)
                .setTangent(Math.toRadians(270))
                .splineToLinearHeading(closeFlowerEnterPose, Math.toRadians(90))
                .build();
        Action closeFlowerToShoot = robot.drive.actionBuilder(closeFlowerEnterPose)
                .setTangent(Math.toRadians(150))
                .splineToSplineHeading(new Pose2d(-30, -34, Math.toRadians(180)), Math.toRadians(150))
                .splineToSplineHeading(secondShootPoseA, Math.toRadians(105))
                .build();

        Action pathA = new SequentialAction(
                shoot(SHOT_FEED_TIME),
                robot.collectAction(),          // ממשיכים לאסוף – גם מה-FLOWER
                robot.flower.downAction(),
                prepareShot(secondShootPoseA),
                toCloseFlower,
                closeFlowerExit,
                closeFlowerEnter,
                closeFlowerToShoot,
                robot.flower.upAction(),
                shoot(SHOT_FEED_TIME),
                parkFrom(secondShootPoseA)
        );

        // ---------- מסלול B: לא רואים → נוסעים לצד השני, יורים, FLOWER רחוק ----------
        Pose2d turnShootPose = new Pose2d(-47, -10, Math.toRadians(180));
        Pose2d farFlowerPose = new Pose2d(-58, -20, Math.toRadians(180));
        Pose2d secondShootPoseB = new Pose2d(-50, -13, Math.toRadians(180));

        Action toFarSide = robot.drive.actionBuilder(hiveCheckPose)
                .setTangent(Math.toRadians(180))
                .splineToSplineHeading(new Pose2d(23, -41, Math.toRadians(180)), Math.toRadians(180))
                .splineToSplineHeading(new Pose2d(-24, -42, Math.toRadians(180)), Math.toRadians(180))
                .splineToLinearHeading(turnShootPose, Math.toRadians(115))
                .build();
        Action toFarFlower = robot.drive.actionBuilder(turnShootPose)
                .strafeToLinearHeading(new Vector2d(-47, -20), Math.toRadians(180), SLOW_VEL, SLOW_ACCEL)
                .strafeToLinearHeading(farFlowerPose.position, Math.toRadians(180), SLOW_VEL, SLOW_ACCEL)
                .build();
        Action farFlowerToShoot = robot.drive.actionBuilder(farFlowerPose)
                .setTangent(Math.toRadians(0))
                .splineToLinearHeading(secondShootPoseB, Math.toRadians(0))
                .build();

        Action pathB = new SequentialAction(
                prepareShot(turnShootPose),
                toFarSide,
                robot.flower.downAction(),
                shoot(SHOT_FEED_TIME),
                robot.collectAction(),
                prepareShot(secondShootPoseB),
                toFarFlower,
                farFlowerToShoot,
                robot.flower.upAction(),
                shoot(LAST_SHOT_FEED_TIME),
                parkFrom(secondShootPoseB)
        );

        return new SequentialAction(
                prepareShot(shootPose),
                toShoot,
                shoot(FIRST_SHOT_FEED_TIME),
                prepareShot(hiveCheckPose),     // המהירות לירי הבא, אם נבחר מסלול A
                robot.collectAction(),          // אוספים בדרך ל-GARDEN
                toGarden,
                gardenExit,
                gardenAgain,
                toHiveCheck,
                new SleepAction(HIVE_CHECK_WAIT),
                new IfAction(() -> robot.vision.sees(forAlliance(Vision.Cell.RED_AUDIENCE)), pathA, pathB)
        );
    }

    // =====================================================================
    // ONE_TIP_AND_PARK
    // כמו TWO_TIP, עם נקודות GARDEN אחרות. במסלול A אין ירי שני.
    // =====================================================================
    private Action oneTipAndPark() {
        Pose2d shootPose = new Pose2d(59, -13, Math.toRadians(0));
        Pose2d gardenPose = new Pose2d(68, -59, Math.toRadians(0));
        Pose2d gardenExitPose = new Pose2d(55, -59, Math.toRadians(0));
        Pose2d hiveCheckPose = new Pose2d(55, -13, Math.toRadians(0));

        Action toShoot = robot.drive.actionBuilder(START_GARDEN_SIDE)
                .setTangent(Math.toRadians(180))
                .splineToLinearHeading(shootPose, Math.toRadians(180))
                .build();
        Action toGarden = robot.drive.actionBuilder(shootPose)
                .setTangent(Math.toRadians(250))
                .splineToLinearHeading(gardenPose, Math.toRadians(0), SLOW_VEL, SLOW_ACCEL)
                .build();
        Action gardenExit = robot.drive.actionBuilder(gardenPose)
                .setTangent(Math.toRadians(180))
                .splineToLinearHeading(gardenExitPose, Math.toRadians(180))
                .build();
        Action gardenAgain = robot.drive.actionBuilder(gardenExitPose)
                .setTangent(Math.toRadians(0))
                .splineToLinearHeading(gardenPose, Math.toRadians(180))
                .build();
        Action toHiveCheck = robot.drive.actionBuilder(gardenPose)
                .setTangent(Math.toRadians(180))
                .splineToLinearHeading(hiveCheckPose, Math.toRadians(0))
                .build();

        // ---------- מסלול A ----------
        Pose2d closeFlowerPose = new Pose2d(17, -62, Math.toRadians(270));
        Pose2d endPoseA = new Pose2d(-47, -13, Math.toRadians(180));

        Action toCloseFlower = robot.drive.actionBuilder(hiveCheckPose)
                .setTangent(Math.toRadians(200))
                .splineToLinearHeading(closeFlowerPose, Math.toRadians(250), SLOW_VEL, SLOW_ACCEL)
                .build();
        Action closeFlowerToFarSide = robot.drive.actionBuilder(closeFlowerPose)
                .setTangent(Math.toRadians(150))
                .splineToSplineHeading(new Pose2d(-30, -34, Math.toRadians(180)), Math.toRadians(150))
                .splineToSplineHeading(endPoseA, Math.toRadians(105))
                .build();

        Action pathA = new SequentialAction(
                shoot(SHOT_FEED_TIME),
                robot.collectAction(),          // ממשיכים לאסוף – גם מה-FLOWER
                robot.flower.downAction(),
                toCloseFlower,
                closeFlowerToFarSide,
                parkFrom(endPoseA)
        );

        // ---------- מסלול B ----------
        Pose2d turnShootPose = new Pose2d(-47, -10, Math.toRadians(180));
        Pose2d farFlowerPose = new Pose2d(-59, -19, Math.toRadians(180));
        Pose2d secondShootPoseB = new Pose2d(-47, -13, Math.toRadians(180));

        Action toFarSide = robot.drive.actionBuilder(hiveCheckPose)
                .setTangent(Math.toRadians(180))
                .splineToSplineHeading(new Pose2d(23, -41, Math.toRadians(180)), Math.toRadians(180))
                .splineToSplineHeading(new Pose2d(-24, -42, Math.toRadians(180)), Math.toRadians(180))
                .splineToLinearHeading(turnShootPose, Math.toRadians(115))
                .build();
        Action toFarFlower = robot.drive.actionBuilder(turnShootPose)
                .strafeToLinearHeading(new Vector2d(-47, -19), Math.toRadians(180), SLOW_VEL, SLOW_ACCEL)
                .strafeToLinearHeading(farFlowerPose.position, Math.toRadians(180), SLOW_VEL, SLOW_ACCEL)
                .build();
        Action farFlowerToShoot = robot.drive.actionBuilder(farFlowerPose)
                .setTangent(Math.toRadians(0))
                .splineToLinearHeading(secondShootPoseB, Math.toRadians(0))
                .build();

        Action pathB = new SequentialAction(
                prepareShot(turnShootPose),
                toFarSide,
                robot.flower.downAction(),
                shoot(SHOT_FEED_TIME),
                robot.collectAction(),
                prepareShot(secondShootPoseB),
                toFarFlower,
                farFlowerToShoot,
                robot.flower.upAction(),
                shoot(SHOT_FEED_TIME),
                parkFrom(secondShootPoseB)
        );

        return new SequentialAction(
                prepareShot(shootPose),
                toShoot,
                shoot(FIRST_SHOT_FEED_TIME),
                prepareShot(hiveCheckPose),     // המהירות לירי הבא, אם נבחר מסלול A
                robot.collectAction(),
                toGarden,
                gardenExit,
                gardenAgain,
                toHiveCheck,
                new SleepAction(HIVE_CHECK_WAIT),
                new IfAction(() -> robot.vision.sees(forAlliance(Vision.Cell.RED_AUDIENCE)), pathA, pathB)
        );
    }

    // =====================================================================
    // WAIT_FOR_PARTNER
    // נוסעים לנקודת ירי, מחכים שהשותף יטה את ה-HIVE (או עד 20 שניות), יורים וחונים.
    // =====================================================================
    private Action waitForPartner() {
        Pose2d shootPose = new Pose2d(-59, -16, Math.toRadians(180));
        Pose2d parkPose = new Pose2d(-44, -62, Math.toRadians(0));

        Action toShoot = robot.drive.actionBuilder(START_FAR_SIDE)
                .setTangent(Math.toRadians(0))
                .splineToLinearHeading(shootPose, Math.toRadians(0))
                .build();
        Action toPark = robot.drive.actionBuilder(shootPose)
                .setTangent(Math.toRadians(90))
                .splineToLinearHeading(parkPose, Math.toRadians(90), SLOW_VEL, SLOW_ACCEL)
                .build();

        return new SequentialAction(
                toShoot,
                // מחכים עד שהמצלמה רואה את ה-CELL, או עד ש-20 שניות עברו מתחילת האוטונומי
                new WaitUntilAction(
                        () -> robot.vision.sees(forAlliance(Vision.Cell.RED_FAR))
                                || autoTimer.seconds() > PARTNER_TIMEOUT,
                        30.0),
                // השוטר מתחיל להסתובב בזמן שה-HIVE מתייצב – כך הוא מוכן כשמגיע זמן הירי
                prepareShot(shootPose),
                new SleepAction(HIVE_SETTLE_TIME),
                shoot(LAST_SHOT_FEED_TIME),
                toPark
        );
    }

    // =====================================================================
    // FORWARD – נסיעה ישרה בלבד (LEAVE)
    // =====================================================================
    private Action forward() {
        return robot.drive.actionBuilder(START_FAR_SIDE)
                .lineToX(FORWARD_TARGET_X)
                .build();
    }

    // =====================================================================
    // עזרים
    // =====================================================================

    /**
     * מכין את השוטר לירי הבא: מסובב אותו כבר עכשיו למהירות שמתאימה לנקודה שממנה נירה.
     * קוראים לזה לפני הנסיעה לנקודה, כדי שהשוטר יגיע למהירות בדרך ולא נבזבז זמן.
     *
     * @param shotPose הנקודה שממנה נירה (לא המיקום הנוכחי)
     */
    private Action prepareShot(Pose2d shotPose) {
        return new InstantAction(() -> robot.shooter.spinUpForDistance(HiveLock.distanceToNearestCell(shotPose)));
    }

    /**
     * ירי מהמקום שבו הרובוט נמצא:
     *   1. מתאימים את המהירות למרחק האמיתי (הרובוט לא תמיד עוצר בדיוק בנקודה שתכננו).
     *   2. shootAction מחכה שהשוטר יגיע למהירות, ורק אז פותח את המעצור ויורה.
     *      אם הוא לא מגיע תוך SHOOTER_SPINUP_TIMEOUT_SEC שניות – יורים בכל זאת, כדי לא להיתקע.
     */
    private Action shoot(double feedTimeSec) {
        return new SequentialAction(
                new InstantAction(() -> robot.shooter.spinUpForDistance(
                        HiveLock.distanceToNearestCell(robot.drive.getPose()))),
                robot.shootAction(feedTimeSec)
        );
    }

    /** חנייה ב-LOADING ZONE מנקודת הירי השנייה. */
    private Action parkFrom(Pose2d from) {
        return robot.drive.actionBuilder(from)
                .setTangent(Math.toRadians(270))
                .splineToLinearHeading(new Pose2d(-44, -60, Math.toRadians(180)), Math.toRadians(270),
                        SLOW_VEL, SLOW_ACCEL)
                .build();
    }

    /**
     * המסלולים כתובים מנקודת המבט של הברית האדומה.
     * בסיבוב של 180° של המגרש, כל CELL אדום מתחלף ב-CELL הכחול שנמצא במקום שלו:
     *   RED_AUDIENCE ↔ BLUE_FAR,   RED_FAR ↔ BLUE_AUDIENCE
     * (כמו בקוד הקודם: האדום בדק את 34-37, הכחול בדק את 42-45.)
     */
    private Vision.Cell forAlliance(Vision.Cell redCell) {
        if (alliance == Alliance.RED) {
            return redCell;
        }
        switch (redCell) {
            case RED_AUDIENCE:
                return Vision.Cell.BLUE_FAR;
            case RED_FAR:
                return Vision.Cell.BLUE_AUDIENCE;
            default:
                return redCell;
        }
    }
}
