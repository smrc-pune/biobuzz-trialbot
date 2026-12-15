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
 * TODO(TrialBot): tune LAUNCH_RPM with "Test: Launch Sequence" from the launch spot.
 *
 * THE TRIALBOT HAS TWO FLYWHEELS ("LShooter" and "RShooter"). Both get the same speed and the
 * same PIDF numbers below, and "RPM" is the average of the two (mechanisms/Launcher.java).
 *
 * WHAT IS TUNED (2026-12-15, with "Test: Flywheel Speed"): the PIDF, IDLE_RPM and SPIN_UP_TIMEOUT_MS.
 * The launch speed and the launch timing are not tuned yet.
 *   - LAUNCH_RPM 4500 comes from the old TrialBot code. It had NO fixed launch speed: the
 *     driver changed it in steps of 60 RPM, from 0 up to 4500. So 4500 is the TOP of that
 *     range, not a tuned speed. If the balls fly too far, lower it.
 *   - MIN_FEED_RPM is 300 below it (4200). Not 100 below: "up to speed" already means within
 *     SPEED_TOLERANCE_RPM (100) of LAUNCH_RPM, so the lift would drop at every small dip.
 *   - 28 ticks per turn for both shooter motors, the same as the old code.
 *   - PIDF 30 / 0 / 0 / 13, TUNED. F 13 from "Tuning: Flywheel PIDF" (top speed about 5200-5500 RPM).
 *     P from "Test: Flywheel Speed": P 10 took 3.4 s from stopped, P 20 2.8 s, P 30 2.7 s and
 *     steady, P 40 no faster and a little wobbly. I is 0: any I made it overshoot to about
 *     4700-5000 and stay too fast, or made it slower (docs/PIDF_TUNING.md).
 *   - From stopped, both motors are at full power for most of the climb, so about 2.7 s is the
 *     fastest they can do, whatever the PIDF. And the battery drops to about 9.5 V while they
 *     speed up. So IDLE_RPM keeps them at 3500 after the first launch (about 1 s back up to
 *     LAUNCH_RPM), and SPIN_UP_TIMEOUT_MS is 3500, so the first launch from stopped has time.
 *
 * Live edits in FTC Dashboard are LOST when the app restarts; type good values back in here.
 */
@Config
public class LauncherConfig {
    // ---- The flywheel motors (both use the same numbers) ----
    public static double TICKS_PER_REV = 28;      // encoder ticks per flywheel turn (bare motor: 28; old TrialBot code: 28)
    public static double SPEED_P = 30;            // velocity control (PIDF) inside each motor controller. Tuned, see above
    public static double SPEED_I = 0;             // keep 0: I made the flywheels overshoot and stay too fast
    public static double SPEED_D = 0;
    public static double SPEED_F = 13;            // from "Tuning: Flywheel PIDF"
    public static double IDLE_RPM = 3500;         // speed between launches (0 = stopped). Used after the first launch,
                                                  // so the next one is ready in about 1 s, not 2.7 s
    public static double SPEED_TOLERANCE_RPM = 100;   // "up to speed" when the average is this close to the target

    // ---- The launch speed (see above) ----
    public static double LAUNCH_RPM = 4500;           // the ONE launch speed, tuned from our launch spot (old code's top speed)
    public static double MIN_FEED_RPM = 4200;         // the lift is up only while the flywheels are at least this fast.
                                                      // Change it with LAUNCH_RPM: about 300 below it

    // ---- Launching (LaunchStateMachine) ----
    public static double SPIN_UP_TIMEOUT_MS = 3500;   // give up if the flywheels are not up to speed by then
                                                      // (TrialBot: about 2.7 s from stopped, more on a low battery)
                                                      // (at the start, and each time they slow while feeding)
    public static double FEED_TOTAL_MS = 2000;        // the lift is up this long in total: enough to empty
                                                      // a full hopper (4 balls). TODO(TrialBot): time it on the robot
    public static double TIP_PAUSE_MS = 1500;         // after "HIVE tipped", wait this long before the next feed

    // ---- Aiming (gamepad 1 right bumper) ----
    public static double AIM_OFFSET_DEG = 0;          // 0 = the launcher shoots out of the robot's front; 180 = out the back
}
