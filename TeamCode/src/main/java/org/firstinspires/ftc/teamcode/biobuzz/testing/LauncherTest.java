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
 * STEP BY STEP: docs/PIDF_TUNING.md. First get SPEED_F, a starting P and the full-power time from "Tuning: Flywheel PIDF".
 * WHAT TO WATCH: RPM should reach the target within about a second and stay there
 * ("READY"). Open the Dashboard's Graph view: launcher_rpm and launcher_target_rpm.
 * SPIN-UP TIME: start from stopped (B), then press A. "Spin-up time" counts how long the flywheels
 * take to get within SPEED_TOLERANCE_RPM of LAUNCH_RPM (the average, as the launch uses), and
 * the time for each side. Over SPIN_UP_TIMEOUT_MS, a real launch would stop with LAUNCHER TIMEOUT.
 * TOP RPM: the fastest RPM from A until SETTLE_SECONDS after the target is reached. Above the
 * target = overshoot (P too high).
 * THE LOG: each run is one SPIN_UP event in the match log, with the PIDF, the times, the top RPM
 * and the battery. The DATA rows have every side's RPM 20 times a second (docs/MATCH_LOGS.md).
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

    // Spin-up timing: starts when A is pressed. One run ends SETTLE_SECONDS after the target is
    // reached (to catch any overshoot), or when A, Y, B or STOP is pressed first.
    private static final double SETTLE_SECONDS = 2.0;
    private final ElapsedTime spinUpTimer = new ElapsedTime();
    private boolean timing = false;
    private int runNumber = 0;
    private double startRpm = 0;
    private double startVolts = 0;
    private double secondsBoth = -1;    // -1 = not reached yet
    private double secondsLeft = -1;
    private double secondsRight = -1;
    private double maxRpm = 0;          // the fastest average RPM in this run
    private double maxLeft = 0;
    private double maxRight = 0;
    private double minVolts = 0;        // the lowest battery voltage in this run (it drops while the motors speed up)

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
            finishRun("A pressed again");
            launcher.spinUp();
            startRun();
        }
        if (idle) {
            finishRun("idle (Y)");
            launcher.idle();
        }
        if (stop) {
            finishRun("stopped (B)");
            launcher.runStop();
        }
        launcher.runUpdate();
        if (timing) {
            watchRun();
        }
        writeLogRow();

        t.addLine("A = spin up   Y = idle   B = stop");
        t.addData("LAUNCH_RPM", "%.0f", LauncherConfig.LAUNCH_RPM);
        t.addData("getRpm() / getTargetRpm()", "%.0f / %.0f", launcher.getRpm(), launcher.getTargetRpm());
        t.addData("isUpToSpeed()", launcher.isUpToSpeed());
        t.addData("isFaulted()", launcher.isFaulted());
        showRun();
        t.addData("Battery", "%.1f V", battery.getVoltage());
        launcher.addTelemetry(t);
        FieldDrawing.graph("launcher_rpm", launcher.getRpm());
        FieldDrawing.graph("launcher_target_rpm", launcher.getTargetRpm());
        FieldDrawing.send();
        t.update();
    }

    /** A was pressed: start a new run. */
    private void startRun() {
        spinUpTimer.reset();
        timing = true;
        runNumber++;
        startRpm = launcher.getRpm();
        startVolts = battery.getVoltage();
        minVolts = startVolts;
        secondsBoth = -1;
        secondsLeft = -1;
        secondsRight = -1;
        maxRpm = 0;
        maxLeft = 0;
        maxRight = 0;
    }

    /** Every loop of a run: the time each side first gets close enough, and the top RPM. */
    private void watchRun() {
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
        maxRpm = Math.max(maxRpm, launcher.getRpm());
        maxLeft = Math.max(maxLeft, launcher.getRpmLeft());
        maxRight = Math.max(maxRight, launcher.getRpmRight());
        minVolts = Math.min(minVolts, battery.getVoltage());

        boolean settled = secondsBoth >= 0 && seconds >= secondsBoth + SETTLE_SECONDS;
        if (settled) {
            finishRun("done");
        }
    }

    /** End the run (if one is going) and write it to the log as one SPIN_UP event. */
    private void finishRun(String how) {
        if (!timing) {
            return;
        }
        timing = false;
        double target = launcher.getTargetRpm();
        MatchLogger.event("SPIN_UP", String.format(
                "run=%d end=%s p=%.3f i=%.4f d=%.3f f=%.3f target=%.0f from_rpm=%.0f"
                        + " time_s=%.2f left_s=%.2f right_s=%.2f"
                        + " max_rpm=%.0f max_left=%.0f max_right=%.0f overshoot=%.0f battery_v=%.1f min_battery_v=%.1f",
                runNumber, how, LauncherConfig.SPEED_P, LauncherConfig.SPEED_I, LauncherConfig.SPEED_D,
                LauncherConfig.SPEED_F, target, startRpm, secondsBoth, secondsLeft, secondsRight,
                maxRpm, maxLeft, maxRight, maxRpm - target, startVolts, minVolts));
    }

    /** One DATA row: both sides' RPM, the target, the PIDF and the battery. */
    private void writeLogRow() {
        if (!MatchLogger.isRowDue()) {
            return;
        }
        launcher.addLogData();
        MatchLogger.value("run", timing ? runNumber : 0);
        MatchLogger.value("speed_p", LauncherConfig.SPEED_P);
        MatchLogger.value("speed_i", LauncherConfig.SPEED_I);
        MatchLogger.value("speed_f", LauncherConfig.SPEED_F);
        MatchLogger.value("battery_v", battery.getVoltage());
        MatchLogger.endRow();
    }

    private void showRun() {
        if (runNumber == 0) {
            t.addData("Spin-up time", "press B, wait, then A");
            return;
        }
        String both;
        if (secondsBoth >= 0) {
            both = String.format("%.2f s", secondsBoth);
        }
        else if (timing) {
            both = String.format("%.1f s so far...", spinUpTimer.seconds());
        }
        else {
            both = "not reached";
        }
        t.addData("Run " + runNumber + " spin-up time", "%s (from %.0f rpm)", both, startRpm);
        t.addData("   left / right", "%s / %s", sideTime(secondsLeft), sideTime(secondsRight));
        t.addData("Top RPM", "%.0f (%+.0f vs target)   left %.0f / right %.0f",
                maxRpm, maxRpm - launcher.getTargetRpm(), maxLeft, maxRight);
        if (timing && secondsBoth >= 0) {
            t.addLine("Watching for overshoot...");
        }
        else if (!timing) {
            t.addLine("Run " + runNumber + " saved in the log");
        }
        double limit = LauncherConfig.SPIN_UP_TIMEOUT_MS / 1000.0;
        boolean tooSlow = (secondsBoth > limit) || (secondsBoth < 0 && timing && spinUpTimer.seconds() > limit);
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
        finishRun("STOP");
        launcher.runStop();
        MatchLogger.stop("");
    }
}
