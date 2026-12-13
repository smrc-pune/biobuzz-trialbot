package org.firstinspires.ftc.teamcode.biobuzz.configurations;

import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * STUDENTS: you will change this file.
 *
 * HardwareNames.java  -  THE WIRING LIST.                                      ROLE: config
 *
 * WHAT IS THIS FILE?
 * Every motor, servo and sensor has a name that we typed into the Robot Controller
 * app (Configure Robot). Each part finds its devices BY THAT NAME:
 *
 *   intakeMotor = hardwareMap.get(DcMotorEx.class, HardwareNames.MOTOR_INTAKE);
 *
 * If the name here does not match the app EXACTLY (capital letters, spaces and all),
 * the OpMode stops at INIT with:
 *   Unable to find a hardware device with name "intake" and type DcMotorEx
 *
 * THE RULE:
 * This is the ONLY file that contains device name text. Parts use the constants below,
 * never "quoted names". Pedro's pedro/Constants.java also reads the drivetrain and
 * Pinpoint names from here (filled in at drive tuning).
 *
 * HUB AND PORT: the comment after each name says where the device is plugged in
 * (Control Hub or Expansion Hub, and the port). Keep it the same as the Robot
 * Controller configuration, so this file is also the wiring sheet. The code itself
 * does not care which hub a device is on: names work across both hubs.
 *
 * WHERE THE NAMES COME FROM: the TrialBot's Robot Controller configuration
 * "DemoBotConfig" (read from the Control Hub on 2026-12-13). Every direction below comes
 * from the old TrialBot code (git tag archive/student-code, TrialBotConstants.java).
 * TODO(TrialBot): check each one with Test: Parts.
 *
 * SERVOS: the two lift servos are plain (positional) servos: in the Robot Controller app
 * they are "Servo". A continuous servo would be "Continuous Rotation Servo".
 *
 * WHEN A MOTOR OR SERVO SPINS THE WRONG WAY:
 * Flip the matching "REVERSED" value in this file (true <-> false). Nothing else.
 *
 * WHEN YOU SEE "Unable to find a hardware device with name ...":
 *   1. Open the Robot Controller app -> Configure Robot -> look at the name, on the
 *      hub and port written in the comment below.
 *   2. Make the text below match it exactly (or fix the configuration in the app).
 *   3. Still missing? Check the device's cable, and for Expansion Hub devices the
 *      hub's power and RS-485 cable.
 *
 * THE LIMITS (game rules R503, R701): at most 8 motors, 8 servos, one Control Hub and
 * one Expansion Hub. Count after every change:
 *   motors: 4 drive + intake + 2 launcher = 7 of 8
 *   servos: 2 lift = 2 of 8
 * 7 motors need the Expansion Hub: the Control Hub has only 4 motor ports.
 *
 * These are "final" on purpose: names are not tuned live, so this is not a @Config file.
 */
public class HardwareNames {

    // ==================== DRIVETRAIN (used by Pedro in pedro/Constants.java) ====================
    // On the TrialBot the left motors are on the Control Hub and the right ones on the
    // Expansion Hub. Fine for Pedro: it gets the position from the Pinpoint, not the motors.
    public static final String MOTOR_DRIVE_LEFT_FRONT = "LFMotor";       // Control Hub, motor port 1
    public static final String MOTOR_DRIVE_RIGHT_FRONT = "RFMotor";      // Expansion Hub, motor port 0
    public static final String MOTOR_DRIVE_LEFT_BACK = "LBMotor";        // Control Hub, motor port 2
    public static final String MOTOR_DRIVE_RIGHT_BACK = "RBMotor";       // Expansion Hub, motor port 1

    // Left side reversed (old TrialBot code). Pedro reads these (pedro/Constants.java), and so
    // does Robot Check: change a direction here, nowhere else.
    public static final boolean MOTOR_DRIVE_LEFT_FRONT_REVERSED = true;
    public static final boolean MOTOR_DRIVE_RIGHT_FRONT_REVERSED = false;
    public static final boolean MOTOR_DRIVE_LEFT_BACK_REVERSED = true;
    public static final boolean MOTOR_DRIVE_RIGHT_BACK_REVERSED = false;

    // ==================== ODOMETRY ====================
    // The goBILDA Pinpoint computer with 2 odometry pods: tells Pedro where the robot is.
    public static final String PINPOINT = "PinPointOdometry";            // Control Hub, I2C bus 1

    // ==================== MECHANISMS ====================
    // Intake: the roller that picks up the balls (a REV Core Hex motor). Reversed (old TrialBot code).
    public static final String MOTOR_INTAKE = "IntakeMotor";             // Control Hub, motor port 0
    public static final boolean MOTOR_INTAKE_REVERSED = true;

    // Launcher: TWO flywheel motors (goBILDA 5202, with encoders), one on each hub, driven
    // together by Launcher.java. Left forward, right reversed (old TrialBot code).
    public static final String MOTOR_LAUNCHER_LEFT = "LShooter";         // Control Hub, motor port 3
    public static final boolean MOTOR_LAUNCHER_LEFT_REVERSED = false;
    public static final String MOTOR_LAUNCHER_RIGHT = "RShooter";        // Expansion Hub, motor port 2
    public static final boolean MOTOR_LAUNCHER_RIGHT_REVERSED = true;

    // Lift: two plain servos, moved together. It is the FEEDER: up pushes the balls into the
    // flywheels (mechanisms/Feeder.java, positions in FeederConfig). Left reversed, right
    // not (old TrialBot code).
    public static final String SERVO_LIFT_LEFT = "LeftLiftServo";        // Control Hub, servo port 0
    public static final boolean SERVO_LIFT_LEFT_REVERSED = true;
    public static final String SERVO_LIFT_RIGHT = "RightLiftServo";      // Expansion Hub, servo port 3
    public static final boolean SERVO_LIFT_RIGHT_REVERSED = false;

    // Cameras: up to two, each OPTIONAL (docs/CAMERA_GUIDE.md). Each has a USE_ switch:
    //   false = the code never looks for it: every OpMode runs without it, and the checks show "off".
    //   true  = it is used. Missing or not answering at INIT? It is marked FAULTED; the rest still runs.
    // HIVE camera: a USB webcam looking UP at the CELL tags (on the TrialBot: an Arducam).
    // In the robot configuration it is a "Webcam".
    public static final String WEBCAM_HIVE = "Arducam";                // Control Hub, USB port
    // TODO(TrialBot): true once the webcam is mounted, aimed and calibrated (docs/CAMERA_GUIDE.md).
    public static final boolean USE_HIVE_WEBCAM = false;
    // Object camera: the HuskyLens, recognising NECTAR and POLLEN by colour.
    // In the robot configuration it is a "HuskyLens". The TrialBot's name has an extra "e".
    public static final String HUSKYLENS_OBJECT = "HuskeyLens";        // Control Hub, I2C bus 1 (with the Pinpoint)
    // TODO(TrialBot): true once the HuskyLens is mounted and trained (docs/CAMERA_GUIDE.md).
    public static final boolean USE_OBJECT_HUSKYLENS = false;

    // ==================== TEMPLATE (template/ only, never on the robot) ====================
    public static final String MOTOR_TEMPLATE = "templateMotor";     // rename when you copy the template

    // ==================== EVERY DEVICE ====================
    // Test: Parts, Robot Check and Field Check 01 go through this list. When you add a
    // device above, ADD ITS NAME HERE TOO. Motors and servos are moved by Test: Parts.
    public static final String[] ALL_DEVICES = {
            MOTOR_DRIVE_LEFT_FRONT,
            MOTOR_DRIVE_RIGHT_FRONT,
            MOTOR_DRIVE_LEFT_BACK,
            MOTOR_DRIVE_RIGHT_BACK,
            PINPOINT,
            MOTOR_INTAKE,
            MOTOR_LAUNCHER_LEFT,
            MOTOR_LAUNCHER_RIGHT,
            SERVO_LIFT_LEFT,
            SERVO_LIFT_RIGHT,
            WEBCAM_HIVE,
            HUSKYLENS_OBJECT,
    };

    // The four drive motors, for Robot Check (it spins each one, one at a time).
    public static final String[] DRIVE_MOTORS = {
            MOTOR_DRIVE_LEFT_FRONT,
            MOTOR_DRIVE_RIGHT_FRONT,
            MOTOR_DRIVE_LEFT_BACK,
            MOTOR_DRIVE_RIGHT_BACK,
    };

    // Pairs that Test: Parts moves TOGETHER, as one entry. Moving one side alone can twist
    // the lift, or make one flywheel drag the other. A pair uses the _REVERSED values above,
    // so both sides turn the same way: if they fight, flip one side's _REVERSED value.
    public static final String[][] MOVE_TOGETHER = {
            {MOTOR_LAUNCHER_LEFT, MOTOR_LAUNCHER_RIGHT},
            {SERVO_LIFT_LEFT, SERVO_LIFT_RIGHT},
    };

    /** The _REVERSED value of a device in MOVE_TOGETHER (false for any other name). */
    public static boolean isReversed(String name) {
        if (name.equals(MOTOR_LAUNCHER_LEFT)) {
            return MOTOR_LAUNCHER_LEFT_REVERSED;
        }
        if (name.equals(MOTOR_LAUNCHER_RIGHT)) {
            return MOTOR_LAUNCHER_RIGHT_REVERSED;
        }
        if (name.equals(SERVO_LIFT_LEFT)) {
            return SERVO_LIFT_LEFT_REVERSED;
        }
        if (name.equals(SERVO_LIFT_RIGHT)) {
            return SERVO_LIFT_RIGHT_REVERSED;
        }
        return false;
    }

    /** A _REVERSED flag as a motor direction (pedro/Constants.java uses it for the drive motors). */
    public static DcMotorSimple.Direction direction(boolean reversed) {
        if (reversed) {
            return DcMotorSimple.Direction.REVERSE;
        } else {
            return DcMotorSimple.Direction.FORWARD;
        }
    }

    /** True for a camera whose USE_ switch is false: the checks skip it and show "off". */
    public static boolean isSwitchedOff(String name) {
        if (name.equals(WEBCAM_HIVE)) {
            return !USE_HIVE_WEBCAM;
        }
        if (name.equals(HUSKYLENS_OBJECT)) {
            return !USE_OBJECT_HUSKYLENS;
        }
        return false;
    }
}
