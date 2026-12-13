package org.firstinspires.ftc.teamcode.biobuzz.configurations;

import com.acmerobotics.dashboard.config.Config;

/**
 * STUDENTS: you will change this file.
 *
 * LauncherConfig.java  -  numbers for the flywheels and for launching.         ROLE: config
 * Used by mechanisms/Launcher.java and statemachines/LaunchStateMachine.java.
 *
 * THE LAUNCH SPEED: ONE speed (LAUNCH_RPM) for every launch. Tune it with the robot on our
 * LAUNCH SPOT (FieldConfig.LAUNCH_SPOT), because that is where Auto and the driver's A button
 * launch from. From other spots the balls land short or long. One speed serves both POLLEN
 * and NECTAR, because the robot does not know which ball is next.
 * A speed that changes with the distance to the CELL is a future improvement (docs/LLD.md, section 14).
 * TODO(TrialBot): tune LAUNCH_RPM with "Test: Launch" from the launch spot.
 *
 * THE TRIALBOT HAS TWO FLYWHEELS ("LShooter" and "RShooter"). Both get the same speed and the
 * same PIDF numbers below, and "RPM" is the average of the two (mechanisms/Launcher.java).
 *
 * STARTING NUMBERS: these are still the BioBuzz robot's (one bare motor, 96 mm wheel):
 * 2680 RPM, feed above 2570 RPM, PIDF 40 / 0 / 0 / 12.5. They are only a starting point.
 * What the old TrialBot code tells us:
 *   - 28 ticks per turn for both shooter motors (the same as here).
 *   - It had NO fixed launch speed: the driver changed it in steps of 60 RPM, up to 4500 RPM.
 *   - It did NOT set its own PIDF (that line was switched off), so the motors used the
 *     SDK's built-in numbers.
 * So nothing here has been tuned on the TrialBot yet.
 *
 * Live edits in FTC Dashboard are LOST when the app restarts; type good values back in here.
 */
@Config
public class LauncherConfig {
    // ---- The flywheel motors (both use the same numbers) ----
    public static double TICKS_PER_REV = 28;      // encoder ticks per flywheel turn (bare motor: 28; old TrialBot code: 28)
    public static double SPEED_P = 40;            // velocity control (PIDF) inside each motor controller. TODO(TrialBot): tune
    public static double SPEED_I = 0;
    public static double SPEED_D = 0;
    public static double SPEED_F = 12.5;
    public static double IDLE_RPM = 0;            // speed between launches (0 = stopped)
    public static double SPEED_TOLERANCE_RPM = 100;   // "up to speed" when the average is this close to the target

    // ---- The launch speed (see above) ----
    public static double LAUNCH_RPM = 2680;           // the ONE launch speed, tuned from our launch spot
    public static double MIN_FEED_RPM = 2570;         // the lift is up only while the flywheels are at least this fast.
                                                      // Change it with LAUNCH_RPM: about 100 below it

    // ---- Launching (LaunchStateMachine) ----
    public static double SPIN_UP_TIMEOUT_MS = 2500;   // give up if the flywheels are not up to speed by then
                                                      // (at the start, and each time they slow while feeding)
    public static double FEED_TOTAL_MS = 2000;        // the lift is up this long in total: enough to empty
                                                      // a full hopper (4 balls). TODO(TrialBot): time it on the robot
    public static double TIP_PAUSE_MS = 1500;         // after "HIVE tipped", wait this long before the next feed

    // ---- Aiming (gamepad 1 right bumper) ----
    public static double AIM_OFFSET_DEG = 0;          // 0 = the launcher shoots out of the robot's front; 180 = out the back
}
