package org.firstinspires.ftc.teamcode.biobuzz.testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import org.firstinspires.ftc.teamcode.biobuzz.configurations.HardwareNames;
import org.firstinspires.ftc.teamcode.biobuzz.configurations.LauncherConfig;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.BatteryMonitor;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.GamepadInput;

import java.io.File;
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
 * Wait until "Top speed" stops rising (about 3 s), then press B.
 *
 * It drives the motors directly (not through Launcher): full power, no speed control, and it
 * keeps the highest speed it sees on each side. From the slower side, REV's formulas give the
 * PIDF numbers (docs.revrobotics.com/first-global/fgc-pid):
 *   F = 32767 / top speed in ticks per second,  P = 0.1 x F,  I = 0.1 x P,  D = 0.
 * Type them into LauncherConfig (SPEED_F, SPEED_P, SPEED_I, SPEED_D), then check the
 * speed with "Test: Flywheel Speed".
 * The two top speeds should be close. More than SIDES_DIFFER_PERCENT apart: check that
 * side's motor, belt and encoder cable before using the numbers.
 *
 * Use a charged battery: the top speed, and so F, depends on it.
 *
 * LOG: each measurement (B after X, or STOP) adds one row to
 *   /sdcard/FIRST/data/biobuzz-tuning/trialbot_pidf_tuning.csv
 * date, battery (before, and lowest at full power), motors, TICKS_PER_REV, each side's top
 * speed, and the numbers. Not in biobuzz-logs: Log Viewer reads every file there as a match
 * log. Not BioBuzz's pidf_tuning.csv: this one has a column for each side.
 */
@TeleOp(name = "TrialBot Tuning: Flywheel PIDF", group = "Tuning")
public class FlywheelPidfTuning extends OpMode {

    private static final double SIDES_DIFFER_PERCENT = 5;
    private static final File LOG_FILE =
            new File(AppUtil.FIRST_FOLDER, "data/biobuzz-tuning/trialbot_pidf_tuning.csv");
    private static final String LOG_HEADER = "date,battery_v,battery_min_v,motor_left,motor_right,"
            + "ticks_per_rev,top_ticks_per_s_left,top_ticks_per_s_right,top_rpm_left,top_rpm_right,"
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

        if (measure && !running) {
            running = true;
            topTicksPerSecondLeft = 0;   // a new measurement
            topTicksPerSecondRight = 0;
            startVolts = battery.getVoltage();
            lowestVolts = startVolts;
            logStatus = "";
            setPower(1.0);   // both sides together, as the launcher runs them
        }
        if (stop && running) {
            running = false;
            setPower(0);
            writeLogRow();
        }

        double ticksPerSecondLeft = Math.abs(flywheelLeft.getVelocity());
        double ticksPerSecondRight = Math.abs(flywheelRight.getVelocity());
        if (running) {
            topTicksPerSecondLeft = Math.max(topTicksPerSecondLeft, ticksPerSecondLeft);
            topTicksPerSecondRight = Math.max(topTicksPerSecondRight, ticksPerSecondRight);
            lowestVolts = Math.min(lowestVolts, battery.getVoltage());
        }

        telemetry.addLine("X = full power and measure    B = stop");
        telemetry.addData("Running", running);
        telemetry.addData("Speed now", "left %.0f, right %.0f ticks/s (%.0f, %.0f RPM)",
                ticksPerSecondLeft, ticksPerSecondRight,
                toRpm(ticksPerSecondLeft), toRpm(ticksPerSecondRight));
        double slowest = getSlowerTopSpeed();
        if (slowest > 0) {
            double f = 32767.0 / slowest;
            double p = 0.1 * f;
            double i = 0.1 * p;
            telemetry.addData("Top speed", "left %.0f, right %.0f ticks/s (%.0f, %.0f RPM)",
                    topTicksPerSecondLeft, topTicksPerSecondRight,
                    toRpm(topTicksPerSecondLeft), toRpm(topTicksPerSecondRight));
            if (getSidesDifferPercent() > SIDES_DIFFER_PERCENT) {
                telemetry.addData("CHECK", "the sides differ by %.0f%%: motor, belt, encoder cable",
                        getSidesDifferPercent());
            }
            telemetry.addLine("Type into LauncherConfig (from the slower side):");
            telemetry.addData("SPEED_F", "%.2f", f);
            telemetry.addData("SPEED_P", "%.2f", p);
            telemetry.addData("SPEED_I", "%.2f", i);
            telemetry.addData("SPEED_D", "0");
            telemetry.addData("Battery", "%.1f V before, %.1f V lowest", startVolts, lowestVolts);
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

    /** One row in trialbot_pidf_tuning.csv for this measurement. The header is written once. */
    private void writeLogRow() {
        double slowest = getSlowerTopSpeed();
        if (slowest <= 0) {
            logStatus = "nothing measured on one side, not written";
            return;
        }
        double f = 32767.0 / slowest;
        double p = 0.1 * f;
        double i = 0.1 * p;
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        String row = String.format(Locale.US,
                "%s,%.2f,%.2f,%s,%s,%.0f,%.0f,%.0f,%.0f,%.0f,%.2f,%.2f,0,%.2f",
                date, startVolts, lowestVolts,
                HardwareNames.MOTOR_LAUNCHER_LEFT, HardwareNames.MOTOR_LAUNCHER_RIGHT,
                LauncherConfig.TICKS_PER_REV,
                topTicksPerSecondLeft, topTicksPerSecondRight,
                toRpm(topTicksPerSecondLeft), toRpm(topTicksPerSecondRight),
                p, i, f);
        try {
            File folder = LOG_FILE.getParentFile();
            if (folder != null && !folder.isDirectory()) {
                folder.mkdirs();
            }
            boolean isNew = !LOG_FILE.exists();
            try (FileWriter writer = new FileWriter(LOG_FILE, true)) {   // true = add to the end
                if (isNew) {
                    writer.write(LOG_HEADER + "\n");
                }
                writer.write(row + "\n");
            }
            logStatus = "written to " + LOG_FILE.getPath();
        } catch (IOException e) {
            logStatus = "NOT written: " + e.getMessage();
        }
    }

    private double toRpm(double ticksPerSecond) {
        return ticksPerSecond * 60.0 / LauncherConfig.TICKS_PER_REV;
    }
}
