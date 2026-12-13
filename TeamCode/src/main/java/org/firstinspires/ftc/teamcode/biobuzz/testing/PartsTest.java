package org.firstinspires.ftc.teamcode.biobuzz.testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareDevice;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.biobuzz.configurations.ControlsConfig;
import org.firstinspires.ftc.teamcode.biobuzz.configurations.HardwareNames;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.BatteryMonitor;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.DashboardTelemetry;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.GamepadInput;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.MatchLogger;

/**
 * MENTORS: you do not need to change this file.
 *
 * PartsTest.java  -  move ONE motor or servo at a time, to check wiring and direction.   ROLE: OpMode (test)
 *
 * It builds nothing but the devices in HardwareNames.ALL_DEVICES, found with
 * hardwareMap.tryGet(...), so a missing device is listed instead of stopping the OpMode.
 * Nothing moves until you push a stick, and only the device you picked moves.
 *
 * PAIRS (TrialBot): the two flywheel motors are ONE entry, and so are the two lift servos
 * (HardwareNames.MOVE_TOGETHER). They always move together, because moving one side alone
 * can twist the lift or make one flywheel drag the other. A pair uses the _REVERSED values
 * in HardwareNames, so both sides should turn the same way. If they fight (one flywheel
 * the wrong way, or the lift twists), let go at once and flip ONE side's _REVERSED value.
 * If one device of a pair is MISSING, both are listed on their own instead.
 *
 * CONTROLS (gamepad 1):
 *   D-pad up / down   pick the device (the one that was moving stops)
 *   Left stick Y      MOTOR or CONTINUOUS SERVO: power, up to ControlsConfig.PARTS_TEST_MAX_POWER
 *   Right stick Y     SERVO: move the position slowly (ControlsConfig.PARTS_TEST_SERVO_STEP per loop)
 *   X                 SERVO: go to the middle (0.5)
 *
 * A continuous servo (configured as "Continuous Rotation Servo") spins like a small
 * motor (the TrialBot has none). A plain servo moves to a position: the two lift servos.
 *
 * WHAT TO WATCH: push the left stick UP. A motor or continuous servo should turn the way
 * that moves the mechanism "forward": the intake roller pulls balls IN, the flywheels
 * throw OUT. The lift should go UP as its position goes up.
 * A SINGLE device ignores its REVERSED value: it shows how it turns as wired. If it turns
 * the other way while its REVERSED value in HardwareNames is false, set it to true (and the
 * other way round). A PAIR uses its REVERSED values (see PAIRS above): if the pair turns
 * the wrong way, flip BOTH sides' values. A motor's encoder count should go UP (for a
 * pair, both counts). A flywheel encoder that stays at 0 is not plugged in: the launch
 * can never get up to speed. "MISSING" means the name in HardwareNames does not match
 * the Robot Controller configuration.
 */
@TeleOp(name = "TrialBot Test: Parts", group = "Tests")
public class PartsTest extends OpMode {

    private Telemetry t;
    private GamepadInput pad;
    private BatteryMonitor battery;

    // One slot per name in HardwareNames.ALL_DEVICES. A slot is null when it is not that kind.
    private final String[] names = HardwareNames.ALL_DEVICES;
    private final DcMotorEx[] motors = new DcMotorEx[names.length];
    private final Servo[] servos = new Servo[names.length];
    private final CRServo[] spinners = new CRServo[names.length];   // continuous servos
    private final boolean[] found = new boolean[names.length];
    // A pair (HardwareNames.MOVE_TOGETHER): the first device's slot is the entry, its
    // partner is the second device's slot, and the second slot is hidden from the list.
    private final int[] partner = new int[names.length];      // -1 = not in a pair
    private final boolean[] hidden = new boolean[names.length];
    private int selected = 0;

    @Override
    public void init() {
        t = DashboardTelemetry.create(telemetry);
        pad = new GamepadInput(gamepad1);
        battery = new BatteryMonitor(hardwareMap);
        for (int i = 0; i < names.length; i++) {
            motors[i] = hardwareMap.tryGet(DcMotorEx.class, names[i]);
            servos[i] = hardwareMap.tryGet(Servo.class, names[i]);
            spinners[i] = hardwareMap.tryGet(CRServo.class, names[i]);
            found[i] = hardwareMap.tryGet(HardwareDevice.class, names[i]) != null;
            partner[i] = -1;
            // Nothing moves here: we only found the devices (rule G304.H).
        }
        for (String[] pair : HardwareNames.MOVE_TOGETHER) {
            makePair(indexOf(pair[0]), indexOf(pair[1]));
        }
    }

    /** Join two slots into one entry, if both are motors or both are servos. */
    private void makePair(int first, int second) {
        if (first < 0 || second < 0) {
            return;
        }
        boolean bothMotors = motors[first] != null && motors[second] != null;
        boolean bothServos = servos[first] != null && servos[second] != null;
        if (!bothMotors && !bothServos) {
            return;   // one is missing: list them on their own
        }
        partner[first] = second;
        hidden[second] = true;
        // A pair turns the way the code turns it: with the _REVERSED values. (A setting, not a movement.)
        if (bothMotors) {
            motors[first].setDirection(HardwareNames.direction(HardwareNames.isReversed(names[first])));
            motors[second].setDirection(HardwareNames.direction(HardwareNames.isReversed(names[second])));
        } else {
            servos[first].setDirection(servoDirection(HardwareNames.isReversed(names[first])));
            servos[second].setDirection(servoDirection(HardwareNames.isReversed(names[second])));
        }
    }

    private Servo.Direction servoDirection(boolean reversed) {
        if (reversed) {
            return Servo.Direction.REVERSE;
        } else {
            return Servo.Direction.FORWARD;
        }
    }

    private int indexOf(String name) {
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(name)) {
                return i;
            }
        }
        return -1;
    }

    /** The next entry up or down the list, skipping the hidden second half of each pair. */
    private int step(int from, int direction) {
        int i = from;
        do {
            i = (i + direction + names.length) % names.length;
        } while (hidden[i]);
        return i;
    }

    @Override
    public void init_loop() {
        showDeviceList();
        t.update();
    }

    @Override
    public void start() {
        MatchLogger.start("PartsTest", battery.getVoltage());
    }

    @Override
    public void loop() {
        boolean next = pad.isDpadDownPressed();
        boolean previous = pad.isDpadUpPressed();
        boolean servoMiddle = pad.isXPressed();

        if (next || previous) {
            stopSelected();
            if (next) {
                selected = step(selected, 1);
            } else {
                selected = step(selected, -1);
            }
            MatchLogger.event("PARTS", "selected " + entryName(selected));
        }

        DcMotorEx motor = motors[selected];
        Servo servo = servos[selected];
        CRServo spinner = spinners[selected];
        int other = partner[selected];
        if (motor != null) {
            double power = pad.getLeftStickY() * ControlsConfig.PARTS_TEST_MAX_POWER;
            motor.setPower(power);
            if (other >= 0) {
                motors[other].setPower(power);   // a pair: both sides get the same power
            }
        }
        if (spinner != null) {
            spinner.setPower(pad.getLeftStickY() * ControlsConfig.PARTS_TEST_MAX_POWER);
        }
        if (servo != null) {
            double position = servo.getPosition() + pad.getRightStickY() * ControlsConfig.PARTS_TEST_SERVO_STEP;
            if (servoMiddle) {
                position = 0.5;
            }
            position = Math.max(0, Math.min(1, position));
            servo.setPosition(position);
            if (other >= 0) {
                servos[other].setPosition(position);   // a pair: both sides go to the same position
            }
        }

        showSelected();
        showDeviceList();
        t.update();
    }

    @Override
    public void stop() {
        stopSelected();
        MatchLogger.stop("");
    }

    /** The motor or continuous servo that was moving stops when another device is picked, and at STOP. */
    private void stopSelected() {
        if (motors[selected] != null) {
            motors[selected].setPower(0);
        }
        if (partner[selected] >= 0 && motors[partner[selected]] != null) {
            motors[partner[selected]].setPower(0);
        }
        if (spinners[selected] != null) {
            spinners[selected].setPower(0);
        }
    }

    private void showSelected() {
        t.addData("SELECTED", entryName(selected));
        DcMotorEx motor = motors[selected];
        int other = partner[selected];
        if (motor != null && other >= 0) {
            showMotor(names[selected], motor);
            showMotor(names[other], motors[other]);
            t.addLine("Left stick Y = power, BOTH motors. Both encoders should count UP.");
            t.addLine("Fighting each other? Let go, flip ONE side's _REVERSED in HardwareNames.");
        } else if (servos[selected] != null && other >= 0) {
            t.addData("Servo positions", String.format("%s %.3f, %s %.3f",
                    names[selected], servos[selected].getPosition(), names[other], servos[other].getPosition()));
            t.addLine("Right stick Y = move BOTH slowly, X = middle (0.5)");
            t.addLine("Lift twists? Let go, flip ONE side's _REVERSED in HardwareNames.");
        } else if (motor != null) {
            String direction = "forward";
            if (motor.getDirection() == DcMotor.Direction.REVERSE) {
                direction = "REVERSED";
            }
            t.addData("Motor power", String.format("%.2f  (%s)", motor.getPower(), direction));
            t.addData("Encoder", String.format("%d ticks, %.0f ticks/s", motor.getCurrentPosition(), motor.getVelocity()));
            t.addData("Current", String.format("%.2f A", motor.getCurrent(CurrentUnit.AMPS)));
            t.addLine("Left stick Y = power");
        } else if (spinners[selected] != null) {
            CRServo spinner = spinners[selected];
            String direction = "forward";
            if (spinner.getDirection() == DcMotorSimple.Direction.REVERSE) {
                direction = "REVERSED";
            }
            t.addData("Continuous servo power", String.format("%.2f  (%s)", spinner.getPower(), direction));
            t.addLine("Left stick Y = power. No encoder: watch which way it turns.");
        } else if (servos[selected] != null) {
            t.addData("Servo position", String.format("%.3f", servos[selected].getPosition()));
            t.addLine("Right stick Y = move slowly, X = middle (0.5)");
            t.addLine("Spins nonstop? It is a continuous servo: configure it as Continuous Rotation Servo.");
        } else if (found[selected]) {
            t.addLine("Found, but not a motor or servo: nothing to move.");
        } else {
            t.addLine("MISSING: check the name in HardwareNames and the robot configuration.");
        }
        t.addData("Battery", String.format("%.1f V", battery.getVoltage()));
    }

    private void showDeviceList() {
        t.addLine("--- D-pad up/down picks a device ---");
        for (int i = 0; i < names.length; i++) {
            if (hidden[i]) {
                continue;   // shown with its partner
            }
            String kind = "MISSING";
            if (HardwareNames.isSwitchedOff(names[i])) {
                kind = "switched off";
            } else if (motors[i] != null) {
                kind = "motor";
            } else if (spinners[i] != null) {
                kind = "continuous servo";
            } else if (servos[i] != null) {
                kind = "servo";
            } else if (found[i]) {
                kind = "sensor";
            }
            String marker = "   ";
            if (i == selected) {
                marker = ">> ";
            }
            if (partner[i] >= 0) {
                kind = "2 " + kind + "s, together";
            }
            t.addLine(marker + entryName(i) + "  (" + kind + ")");
        }
    }

    /** "LShooter + RShooter" for a pair, the device's name otherwise. */
    private String entryName(int i) {
        if (partner[i] >= 0) {
            return names[i] + " + " + names[partner[i]];
        }
        return names[i];
    }

    private void showMotor(String name, DcMotorEx motor) {
        String direction = "forward";
        if (motor.getDirection() == DcMotor.Direction.REVERSE) {
            direction = "REVERSED";
        }
        t.addData(name, String.format("power %.2f (%s), %d ticks, %.0f ticks/s, %.2f A",
                motor.getPower(), direction, motor.getCurrentPosition(), motor.getVelocity(),
                motor.getCurrent(CurrentUnit.AMPS)));
    }
}
