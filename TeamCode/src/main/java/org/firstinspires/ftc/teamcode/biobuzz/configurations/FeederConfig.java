package org.firstinspires.ftc.teamcode.biobuzz.configurations;

import com.acmerobotics.dashboard.config.Config;

/**
 * STUDENTS: you will change this file.
 *
 * FeederConfig.java  -  numbers for the feeder (mechanisms/Feeder.java).       ROLE: config
 *
 * The feeder is the TrialBot's LIFT: two plain servos, so these are POSITIONS (0.0 to 1.0),
 * not powers. The starting numbers come from the old TrialBot code (down 0.0, up 0.5).
 * TODO(TrialBot): check them with "Test: Feeder": UP must push the balls into the flywheels,
 * and neither position may push a servo into a hard stop. Then type good values in here.
 * How LONG it feeds, and how fast the flywheels must be, are in LauncherConfig.
 *
 * Live edits in FTC Dashboard are LOST when the app restarts; type good values back in here.
 */
@Config
public class FeederConfig {
    public static double DOWN_POSITION_LEFT = 0.0;    // lift down: balls stay in the hopper
    public static double DOWN_POSITION_RIGHT = 0.0;
    public static double UP_POSITION_LEFT = 0.5;      // lift up: balls go into the flywheels
    public static double UP_POSITION_RIGHT = 0.5;
}
