package org.firstinspires.ftc.teamcode.biobuzz.testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import org.firstinspires.ftc.teamcode.biobuzz.configurations.HardwareNames;
import org.firstinspires.ftc.teamcode.biobuzz.configurations.LauncherConfig;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.BatteryMonitor;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.GamepadInput;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * FlywheelPidfTuning.java  -  measure both flywheels, get their PIDF.        ROLE: OpMode (tuning)
 * A one-time job on a new robot (or a changed flywheel). Step by step: docs/PIDF_TUNING.md.
 *
 * TRIALBOT: it runs BOTH shooter motors ("LShooter" and "RShooter") together, as the launcher
 * does, and measures each one. Launcher gives both motors the same PIDF numbers, so the numbers
 * come from the SLOWER motor: then neither motor is asked for more than it can do.
 *
 * CONTROLS (gamepad 1):   X = run at full power and measure    B = stop
 * Start from stopped. Wait until "Top speed" stops rising (about 3 s), then press B.
 *
 * It drives the motors directly (not through Launcher): full power, no speed control, and it
 * keeps the highest speed it sees on each side. From the slower side:
 *   F = 32767 / top speed in ticks per second (REV's formula, docs.revrobotics.com/first-global/fgc-pid).
 *   P = 0.1 x F is REV's STARTING point only. The TrialBot needed P 30 (REV gave 1.3):
 *       find P with "Test: Flywheel Speed".
 *   I = 0 and D = 0. REV says I = 0.1 x P, but on the TrialBot any I made the flywheels
 *       overshoot and stay too fast.
 * Type them into LauncherConfig (SPEED_F, SPEED_P, SPEED_I, SPEED_D), then tune P with
 * "Test: Flywheel Speed".
 *
 * FULL-POWER TIME: how long each side takes from X to LAUNCH_RPM at full power. No PIDF can
 * get there faster, so this is the shortest spin-up time possible. SPIN_UP_TIMEOUT_MS must be
 * longer than it (with room for a weaker battery). If it is long, a higher IDLE_RPM between
 * launches helps more than any PIDF.
 *
 * The two top speeds should be close. More than SIDES_DIFFER_PERCENT apart: check that
 * side's motor, belt and encoder cable before using the numbers.
 *
 * BATTERY: the top speed, and so F, depends on it. Use a charged battery. It shows the voltage
 * before X, and the lowest and highest while the motors run (it drops a lot as they speed up).
 *
 * LOG: each measurement (B after X, or STOP) adds one row to
 *   /sdcard/FIRST/data/biobuzz-tuning/trialbot_pidf_tuning.csv
 * date, battery (before, lowest, highest), motors, TICKS_PER_REV, each side's top speed and
 * full-power time, and the numbers. Not in biobuzz-logs: Log Viewer reads every file there as
 * a match log. Not BioBuzz's pidf_tuning.csv: this one has a column for each side. A file with
 * older columns is renamed (..._old_<date>.csv) and a new one started.
 */
@TeleOp(name = "TrialBot Tuning: Flywheel PIDF", group = "Tuning")
public class FlywheelPidfTuning extends OpMode {

    private static final double SIDES_DIFFER_PERCENT = 5;
    private static final File LOG_FILE =
            new File(AppUtil.FIRST_FOLDER, "data/biobuzz-tuning/trialbot_pidf_tuning.csv");
    private static final String LOG_HEADER = "date,battery_v,battery_min_v,battery_max_v,"
            + "motor_left,motor_right,ticks_per_rev,"
            + "top_ticks_per_s_left,top_ticks_per_s_right,top_rpm_left,top_rpm_right,"
            + "launch_rpm,full_power_s,full_power_s_left,full_power_s_right,"
            + "speed_p,speed_i,speed_d,speed_f";

    private DcMotorEx flywheelLeft;
    private DcMotorEx flywheelRight;
    private BatteryMonitor battery;
    private GamepadInput pad;
    private boolean running = false;
    private double topTicksPerSecondLeft = 0;
    private double topTicksPerSecondRight = 0;
    private double startVolts = 0;      // before full power
    private double lowestVolts = 0;     // the battery sags at full power: keep the lowest
    private double highestVolts = 0;    // and the highest

    // Full-power time: from X until each side reaches LAUNCH_RPM. -1 = not reached yet.
    private final ElapsedTime fullPowerTimer = new ElapsedTime();
    private double launchRpm = 0;       // LAUNCH_RPM when X was pressed
    private double secondsLeft = -1;
    private double secondsRight = -1;
    private String logStatus = "";

    @Override
    public void init() {
        flywheelLeft = setUpMotor(HardwareNames.MOTOR_LAUNCHER_LEFT,
                HardwareNames.MOTOR_LAUNCHER_LEFT_REVERSED);
        flywheelRight = setUpMotor(HardwareNames.MOTOR_LAUNCHER_RIGHT,
                HardwareNames.MOTOR_LAUNCHER_RIGHT_REVERSED);
        battery = new BatteryMonitor(hardwareMap);
        pad = new GamepadInput(gamepad1);
    }

    @Override
    public void loop() {
        boolean measure = pad.isXPressed();
        boolean stop = pad.isBPressed();

        double ticksPerSecondLeft = Math.abs(flywheelLeft.getVelocity());
        double ticksPerSecondRight = Math.abs(flywheelRight.getVelocity());

        if (measure && !running) {
            running = true;
            topTicksPerSecondLeft = 0;   // a new measurement
            topTicksPerSecondRight = 0;
            startVolts = battery.getVoltage();
            lowestVolts = startVolts;
            highestVolts = startVolts;
            launchRpm = LauncherConfig.LAUNCH_RPM;
            secondsLeft = -1;
            secondsRight = -1;
            logStatus = "";
            setPower(1.0);   // both sides together, as the launcher runs them
            fullPowerTimer.reset();
        }
        if (stop && running) {
            running = false;
            setPower(0);
            writeLogRow();
        }

        if (running) {
            topTicksPerSecondLeft = Math.max(topTicksPerSecondLeft, ticksPerSecondLeft);
            topTicksPerSecondRight = Math.max(topTicksPerSecondRight, ticksPerSecondRight);
            double volts = battery.getVoltage();
            lowestVolts = Math.min(lowestVolts, volts);
            highestVolts = Math.max(highestVolts, volts);
            if (secondsLeft < 0 && toRpm(ticksPerSecondLeft) >= launchRpm) {
                secondsLeft = fullPowerTimer.seconds();
            }
            if (secondsRight < 0 && toRpm(ticksPerSecondRight) >= launchRpm) {
                secondsRight = fullPowerTimer.seconds();
            }
        }

        telemetry.addLine("X = full power and measure (from stopped)    B = stop");
        telemetry.addData("Running", running);
        telemetry.addData("Speed now", "left %.0f, right %.0f ticks/s (%.0f, %.0f RPM)",
                ticksPerSecondLeft, ticksPerSecondRight,
                toRpm(ticksPerSecondLeft), toRpm(ticksPerSecondRight));
        double slowest = getSlowerTopSpeed();
        if (slowest > 0) {
            double f = 32767.0 / slowest;
            double p = 0.1 * f;
            telemetry.addData("Top speed", "left %.0f, right %.0f ticks/s (%.0f, %.0f RPM)",
                    topTicksPerSecondLeft, topTicksPerSecondRight,
                    toRpm(topTicksPerSecondLeft), toRpm(topTicksPerSecondRight));
            if (getSidesDifferPercent() > SIDES_DIFFER_PERCENT) {
                telemetry.addData("CHECK", "the sides differ by %.0f%%: motor, belt, encoder cable",
                        getSidesDifferPercent());
            }
            showFullPowerTime();
            telemetry.addLine("Type into LauncherConfig (from the slower side):");
            telemetry.addData("SPEED_F", "%.2f", f);
            telemetry.addData("SPEED_P", "%.2f to start; raise it in Test: Flywheel Speed (TrialBot: 30)", p);
            telemetry.addData("SPEED_I", "0 (any I made the TrialBot overshoot)");
            telemetry.addData("SPEED_D", "0");
            telemetry.addData("Battery", "%.1f V before, %.1f V lowest, %.1f V highest",
                    startVolts, lowestVolts, highestVolts);
            if (!logStatus.isEmpty()) {
                telemetry.addData("Log", logStatus);
            }
        } else {
            telemetry.addData("Top speed", "not measured yet: press X");
        }
        telemetry.update();
    }

    @Override
    public void stop() {
        setPower(0);
        if (running) {
            writeLogRow();   // stopped from the Driver Station instead of B: keep the measurement
        }
    }

    /** The full-power time to LAUNCH_RPM: the fastest any PIDF can spin up. */
    private void showFullPowerTime() {
        String left = formatSeconds(secondsLeft);
        String right = formatSeconds(secondsRight);
        if (secondsLeft >= 0 && secondsRight >= 0) {
            double both = getFullPowerSeconds();
            telemetry.addData("Full power to " + Math.round(launchRpm) + " RPM",
                    "%.2f s (left %s, right %s)", both, left, right);
            telemetry.addLine("  No PIDF is faster. SPIN_UP_TIMEOUT_MS must be longer (now "
                    + Math.round(LauncherConfig.SPIN_UP_TIMEOUT_MS) + ").");
            if (both * 1000 > LauncherConfig.SPIN_UP_TIMEOUT_MS) {
                telemetry.addData("CHECK", "longer than SPIN_UP_TIMEOUT_MS: a launch from stopped will time out");
            }
        } else if (running) {
            telemetry.addData("Full power to " + Math.round(launchRpm) + " RPM",
                    "%.1f s so far (left %s, right %s)", fullPowerTimer.seconds(), left, right);
        } else {
            telemetry.addData("Full power to " + Math.round(launchRpm) + " RPM",
                    "NOT reached (left %s, right %s): LAUNCH_RPM is above the top speed", left, right);
        }
    }

    private DcMotorEx setUpMotor(String name, boolean reversed) {
        DcMotorEx motor = hardwareMap.get(DcMotorEx.class, name);
        if (reversed) {
            motor.setDirection(DcMotor.Direction.REVERSE);
        } else {
            motor.setDirection(DcMotor.Direction.FORWARD);
        }
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);   // the encoder is still read
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        return motor;
    }

    private void setPower(double power) {
        flywheelLeft.setPower(power);
        flywheelRight.setPower(power);
    }

    /** The PIDF numbers come from the slower side (0 = not measured yet). */
    private double getSlowerTopSpeed() {
        return Math.min(topTicksPerSecondLeft, topTicksPerSecondRight);
    }

    private double getSidesDifferPercent() {
        double faster = Math.max(topTicksPerSecondLeft, topTicksPerSecondRight);
        if (faster <= 0) {
            return 0;
        }
        return 100.0 * (faster - getSlowerTopSpeed()) / faster;
    }

    /** When BOTH sides had reached LAUNCH_RPM (-1 = one side never did). */
    private double getFullPowerSeconds() {
        if (secondsLeft < 0 || secondsRight < 0) {
            return -1;
        }
        return Math.max(secondsLeft, secondsRight);
    }

    private String formatSeconds(double seconds) {
        if (seconds < 0) {
            return "-";
        }
        return String.format(Locale.US, "%.2f s", seconds);
    }

    /** One row in trialbot_pidf_tuning.csv for this measurement. The header is written once. */
    private void writeLogRow() {
        double slowest = getSlowerTopSpeed();
        if (slowest <= 0) {
            logStatus = "nothing measured on one side, not written";
            return;
        }
        double f = 32767.0 / slowest;
        double p = 0.1 * f;
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        String row = String.format(Locale.US,
                "%s,%.2f,%.2f,%.2f,%s,%s,%.0f,%.0f,%.0f,%.0f,%.0f,%.0f,%.2f,%.2f,%.2f,%.2f,0,0,%.2f",
                date, startVolts, lowestVolts, highestVolts,
                HardwareNames.MOTOR_LAUNCHER_LEFT, HardwareNames.MOTOR_LAUNCHER_RIGHT,
                LauncherConfig.TICKS_PER_REV,
                topTicksPerSecondLeft, topTicksPerSecondRight,
                toRpm(topTicksPerSecondLeft), toRpm(topTicksPerSecondRight),
                launchRpm, getFullPowerSeconds(), secondsLeft, secondsRight,
                p, f);
        try {
            File folder = LOG_FILE.getParentFile();
            if (folder != null && !folder.isDirectory()) {
                folder.mkdirs();
            }
            String moved = moveOldLogAside();
            boolean isNew = !LOG_FILE.exists();
            try (FileWriter writer = new FileWriter(LOG_FILE, true)) {   // true = add to the end
                if (isNew) {
                    writer.write(LOG_HEADER + "\n");
                }
                writer.write(row + "\n");
            }
            logStatus = "written to " + LOG_FILE.getPath() + moved;
        } catch (IOException e) {
            logStatus = "NOT written: " + e.getMessage();
        }
    }

    /**
     * A log file with different columns (from an older version of this OpMode) is renamed, so
     * every row in the file matches its header. Returns a note for the telemetry ("" = nothing moved).
     */
    private String moveOldLogAside() throws IOException {
        if (!LOG_FILE.exists()) {
            return "";
        }
        String header;
        try (BufferedReader reader = new BufferedReader(new FileReader(LOG_FILE))) {
            header = reader.readLine();
        }
        if (LOG_HEADER.equals(header)) {
            return "";
        }
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File old = new File(LOG_FILE.getParentFile(), "trialbot_pidf_tuning_old_" + stamp + ".csv");
        if (!LOG_FILE.renameTo(old)) {
            throw new IOException("could not rename the old log (other columns) to " + old.getName());
        }
        return " (the old file, with other columns, is now " + old.getName() + ")";
    }

    private double toRpm(double ticksPerSecond) {
        return ticksPerSecond * 60.0 / LauncherConfig.TICKS_PER_REV;
    }
}
