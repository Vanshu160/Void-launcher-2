# Benchmark protocol

This protocol defines how Void Launcher's performance is measured. It contains no results yet. A result is only recorded
after a run that follows this protocol, and each row in the results table is filled from a logged run, never estimated.

## Fixed conditions

Every run in a comparison must use the same values for all of these:

| Condition | Value to record |
|---|---|
| Device | Model, Android version, RAM, thermal state at start |
| Minecraft | Exact version (e.g. 1.21.4) and the Java runtime version |
| Renderer | NG-GL4ES, GL4ES, or another; the renderer setting and build fingerprint |
| Resolution scale | Setting value (e.g. 100%, 75%, 50%) |
| Touch settings | Sensitivity, touchpad mode, gestures on or off, cursor on or off |
| World | Name, seed, and the exact spawn position |
| Render distance | Chunks |
| Simulation distance | Chunks |
| Resource packs | Names and versions, or none |
| Mods | Loader, version, and each mod's version, or none (vanilla) |
| Test route | Written list of actions, identical in every run (see below) |
| Duration | Seconds of the measured window, after a warm-up |
| Charging | Plugged in or not; battery percentage at start |

A change to any condition starts a new baseline. Results from different conditions are not compared.

## Test route

A fixed route is walked and looked around the same way every run. Write it down before the first run, for example:
spawn, walk 30 blocks north, turn 360 degrees over 10 seconds, walk back. The route is recorded as a list of timed actions
so it can be repeated.

## Warm-up and measured window

1. Start the game and wait until the world has loaded.
2. Warm-up: 60 seconds on the route, not recorded.
3. Measured window: 180 seconds on the route, recorded.
4. Each configuration is run 3 times. Runs are separated by at least 5 minutes of cooling with the screen off.

## Metrics

| Metric | How it is captured |
|---|---|
| Average FPS | Frame count divided by the measured window. Logcat or the in-game debug overlay (F3). |
| 1% low FPS | The average of the slowest 1% of frame times, from the frame times log. |
| Frame times | `adb shell dumpsys gfxinfo <package> framestats` or a frame time log. |
| RAM | `adb shell dumpsys meminfo <package>` at the start and end of the window. |
| CPU utilization | `adb shell top -H -p <pid>` sampled every second during the window. |
| GPU utilization | Device-specific tools only. Record "not measured" where none is available. |
| Thermal behaviour | `adb shell cat /sys/class/thermal/thermal_zone*/temp` and the battery temperature, sampled each minute. |
| Touch latency | Not measured yet. See the note below. |

Every number in a results table must cite the log file it came from.

## Results table (empty)

| Run | Date | Config | Avg FPS | 1% low | RAM (MB) | CPU % | Peak temp | Log file |
|---|---|---|---|---|---|---|---|---|
| — | — | — | not run | not run | not run | not run | not run | — |

## Before and after

Every optimisation is measured before and after, under the same fixed conditions. The change is recorded with its commit
hash. If the after figure is not better, the change is not claimed as an improvement.

## Notes

- Peak FPS is not used as the headline number. The 1% lows and frame times matter more for play.
- Rust does not make the game faster by itself. Any Rust code must show a measured gain in this table to be kept.
- Touch latency needs a timestamped input log on the device. It is not measured in this version.
