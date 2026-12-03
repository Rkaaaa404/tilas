---
name: sensor-shake
description: "Accelerometer shake detection for the Tera Cap (STAMP) roll: SensorManager registration and lifecycle, threshold and window tuning, false-positive rejection (walking, pocket, table taps), the tap-to-roll fallback, and the round trip where the server decides the roll. Use when building, tuning or debugging the shake-to-roll mechanic or any other accelerometer input."
---

# Shake to roll (accelerometer — Tera Cap / `STAMP`)

The player shakes the phone during `Phase.STAMP` (Tera Cap) to part the *Halimun* mist and roll the stamp rarity die. The shake is an **intent**, not a random number source: the app reports "rolled" and the **server returns the value** (`tilas` rule 1; debug offline Demo exception in `docs/adr/0001-debug-demo-and-live-boundary.md`).

## Pipeline

```
SensorEvent (accelerometer) → magnitude → ShakeDetector (pure) → one armed trigger → ViewModel → rollStamp / POST /encounter/roll → result → stamp rarity & haptic stamp
```

- **`ShakeDetector` is a pure Kotlin class** (`android/app/src/main/java/id/tilas/demo/ShakeDetector.kt`) that takes `(x, y, z, timeMs)` and returns `true` once when a valid shake completes. No Android types, so it's fully unit-testable with synthetic samples (`SensorRulesTest.kt`).
- The Android shell (`DeviceSensors.kt`) only registers the sensor while `Phase.STAMP` is armed and forwards values.

## Detection rule (implemented in `ShakeDetector.kt`, tune on physical devices)

- Sensor: `Sensor.TYPE_LINEAR_ACCELERATION` when available (`linearSensor = true`, gravity already removed). Otherwise `Sensor.TYPE_ACCELEROMETER` with a high-pass gravity filter (`gravity = 0.8f * gravity + 0.2f * raw`, `linear = raw - gravity`).
- Magnitude `m = sqrt(x² + y² + z²)` in m/s².
- **Peak & valley hysteresis:** a peak counts when `m >= 14.0` m/s², and the detector re-arms for the next peak only after dipping into a valley of `m < 7.0` m/s².
- **Three separate shakes:** a shake is a burst with a peak `>= 14 m/s²`. Continuous shaking stays one burst; the next shake only counts after the phone has been calm (`< 7 m/s²`) for `250 ms`. `sample()` returns the new count (1..3) or 0. The third shake disarms the detector (`armed = false`). Taps on "Lempar dadu" add to the same counter; each count buzzes harder (amplitude 90/160/255).
- **Intensity** (`peakCount` or magnitude) only drives UI feedback/animation. It is never sent as a roll modifier.

## False positives to reject

- **Walking/running:** rhythmic peaks around 1.5–2.5 Hz with lower magnitude. The count-in-window plus threshold usually rejects it. Only arm the detector while the "Kocok dadu!" prompt is on screen.
- **Phone in pocket or bag:** only arm while the screen is on and the duel screen is resumed.
- **Single bump or table tap:** one peak never triggers. That's why ≥ 3 peaks are required.

## Lifecycle and battery

- Register in `onResume`/`STARTED` and unregister in `onPause`/`STOPPED`, or use a `DisposableEffect` tied to the duel screen. **Never leave the listener registered in the background.**
- Use `SensorManager.SENSOR_DELAY_GAME`. Faster rates waste battery without improving detection.
- No permission is needed for the accelerometer. If the step counter is ever added, it needs `ACTIVITY_RECOGNITION` (`android-permissions-security`).

## Fallback and accessibility

- A visible **"Ketuk untuk melempar"** (tap to roll) button always exists. It sends the same intent.
- If the device has no accelerometer (`getDefaultSensor` returns null), show only the button.
- Haptic feedback on landing (`game-feel`). Respect the system setting that disables haptics.

## Network round trip

- On "shake ended": disable input, show a rolling animation that loops until the server responds, then ease the dice to the **server's value**.
- Timeout or error: keep the rolling state, retry once, then show a retry button. Never invent a local value.
- Make the request idempotent (a client-generated roll id) so a retry can't produce two rolls.

## Tests and verification

- Unit tests on `ShakeDetector` with synthetic sequences: a clean shake triggers once, walking doesn't trigger, a single spike doesn't trigger, a long shake ends at the cap.
- On device: tune the threshold on every team phone and record the final values and the device names in the ticket. Check that putting the phone on a table or walking with it never rolls.
