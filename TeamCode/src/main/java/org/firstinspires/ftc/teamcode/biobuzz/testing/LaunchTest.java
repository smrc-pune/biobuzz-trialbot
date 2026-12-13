package org.firstinspires.ftc.teamcode.biobuzz.testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.biobuzz.configurations.LauncherConfig;
import org.firstinspires.ftc.teamcode.biobuzz.Robot;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.DashboardTelemetry;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.GamepadInput;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.MatchInfo;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.MatchLogger;

/**
 * STUDENTS: you will change this file.
 *
 * LaunchTest.java  -  "Test: Launch Sequence": the WHOLE launch, flywheels + lift together.   ROLE: OpMode (test)
 * (Only the flywheels, to tune their speed control: "Test: Flywheel Speed". Only the lift: "Test: Feeder".)
 *
 * It builds the whole Robot (the shooter needs the feeder, the launcher and Drive),
 * but the robot does not drive. Put balls in the hopper and the robot where you want to test.
 * CONTROLS (gamepad 1):   A = launch      B = cancel    Y = spin up early
 *                         X = "HIVE tipped" (switches the upward CELL; launching waits TIP_PAUSE_MS)
 *                         D-pad down = stop all mechanisms
 * WHAT TO WATCH: the Launch line goes SPINNING_UP -> FEEDING, back to SPINNING_UP each time
 * the flywheel slows too much ("flywheel too slow"), then IDLE "hopper empty". The "Fed"
 * line counts up to FEED_TOTAL_MS.
 * THE LIFT NEVER GOES UP? It only goes up once the flywheels' AVERAGE speed is within
 * SPEED_TOLERANCE_RPM of LAUNCH_RPM. The "Lift" lines below say what it is waiting for, and
 * after a launch that never raised the lift, how fast the flywheels got. Then:
 *   One side reads about 0 RPM -> its encoder cable is not plugged in (check with "Test: Parts").
 *   Both sides below the target -> LAUNCH_RPM is too fast for the motors: lower it, or
 *   raise SPEED_F / SPEED_P ("Test: Flywheel Speed"). Also check the battery.
 * TO TUNE FEED_TOTAL_MS: launch a full hopper (4 balls). Balls left over: raise it. The
 * lift stays up long after the last ball: lower it (a little spare time is good).
 * Flywheel slows a lot with each ball: check the PIDF and MIN_FEED_RPM in LauncherConfig.
 * TO TUNE THE LAUNCH SPEED: put the robot on our launch spot (FieldConfig.LAUNCH_SPOT), facing
 * the upward CELL. Launch a full hopper (4 balls). Short: raise LauncherConfig.LAUNCH_RPM in the Dashboard (try 100
 * at a time). Long: lower it. Repeat until all 4 go in, then type the number into LauncherConfig.
 * Change MIN_FEED_RPM with it (about 100 below LAUNCH_RPM).
 */
@TeleOp(name = "TrialBot Test: Launch Sequence", group = "Tests")
public class LaunchTest extends OpMode {

    private Telemetry t;
    private GamepadInput pad;
    private Robot robot;
    // For the "Lift" lines: what happened in the launch that is running (or the last one).
    private boolean wasLaunching = false;
    private boolean liftWentUp = false;
    private double fastestRpm = 0;
    private double fastestRpmLeft = 0;
    private double fastestRpmRight = 0;
    private String lastLaunch = "";

    @Override
    public void init() {
        t = DashboardTelemetry.create(telemetry);
        pad = new GamepadInput(gamepad1);
        robot = new Robot(hardwareMap);
    }

    @Override
    public void start() {
        robot.startMatch("LaunchTest", 0);   // 0 = no match clock; still writes a match log
        robot.drive.setStartingPoseFacingAway();
    }

    @Override
    public void loop() {
        boolean launch = pad.isAPressed();
        boolean cancel = pad.isBPressed();
        boolean spinUp = pad.isYPressed();
        boolean tipped = pad.isXPressed();
        boolean stopAll = pad.isDpadDownPressed();

        if (launch) {
            robot.shooter.launch();
        }
        if (cancel) {
            robot.shooter.cancelLaunch();
        }
        if (spinUp) {
            robot.shooter.spinUp();
        }
        if (tipped) {
            MatchInfo.markHiveTipped();
        }
        if (stopAll) {
            robot.stopMechanisms();
        }
        robot.update();
        watchLaunch();

        t.addLine("A = launch   B = cancel   Y = spin up   X = HIVE tipped   D-pad down = stop all");
        t.addData("isLaunching()", robot.shooter.isLaunching());
        t.addData("LAUNCH_RPM", "%.0f", LauncherConfig.LAUNCH_RPM);
        t.addData("Lift", whyLift());
        t.addData("Flywheels", String.format("%.0f RPM (left %.0f, right %.0f)",
                robot.shooter.getRpm(), robot.shooter.getRpmLeft(), robot.shooter.getRpmRight()));
        if (!lastLaunch.isEmpty()) {
            t.addData("Last launch", lastLaunch);
        }
        robot.addTelemetry(t);
        t.update();
    }

    /** Keep track of the launch, so we can say afterwards why the lift never went up. */
    private void watchLaunch() {
        boolean launching = robot.shooter.isLaunching();
        if (launching && !wasLaunching) {   // a launch just started
            liftWentUp = false;
            fastestRpm = 0;
            fastestRpmLeft = 0;
            fastestRpmRight = 0;
            lastLaunch = "";
        }
        if (launching) {
            if (robot.shooter.isFeeding()) {
                liftWentUp = true;
            }
            fastestRpm = Math.max(fastestRpm, robot.shooter.getRpm());
            fastestRpmLeft = Math.max(fastestRpmLeft, robot.shooter.getRpmLeft());
            fastestRpmRight = Math.max(fastestRpmRight, robot.shooter.getRpmRight());
        }
        if (!launching && wasLaunching) {   // a launch just ended
            if (liftWentUp) {
                lastLaunch = "the lift went up";
            } else {
                lastLaunch = String.format("the lift NEVER went up: fastest %.0f of %.0f RPM (left %.0f, right %.0f)",
                        fastestRpm, LauncherConfig.LAUNCH_RPM, fastestRpmLeft, fastestRpmRight);
                MatchLogger.event("LAUNCH_TEST", lastLaunch);
            }
        }
        wasLaunching = launching;
    }

    /** What the lift is doing, and if it is down during a launch, what it is waiting for. */
    private String whyLift() {
        if (robot.shooter.isFeeding()) {
            return "UP: feeding";
        }
        if (!robot.shooter.isLaunching()) {
            return "down: not launching (A = launch)";
        }
        if (!robot.shooter.isUpToSpeed()) {
            return String.format("down: waiting for the flywheels to reach %.0f +/- %.0f RPM",
                    robot.shooter.getTargetRpm(), LauncherConfig.SPEED_TOLERANCE_RPM);
        }
        return "down: waiting (HIVE tip pause)";
    }

    @Override
    public void stop() {
        robot.endMatch();
    }
}
