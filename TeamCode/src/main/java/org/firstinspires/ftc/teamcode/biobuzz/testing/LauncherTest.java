package org.firstinspires.ftc.teamcode.biobuzz.testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.biobuzz.configurations.LauncherConfig;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.BatteryMonitor;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.DashboardTelemetry;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.FieldDrawing;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.GamepadInput;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.MatchLogger;
import org.firstinspires.ftc.teamcode.biobuzz.mechanisms.Launcher;

/**
 * STUDENTS: you will change this file.
 *
 * LauncherTest.java  -  "Test: Flywheel Speed": BOTH flywheels, without the lift; tune their speed control.   ROLE: OpMode (test)
 *
 * CONTROLS (gamepad 1):   A = spin up to LAUNCH_RPM    Y = idle speed    B = stop
 * Change LAUNCH_RPM, IDLE_RPM, TICKS_PER_REV or the PIDF in the Dashboard while it spins:
 * the Launcher uses the new numbers at once.
 * STEP BY STEP: docs/PIDF_TUNING.md. First get SPEED_F, P and I from "Tuning: Flywheel PIDF".
 * WHAT TO WATCH: RPM should reach the target within about a second and stay there
 * ("READY"). Open the Dashboard's Graph view: launcher_rpm and launcher_target_rpm.
 * SPIN-UP TIME: start from stopped (B), then press A. "Spin-up time" counts how long the flywheels
 * take to get within SPEED_TOLERANCE_RPM of LAUNCH_RPM (the average, as the launch uses), and
 * the time for each side. Over SPIN_UP_TIMEOUT_MS, a real launch would stop with LAUNCHER TIMEOUT.
 *   Slow to reach it, or sags after each ball -> raise LauncherConfig.SPEED_F, then SPEED_P.
 *   Overshoots and wobbles -> lower SPEED_P.
 *   RPM reads about double or half of what it should -> TICKS_PER_REV is wrong.
 * To tune LAUNCH_RPM itself, use "Test: Launch Sequence" (it feeds real balls) from our launch spot.
 */
@TeleOp(name = "TrialBot Test: Flywheel Speed", group = "Tests")
public class LauncherTest extends OpMode {

    private Telemetry t;
    private GamepadInput pad;
    private BatteryMonitor battery;
    private Launcher launcher;

    // Spin-up timing: starts when A is pressed, ends when the flywheels reach the target.
    private final ElapsedTime spinUpTimer = new ElapsedTime();
    private boolean timing = false;
    private double startRpm = 0;
    private double secondsBoth = -1;    // -1 = not reached yet
    private double secondsLeft = -1;
    private double secondsRight = -1;

    @Override
    public void init() {
        t = DashboardTelemetry.create(telemetry);
        pad = new GamepadInput(gamepad1);
        battery = new BatteryMonitor(hardwareMap);
        launcher = new Launcher(hardwareMap);   // ONLY the launcher; nothing moves
    }

    @Override
    public void start() {
        MatchLogger.start("LauncherTest", battery.getVoltage());
    }

    @Override
    public void loop() {
        boolean spinUp = pad.isAPressed();
        boolean idle = pad.isYPressed();
        boolean stop = pad.isBPressed();

        if (spinUp) {
            launcher.spinUp();
            startTiming();
        }
        if (idle) {
            launcher.idle();
            timing = false;
        }
        if (stop) {
            launcher.runStop();
            timing = false;
        }
        launcher.runUpdate();
        if (timing) {
            watchSpinUp();
        }

        t.addLine("A = spin up   Y = idle   B = stop");
        t.addData("LAUNCH_RPM", "%.0f", LauncherConfig.LAUNCH_RPM);
        t.addData("getRpm() / getTargetRpm()", "%.0f / %.0f", launcher.getRpm(), launcher.getTargetRpm());
        t.addData("isUpToSpeed()", launcher.isUpToSpeed());
        t.addData("isFaulted()", launcher.isFaulted());
        showSpinUpTime();
        t.addData("Battery", "%.1f V", battery.getVoltage());
        launcher.addTelemetry(t);
        FieldDrawing.graph("launcher_rpm", launcher.getRpm());
        FieldDrawing.graph("launcher_target_rpm", launcher.getTargetRpm());
        FieldDrawing.send();
        t.update();
    }

    /** A was pressed: start the clock again. */
    private void startTiming() {
        spinUpTimer.reset();
        timing = true;
        startRpm = launcher.getRpm();
        secondsBoth = -1;
        secondsLeft = -1;
        secondsRight = -1;
    }

    /** Write down the time each side, and the average, first gets close enough to the target. */
    private void watchSpinUp() {
        double seconds = spinUpTimer.seconds();
        double target = launcher.getTargetRpm();
        double tolerance = LauncherConfig.SPEED_TOLERANCE_RPM;
        if (secondsLeft < 0 && Math.abs(launcher.getRpmLeft() - target) <= tolerance) {
            secondsLeft = seconds;
        }
        if (secondsRight < 0 && Math.abs(launcher.getRpmRight() - target) <= tolerance) {
            secondsRight = seconds;
        }
        if (secondsBoth < 0 && launcher.isUpToSpeed()) {
            secondsBoth = seconds;
        }
        boolean allDone = secondsBoth >= 0 && secondsLeft >= 0 && secondsRight >= 0;
        if (allDone) {
            timing = false;
            MatchLogger.event("SPIN_UP", String.format("%.0f -> %.0f rpm in %.2f s (left %.2f s, right %.2f s)",
                    startRpm, target, secondsBoth, secondsLeft, secondsRight));
        }
    }

    private void showSpinUpTime() {
        if (secondsBoth < 0 && !timing) {
            t.addData("Spin-up time", "press B, then A");
            return;
        }
        String both;
        if (secondsBoth >= 0) {
            both = String.format("%.2f s", secondsBoth);
        }
        else {
            both = String.format("%.1f s so far...", spinUpTimer.seconds());
        }
        t.addData("Spin-up time", "%s (from %.0f rpm)", both, startRpm);
        t.addData("   left / right", "%s / %s", sideTime(secondsLeft), sideTime(secondsRight));
        double limit = LauncherConfig.SPIN_UP_TIMEOUT_MS / 1000.0;
        boolean tooSlow = (secondsBoth >= 0 && secondsBoth > limit) || (secondsBoth < 0 && timing && spinUpTimer.seconds() > limit);
        if (tooSlow) {
            t.addLine(String.format("CHECK: slower than SPIN_UP_TIMEOUT_MS (%.1f s): a launch would time out", limit));
        }
    }

    private String sideTime(double seconds) {
        if (seconds >= 0) {
            return String.format("%.2f s", seconds);
        }
        return "not yet";
    }

    @Override
    public void stop() {
        launcher.runStop();
        MatchLogger.stop("");
    }
}
