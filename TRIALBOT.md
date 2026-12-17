# TrialBot – read this first

This repository is the **BioBuzz code running on our TrialBot**. It started as an exact
copy of [smrc-pune/biobuzz](https://github.com/smrc-pune/biobuzz) `v0.3.5` (2026-12-13). The
design, the framework, the guides and the test OpModes are all BioBuzz's. Only the
TrialBot's own values (device names, directions, drive tuning, mechanism numbers) are
different.

We keep two repositories because only one robot will stay: in a few days one of them is
dropped, and its repository is archived. Until then, changes that both robots need are
brought across from BioBuzz (see "Bringing in BioBuzz changes" below).

```
  smrc-pune/biobuzz              smrc-pune/biobuzz-trialbot (this one)
  ------------------             ----------------------------------
  the framework, the guides  --> the same code, plus the TrialBot's own values
  framework fixes start HERE     git merge biobuzz/master brings them in
```

## What is different from BioBuzz

| What | Where | Now |
| --- | --- | --- |
| OpMode names | every `@TeleOp` / `@Autonomous` in `biobuzz/` | **Every name starts with `TrialBot`**, so the Driver Station shows which robot's code is installed: TrialBot TeleOp and TrialBot Auto (group **TrialBot**), TrialBot Test: Parts, TrialBot Robot Check, TrialBot Field Check 01, ... The guides give the test names without the prefix. File and class names stay the same. A new OpMode gets the prefix too. Pedro's tuning OpModes are the Quickstart's and keep their names |
| Device names, hubs, ports, directions | `biobuzz/configurations/HardwareNames.java` | The TrialBot's, from its configuration `DemoBotConfig` (2026-12-13): 4 drive motors, `IntakeMotor`, 2 shooter motors, 2 lift servos, Pinpoint, `Arducam` webcam, `HuskeyLens`. Directions from the old code: **TODO(TrialBot):** check with Test: Parts |
| Pedro drive tuning | `pedro/Constants.java` | The TrialBot's numbers from the old code (pod offsets −124 / −56 mm, strafe pod reversed, Foresight numbers); `powerThreshold` set to Pedro's default 0.01 (the old code had 0.3), tuned before the 2026-12-07 tuner fixes. **TODO(TrialBot):** check with the Tests, re-run the Pinpoint offsets step |
| Mechanism numbers (speeds, times, positions) | `biobuzz/configurations/*Config.java` | `FeederConfig`: the lift positions from the old code (down 0.0, up 0.5). `LauncherConfig`: `LAUNCH_RPM` 4500, the top of the old code's speed range (it had no fixed launch speed), `MIN_FEED_RPM` 4200 (300 below, so the lift does not drop at every small dip). PIDF **30 / 0 / 0 / 13**, tuned on 2026-12-15 (any I made it overshoot and stay too fast). `IDLE_RPM` **3500** (from stopped, spin-up takes about 2.7 s at full power, whatever the PIDF; from 3500 about 1 s) and `SPIN_UP_TIMEOUT_MS` **3500**. The battery drops to about 9.5 V while both motors speed up from stopped. **TODO(TrialBot):** tune the launch speed from the launch spot; the rest of the launch timing is still the BioBuzz robot's |
| Mechanisms | `biobuzz/mechanisms/` | The TrialBot's: `Intake` is one roller motor (no side wheels); `Feeder` is the **lift** (two servos: up pushes the balls into the flywheels, down holds them); `Launcher` drives **two** flywheel motors at the same speed. The launch sequence (`LaunchStateMachine`) is BioBuzz's, unchanged |
| Tests | `testing/PartsTest.java`, `LauncherTest.java`, `LaunchTest.java` (and the guides that name them) | **Test: Parts** moves the two flywheels, and the two lift servos, as one pair each, always together, with their `_REVERSED` values (`HardwareNames.MOVE_TOGETHER`): one side alone could twist the lift. **Test: Launcher** is renamed **Test: Flywheel Speed**, **Test: Launch** is renamed **Test: Launch Sequence** (file and class names unchanged). Test: Launch Sequence says why the lift is down, and how fast each flywheel got when a launch never raised it. These are changes to BioBuzz files: expect merge conflicts there |
| Flywheel PIDF tuning | `testing/FlywheelPidfTuning.java`, `docs/PIDF_TUNING.md` (and the guides that name them) | **Copied** from BioBuzz `v0.3.8` (2026-12-14), not merged: the rest of `v0.3.6`–`v0.3.8` is not here yet. **Tuning: Flywheel PIDF** runs **both** shooter motors at full power, shows each side's top speed, and works out the PIDF numbers from the **slower** side (both motors get the same numbers); a CHECK line when the sides differ by more than 5%. It also times each side from stopped to `LAUNCH_RPM` at full power (the fastest any PIDF can spin up; a CHECK line if longer than `SPIN_UP_TIMEOUT_MS`), shows the battery before, lowest and highest, and suggests I = 0 and REV's P only as a start (the TrialBot needed P 30, not 1.3). Its log is `trialbot_pidf_tuning.csv` (a column for each side; a file with older columns is renamed `..._old_<date>.csv`). The guide uses the TrialBot test names and starting numbers. The next `git merge biobuzz/master` will conflict on these two files: keep the TrialBot versions |
| Front page, this file | `.github/README.md`, `TRIALBOT.md` | TrialBot's own |

Everything else is the same as BioBuzz and should stay that way. The guides in
`biobuzz/docs/` still say "BioBuzz" for the code itself (the `biobuzz` folder is the
framework's name). Sections that describe the BioBuzz robot's history (the Requirements
change log, `DESIGN-REVIEW.md` section 14, the Releases table) are kept as they are.

The old student TrialBot code (built on Pedro's `ivy` library) is not used. It is kept
under the git tag `archive/student-code`, if anyone wants to look at it:
[the whole archive](https://github.com/smrc-pune/biobuzz-trialbot/tree/archive/student-code), or
[its robot code](https://github.com/smrc-pune/biobuzz-trialbot/tree/archive/student-code/trialbot/mechanisms)
(`TrialBotConstants.java` has the old names, directions and Pedro numbers). To read one file in a clone:
`git show archive/student-code:trialbot/mechanisms/TrialBotConstants.java`.

## Rules while both repositories exist

1. **Change only the TrialBot files above** in this repository. Then BioBuzz changes merge
   in without trouble.
2. **A fix to the framework starts in `biobuzz`** (anything in the table's "same" part:
   Robot, Drive, helpers, tests, guides, Gradle, Pedro, the SDK). Then bring it here with a
   merge. Never copy a file across by hand.
3. **Pedro Quickstart and SDK updates are merged into `biobuzz` only.** They reach this
   repository with the next merge.
4. **Students work through pull requests** on this repository, as on BioBuzz.

## Bringing in BioBuzz changes

Once, on each laptop (a fresh clone does not have it):

```
git remote add biobuzz https://github.com/smrc-pune/biobuzz.git
```

Each time BioBuzz has something the TrialBot needs (usually after a BioBuzz release):

```
git checkout main
git pull
git fetch biobuzz
git merge biobuzz/master
```

Then build, check it on the TrialBot, and push. If git reports a **conflict**, it is in one
of the TrialBot files above, where both sides changed the same lines. Keep the
**TrialBot's values** (names, numbers) and take **BioBuzz's structure** (new lines,
renamed methods). Ask a mentor if unsure.

## Deploying: the right code on the right robot

Both repositories build the same app, so deploying from the wrong one silently replaces
the other robot's code.

- The two Control Hubs have different Wi-Fi names, and each robot is labelled.
- Before **Run**, check that the Android Studio window title says `biobuzz-trialbot`.
- After deploying, every OpMode on the Driver Station must start with **TrialBot**. If it
  lists BioBuzz TeleOp or a test without the prefix, the BioBuzz code is on this robot.

## Next steps

1. **Device names and directions:** done (`HardwareNames.java`, directions from the old
   TrialBot code). Run **TrialBot Robot Check** and **TrialBot Test: Parts** with the
   wheels off the floor, and fix any direction there.
2. **Drive tuning:** `pedro/Constants.java` has the TrialBot's numbers from the old code.
   Check them with the kit's Stage 5 Tests from our
   [Pedro tuning kit](https://github.com/smrc-pune/pedropathing/tree/main/pedro-tuning-kit)
   (and `docs/TUNING.md`). Re-run the Pinpoint offsets step: the tuners here are the fixed
   ones from BioBuzz `v0.3.5`, which measure the pod offsets by spinning the robot.
   `powerThreshold` is Pedro's default 0.01 (the old code's 0.3 was tuned with), so
   check the paths drive as well as before.
3. **Mechanisms:** written for the TrialBot's hardware. Check each one on the robot:
   **Test: Intake**, **Test: Feeder** (the lift positions), **Test: Flywheel Speed** (both
   flywheels reach the speed), then **Test: Launch Sequence**. Watch that the lift going down and up
   between balls works (`LaunchStateMachine`); then tune `LauncherConfig`.
4. Carry on with `docs/NEW_ROBOT_CHECKLIST.md` to match-ready.

Until steps 1 and 2 are done, drive only with the wheels off the floor or with space
around the robot: the directions and drive numbers have not been checked on it yet.

## Releases

TrialBot releases are tagged `trialbot-vX.Y`, so they never clash with BioBuzz's `vX.Y` tags.
Each row says which BioBuzz version it is built on.

| Tag | Date | Built on | What changed |
| --- | --- | --- | --- |
| `trialbot-v0.1` | 2026-12-13 | BioBuzz `v0.3.5` | First TrialBot version. Every OpMode name starts with "TrialBot". `HardwareNames` from the TrialBot's configuration `DemoBotConfig`, directions from the old code. Mechanisms for its hardware: a roller intake, the lift as the feeder (two servos), two flywheels. Pedro numbers from the old code, `powerThreshold` 0.01. Not run on the robot yet |
| `trialbot-v0.2` | 2026-12-13 | BioBuzz `v0.3.5` | `LauncherConfig`: `LAUNCH_RPM` 4500 and `MIN_FEED_RPM` 4400 (4500 is the top of the old code's speed range, not a tuned speed); its comments now describe the two flywheels; PIDF and timing still BioBuzz's. Left/right names: the side always comes last (`flywheelLeft`, `MOTOR_LAUNCHER_LEFT`, `liftLeft`, `FeederConfig.UP_POSITION_LEFT`, log `launcher_rpm_left`, ...). Test: Parts moves the flywheels and the lift servos as pairs. Test: Launcher is now **Test: Flywheel Speed**, Test: Launch is now **Test: Launch Sequence**, which says why the lift stays down. Not fully run on the robot yet |

## When one robot is dropped

- **The BioBuzz robot stays:** this repository is archived on GitHub (Settings → Archive).
  Anything worth keeping is redone in `biobuzz` first.
- **The TrialBot stays:** its own values (the table above) are brought into `biobuzz` and
  released there as a normal version, so the history, releases and guides stay in one
  place. Then this repository is archived.
