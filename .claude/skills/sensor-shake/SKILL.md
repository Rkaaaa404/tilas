---
name: sensor-shake
description: "Accelerometer shake detection for the dice duel: SensorManager registration and lifecycle, threshold and window tuning, false-positive rejection (walking, pocket, table taps), the tap-to-roll fallback, and the round trip where the server decides the roll. Use when building, tuning or debugging the shake-to-roll mechanic or any other accelerometer input."
---

# Shake to roll (accelerometer)

The player shakes the phone to roll dice in a duel. The shake is an **intent**, not a random number source: the app reports "rolled" and the **server returns the value** (`tilas` rule 1).

## Pipeline

```
SensorEvent (accelerometer) → magnitude → ShakeDetector (pure) → ShakeState → ViewModel → POST /roll → result → dice animation lands on server value
```

- **`ShakeDetector` is a pure Kotlin class** that takes `(timestampNanos, x, y, z)` and returns state transitions. No Android types, so it's fully unit-testable with recorded or synthetic samples (`tdd`).
- The Android shell (a lifecycle-aware listener) only registers the sensor and forwards values.

## Detection rule (starting values, tune on devices)

- Sensor: `Sensor.TYPE_LINEAR_ACCELERATION` when available (gravity already removed). Otherwise `TYPE_ACCELEROMETER` with a simple high-pass filter (`gravity = α·gravity + (1−α)·raw`, `linear = raw − gravity`, α ≈ 0.8).
- Magnitude `m = sqrt(x² + y² + z²)` in m/s².
- A **peak** is `m > threshold` (start at ≈ 12–15 m/s² linear, roughly 2.5 g raw), with at least 100 ms since the last counted peak (debounce).
- **Shake started:** ≥ 3 peaks within a 1 s sliding window.
- **Shake ended:** no peak for ≈ 400 ms after start. That moment sends the roll request. Cap the shake at ~3 s so it can't be held forever.
- **Intensity** (peak count or mean magnitude) may only change animation and sound. It is never sent as a roll modifier.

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
