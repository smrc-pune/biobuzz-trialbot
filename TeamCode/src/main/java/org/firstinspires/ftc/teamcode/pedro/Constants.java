package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.biobuzz.configurations.HardwareNames;

// Device names and drive motor directions come from biobuzz/configurations/HardwareNames.java,
// so each is written in one place (Requirements: "Constants.java reads device names from
// HardwareNames"). Change them there, never here. The tuned numbers below stay here.
// TrialBot: the numbers below are the TrialBot's, copied on 2026-12-13 from the old TrialBot
// code (git tag archive/student-code, trialbot/mechanisms/TrialBotConstants.java). They were
// tuned with the Quickstart tuners before the 2026-12-07 tuner fixes (UPSTREAM.md).
public class Constants {
    public static Follower create(HardwareMap h) {
        return new Follower(
            new PinpointLocalizer(h, localizerConfig),
            new Mecanum(h, drivetrainConfig),
            new Foresight(foresightConfig)
        );
    }
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set(HardwareNames.MOTOR_DRIVE_LEFT_FRONT);
        c.frontRightName.set(HardwareNames.MOTOR_DRIVE_RIGHT_FRONT);
        c.backLeftName.set(HardwareNames.MOTOR_DRIVE_LEFT_BACK);
        c.backRightName.set(HardwareNames.MOTOR_DRIVE_RIGHT_BACK);
        c.frontLeftDirection.set(HardwareNames.direction(HardwareNames.MOTOR_DRIVE_LEFT_FRONT_REVERSED));
        c.frontRightDirection.set(HardwareNames.direction(HardwareNames.MOTOR_DRIVE_RIGHT_FRONT_REVERSED));
        c.backLeftDirection.set(HardwareNames.direction(HardwareNames.MOTOR_DRIVE_LEFT_BACK_REVERSED));
        c.backRightDirection.set(HardwareNames.direction(HardwareNames.MOTOR_DRIVE_RIGHT_BACK_REVERSED));
        // From the old TrialBot code. A motor power is only re-sent when it changes by at least
        // this much (Pedro's default is 0.01). TODO(TrialBot): 0.3 is coarse; try the default.
        c.powerThreshold.set(0.3);
    });
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set(HardwareNames.PINPOINT);
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.MM);   // the TrialBot's pod offsets are in millimetres
        c.xPodOffset.set(-124.00);
        c.yPodOffset.set(-56.00);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(c -> {
        Controller primaryTranslationalForward = Controller.proportional(0.3337948140459428);
        Controller secondaryTranslationalForward = Controller.proportional(0.12332826462827799);
        Controller primaryTranslationalLateral = Controller.proportional(0.4602368411608494);
        Controller secondaryTranslationalLateral = Controller.proportional(0.17004521505404704);

        c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
        c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

        c.coast.set(Controller.proportionalFeedforward(0.01578921947621806));
        c.brake.set(Controller.proportionalFeedforward(0.013420836554785352));

        c.headingFeedback.set(Controller.proportional(3.560757681436778));
        c.headingBrakeCoefficients.set(Vector2D.cartesian(0.04733517648256952, 0.010077483658310588));

        c.linearBrakeCoefficients.set(Matrix.diag(0.09679560460225536, 0.01620660307098713));
        c.quadraticBrakeCoefficients.set(Matrix.diag(0.0023906559535445838, -5.788744824356805E-5));

        c.maxAchievableForwardVelocity.set(54.45150060882374);
        c.maxAchievableStrafeVelocity.set(46.741885332505845);
        c.naturalForwardDeceleration.set(22.28800474022436);
        c.naturalStrafeDeceleration.set(28.179704113900208);
    });
}
