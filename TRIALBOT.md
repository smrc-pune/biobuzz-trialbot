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
| Pedro drive tuning | `pedro/Constants.java` | **TODO(TrialBot):** still the BioBuzz robot's numbers |
| Mechanism numbers (speeds, times) | `biobuzz/configurations/*Config.java` | **TODO(TrialBot):** still the BioBuzz robot's |
| Mechanisms | `biobuzz/mechanisms/`, `biobuzz/subsystems/` | **TODO(TrialBot):** the BioBuzz intake, feeder and launcher. A mechanism the TrialBot has and BioBuzz does not (for example a lift) is added with `docs/HOW_TO_ADD_A_MECHANISM.md` |
| Front page, this file | `.github/README.md`, `TRIALBOT.md` | TrialBot's own |

Everything else is the same as BioBuzz and should stay that way. The guides in
`biobuzz/docs/` still say "BioBuzz" for the code itself (the `biobuzz` folder is the
framework's name). Sections that describe the BioBuzz robot's history (the Requirements
change log, `DESIGN-REVIEW.md` section 14, the Releases table) are kept as they are.

The old student TrialBot code (built on Pedro's `ivy` library) is not used. It is kept
under the git tag `archive/student-code`, if anyone wants to look at it.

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

1. **Device names:** done (`HardwareNames.java`). Run **TrialBot Robot Check** and
   **TrialBot Test: Parts** with the wheels off the floor, and fix any direction there.
   TrialBot TeleOp and Auto still stop at INIT: the BioBuzz intake and feeder ask for
   servos the TrialBot does not have, until step 3.
2. **Drive tuning:** tune Pedro with our
   [Pedro tuning kit](https://github.com/smrc-pune/pedropathing/tree/main/pedro-tuning-kit)
   and `docs/TUNING.md`. The Quickstart tuners here are the fixed ones from BioBuzz `v0.3.5`:
   the Pinpoint tuner can measure the pod offsets by spinning the robot itself.
3. **Mechanisms:** match `mechanisms/`, `subsystems/` and their `*Config` numbers to the
   TrialBot's hardware; add any mechanism BioBuzz does not have.
4. Carry on with `docs/NEW_ROBOT_CHECKLIST.md` to match-ready.

Until steps 1 and 2 are done, **do not run a driving OpMode on the TrialBot**: the names
and drive numbers belong to another robot.

## When one robot is dropped

- **The BioBuzz robot stays:** this repository is archived on GitHub (Settings → Archive).
  Anything worth keeping is redone in `biobuzz` first.
- **The TrialBot stays:** its own values (the table above) are brought into `biobuzz` and
  released there as a normal version, so the history, releases and guides stay in one
  place. Then this repository is archived.
