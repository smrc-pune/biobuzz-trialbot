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

    private final Servo liftLeft;
    private final Servo liftRight;
    // What we were asked to do. update() looks the positions up in FeederConfig EVERY loop,
    // so a position changed in the Dashboard is used at once.
    private boolean feeding = false;
    private boolean moved = false;           // false until the first feed() or hold()
    private double positionLeft = -1;        // what we sent; kept so the log never reads hardware
    private double positionRight = -1;

    public Feeder(HardwareMap hardwareMap) {
        super("feeder");
        liftLeft = hardwareMap.get(Servo.class, HardwareNames.SERVO_LIFT_LEFT);
        if (HardwareNames.SERVO_LIFT_LEFT_REVERSED) {
            liftLeft.setDirection(Servo.Direction.REVERSE);
        } else {
            liftLeft.setDirection(Servo.Direction.FORWARD);
        }
        liftRight = hardwareMap.get(Servo.class, HardwareNames.SERVO_LIFT_RIGHT);
        if (HardwareNames.SERVO_LIFT_RIGHT_REVERSED) {
            liftRight.setDirection(Servo.Direction.REVERSE);
        } else {
            liftRight.setDirection(Servo.Direction.FORWARD);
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

    public double getPositionLeft() {
        return positionLeft;
    }

    public double getPositionRight() {
        return positionRight;
    }

    /** Look up the positions for what we were asked to do in FeederConfig, and send them. */
    private void applyPositions() {
        if (!moved) {
            return;   // not asked yet: keep still
        }
        if (feeding) {
            setPositions(FeederConfig.UP_POSITION_LEFT, FeederConfig.UP_POSITION_RIGHT);
        } else {
            setPositions(FeederConfig.DOWN_POSITION_LEFT, FeederConfig.DOWN_POSITION_RIGHT);
        }
    }

    private void setPositions(double newLeft, double newRight) {
        if (isFaulted()) {
            return;
        }
        if (newLeft == positionLeft && newRight == positionRight) {
            return;   // a servo command is a hub write: only send changes
        }
        String where = "down";
        if (feeding) {
            where = "up";
        }
        MatchLogger.event("FEEDER", String.format("lift %s (%.2f / %.2f)", where, newLeft, newRight));
        positionLeft = newLeft;
        positionRight = newRight;
        liftLeft.setPosition(positionLeft);
        liftRight.setPosition(positionRight);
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
                + String.format("  (left %.2f, right %.2f)", positionLeft, positionRight));
    }

    @Override
    protected void addLogValues() {
        MatchLogger.value("feeder_position_left", positionLeft);
        MatchLogger.value("feeder_position_right", positionRight);
    }

    @Override
    protected boolean isTelemetryOn() {
        return TelemetryConfig.FEEDER;
    }
}
