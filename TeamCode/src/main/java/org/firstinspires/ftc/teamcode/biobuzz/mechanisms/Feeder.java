package org.firstinspires.ftc.teamcode.biobuzz.mechanisms;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.biobuzz.configurations.FeederConfig;
import org.firstinspires.ftc.teamcode.biobuzz.configurations.HardwareNames;
import org.firstinspires.ftc.teamcode.biobuzz.configurations.TelemetryConfig;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.MatchLogger;

/**
 * STUDENTS: you will change this file.
 *
 * Feeder.java  -  the LIFT that pushes balls from the hopper into the flywheels.  ROLE: mechanism
 * PATTERN: Adapter + Template Method.
 *
 * THE HARDWARE (TrialBot): two plain servos, "LeftLiftServo" and "RightLiftServo", that
 * move together. UP pushes the balls into the flywheels; DOWN keeps them in the hopper.
 *
 *   feed()      lift UP: balls go into the flywheels
 *   hold()      lift DOWN: balls stay in the hopper (the safe state)
 * WHEN to feed is not decided here: LaunchStateMachine feeds only while the flywheels are
 * fast enough, and for how long (LauncherConfig.FEED_TOTAL_MS).
 *
 * The positions are in FeederConfig (change them live in the Dashboard, then type the good
 * ones back in). Nothing moves at INIT: the servos first move at the first feed() or hold().
 *
 * TRACING A BUG: one side moves the wrong way -> flip SERVO_LIFT_LEFT_REVERSED or
 * SERVO_LIFT_RIGHT_REVERSED in HardwareNames. Not high enough, or pushing into a hard
 * stop -> FeederConfig, with "Test: Feeder".
 */
public class Feeder extends Mechanism {

    private final Servo leftLift;
    private final Servo rightLift;
    // What we were asked to do. update() looks the positions up in FeederConfig EVERY loop,
    // so a position changed in the Dashboard is used at once.
    private boolean feeding = false;
    private boolean moved = false;           // false until the first feed() or hold()
    private double leftPosition = -1;        // what we sent; kept so the log never reads hardware
    private double rightPosition = -1;

    public Feeder(HardwareMap hardwareMap) {
        super("feeder");
        leftLift = hardwareMap.get(Servo.class, HardwareNames.SERVO_LIFT_LEFT);
        if (HardwareNames.SERVO_LIFT_LEFT_REVERSED) {
            leftLift.setDirection(Servo.Direction.REVERSE);
        } else {
            leftLift.setDirection(Servo.Direction.FORWARD);
        }
        rightLift = hardwareMap.get(Servo.class, HardwareNames.SERVO_LIFT_RIGHT);
        if (HardwareNames.SERVO_LIFT_RIGHT_REVERSED) {
            rightLift.setDirection(Servo.Direction.REVERSE);
        } else {
            rightLift.setDirection(Servo.Direction.FORWARD);
        }
        // Nothing moves here: robots must stay still during INIT (rule G304.H).
    }

    // ---- What the feeder can do ----
    public void feed() {
        feeding = true;
        moved = true;
        applyPositions();
    }

    public void hold() {
        feeding = false;
        moved = true;
        applyPositions();
    }

    // ---- What you can ask it ----
    public boolean isFeeding() {
        return feeding;
    }

    public double getLeftPosition() {
        return leftPosition;
    }

    public double getRightPosition() {
        return rightPosition;
    }

    /** Look up the positions for what we were asked to do in FeederConfig, and send them. */
    private void applyPositions() {
        if (!moved) {
            return;   // not asked yet: keep still
        }
        if (feeding) {
            setPositions(FeederConfig.LEFT_UP_POSITION, FeederConfig.RIGHT_UP_POSITION);
        } else {
            setPositions(FeederConfig.LEFT_DOWN_POSITION, FeederConfig.RIGHT_DOWN_POSITION);
        }
    }

    private void setPositions(double newLeft, double newRight) {
        if (isFaulted()) {
            return;
        }
        if (newLeft == leftPosition && newRight == rightPosition) {
            return;   // a servo command is a hub write: only send changes
        }
        String where = "down";
        if (feeding) {
            where = "up";
        }
        MatchLogger.event("FEEDER", String.format("lift %s (%.2f / %.2f)", where, newLeft, newRight));
        leftPosition = newLeft;
        rightPosition = newRight;
        leftLift.setPosition(leftPosition);
        rightLift.setPosition(rightPosition);
    }

    // ---- Filled in for Mechanism ----
    @Override
    protected void update() {
        applyPositions();   // a position changed in the Dashboard is used at once
    }

    @Override
    protected void stop() {
        // The safe state is DOWN: the balls stay in the hopper. Only sent if the lift has
        // moved, so a stop before anything happened does not move it.
        if (moved) {
            hold();
        }
    }

    @Override
    protected void addDetails(Telemetry t) {
        String what = "DOWN (holding)";
        if (feeding) {
            what = "UP (feeding)";
        }
        if (!moved) {
            what = "not moved yet";
        }
        t.addData("Feeder", "lift " + what
                + String.format("  (left %.2f, right %.2f)", leftPosition, rightPosition));
    }

    @Override
    protected void addLogValues() {
        MatchLogger.value("feeder_left_position", leftPosition);
        MatchLogger.value("feeder_right_position", rightPosition);
    }

    @Override
    protected boolean isTelemetryOn() {
        return TelemetryConfig.FEEDER;
    }
}
