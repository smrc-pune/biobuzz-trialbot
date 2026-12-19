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

public class Constants {
    
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }

    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("LFMotor");
        c.frontRightName.set("RFMotor");
        c.backLeftName.set("LBMotor");
        c.backRightName.set("RBMotor");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("PinPointOdometry");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        //c.xPodOffset.set(1.7953793082650253);
        //c.yPodOffset.set(-2.4478693083515317);
        c.xPodOffset.set(-79.0);
        c.yPodOffset.set(-60.0);

        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.MM);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.2858606831841796);
                Controller secondaryTranslationalForward = Controller.proportional(0.1056178840984224);
                Controller primaryTranslationalLateral = Controller.proportional(0.3021915309932019);
                Controller secondaryTranslationalLateral = Controller.proportional(0.11165169599556594);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.01696029022051267));
                c.brake.set(Controller.proportionalFeedforward(0.014416246687435769));

                c.headingFeedback.set(Controller.proportional(4.794722151663976));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.043185487021001126, 0.004730925531533097));

                c.linearBrakeCoefficients.set(Matrix.diag(0.07538804237501169, 0.05038175203982213));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0012430455982867532, 0.0015222630584108587));

                c.maxAchievableForwardVelocity.set(59.71063588201791);
                c.maxAchievableStrafeVelocity.set(49.9375863161672);
                c.naturalForwardDeceleration.set(41.02231841354821);
                c.naturalStrafeDeceleration.set(66.75275805080854);
            }
    );

}
   /* public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.246843745948409);
                Controller secondaryTranslationalForward = Controller.proportional(0.09120216834156904);
                Controller primaryTranslationalLateral = Controller.proportional(0.2514755155890083);
                Controller secondaryTranslationalLateral = Controller.proportional(0.09291348346060634);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.01592178628263511));
                c.brake.set(Controller.proportionalFeedforward(0.013533518340239843));

                c.headingFeedback.set(Controller.proportional(3.481383556314111));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.04540940409207787, 0.004879653344409384));

                c.linearBrakeCoefficients.set(Matrix.diag(0.11354384973789206, 0.05553762882848864));
                c.quadraticBrakeCoefficients.set(Matrix.diag(2.844600915594684E-4, 0.001388029225621096));

                c.maxAchievableForwardVelocity.set(62.72531024437933);
                c.maxAchievableStrafeVelocity.set(56.09486673391251);
                c.naturalForwardDeceleration.set(28.572963573956415);
                c.naturalStrafeDeceleration.set(55.66981967496384);
            }
    );


}


   public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.2674894233809769);
                Controller secondaryTranslationalForward = Controller.proportional(0.0988301944902418);
                Controller primaryTranslationalLateral = Controller.proportional(0.2667749816899886);
                Controller secondaryTranslationalLateral = Controller.proportional(0.09856622737565518);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.017660376795057466));
                c.brake.set(Controller.proportionalFeedforward(0.015011320275798845));

                c.headingFeedback.set(Controller.proportional(4.074570153479166));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.04388030579977466, 0.005036882476880158));

                c.linearBrakeCoefficients.set(Matrix.diag(0.07554582953203207, 0.0671076765050262));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0014337770447393108, 0.0010932851019918562));

                c.maxAchievableForwardVelocity.set(61.62700861106988);
                c.maxAchievableStrafeVelocity.set(49.781446100625864);
                c.naturalForwardDeceleration.set(30.865857363199012);
                c.naturalStrafeDeceleration.set(58.028393320166025);
            }
    );


}








/
    */
