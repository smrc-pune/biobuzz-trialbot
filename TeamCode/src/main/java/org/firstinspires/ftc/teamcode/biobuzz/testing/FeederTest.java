package org.firstinspires.ftc.teamcode.biobuzz.testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.BatteryMonitor;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.DashboardTelemetry;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.GamepadInput;
import org.firstinspires.ftc.teamcode.biobuzz.helpers.MatchLogger;
import org.firstinspires.ftc.teamcode.biobuzz.mechanisms.Feeder;

/**
 * STUDENTS: you will change this file.
 *
 * FeederTest.java  -  test the FEEDER by itself.                               ROLE: OpMode (test)
 *
 * CONTROLS (gamepad 1):   A (hold) = lift UP (feed)    let go = lift DOWN (hold)
 * WHAT TO WATCH: nothing moves until the first press. Both lift servos go up together
 * while A is held and down when you let go. If one side moves the wrong way, flip
 * SERVO_LIFT_LEFT_REVERSED or SERVO_LIFT_RIGHT_REVERSED in HardwareNames. Try the
 * FeederConfig positions live in the Dashboard (start with small changes: a servo pushed
 * into a hard stop gets hot), then type good values into FeederConfig.java.
 * The flywheels are NOT running here: to watch balls fly, use "Test: Launch Sequence".
 */
@TeleOp(name = "TrialBot Test: Feeder", group = "Tests")
public class FeederTest extends OpMode {

    private Telemetry t;
    private GamepadInput pad;
    private BatteryMonitor battery;
    private Feeder feeder;

    @Override
    public void init() {
        t = DashboardTelemetry.create(telemetry);
        pad = new GamepadInput(gamepad1);
        battery = new BatteryMonitor(hardwareMap);
        feeder = new Feeder(hardwareMap);   // ONLY the feeder; nothing moves
    }

    @Override
    public void start() {
        MatchLogger.start("FeederTest", battery.getVoltage());
    }

    @Override
    public void loop() {
        boolean feed = pad.isAHeld();
        boolean pressedOnce = feed || feeder.isFeeding() || feeder.getPositionLeft() >= 0;

        if (feed) {
            feeder.feed();
        } else if (pressedOnce) {
            feeder.hold();   // only after the first press: nothing moves before that
        }
        feeder.runUpdate();

        t.addLine("A (hold) = lift UP (feed)   let go = lift DOWN (hold)");
        t.addData("isFeeding()", feeder.isFeeding());
        t.addData("Positions (left / right)", String.format("%.2f / %.2f",
                feeder.getPositionLeft(), feeder.getPositionRight()));
        t.addData("isFaulted()", feeder.isFaulted());
        feeder.addTelemetry(t);
        t.update();
    }

    @Override
    public void stop() {
        feeder.runStop();
        MatchLogger.stop("");
    }
}
