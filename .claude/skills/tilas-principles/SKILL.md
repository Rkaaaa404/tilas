---
name: tilas-principles
description: "Engineering principles for this project, merged from pstack's principle skills. Apply when finishing a task (prove it works), debugging (fix root causes), wiring validation or adapters (boundary discipline), or weighing feature scope against polish (experience first)."
user-invocable: false
---

# Tilas engineering principles

Four principles, condensed from pstack (Lauren Tan, MIT; see `../SOURCES.md`). Scope and size of changes are governed by `ponytail`. Domain vocabulary and ADRs are governed by `domain-modeling`. This file covers what neither of those does.

## 1. Prove it works

Verify against the real artifact, not a proxy. "It compiles", a green build, or your own summary is not proof.

- Run the feature on a device or emulator and read the actual value: the Logcat line, the stored Room row, the server response, the screenshot.
- Before reporting success, read the real state and the exit code. Truncated output (`| tail -1`) proves nothing.
- A failing check proves something only when the failure is the disagreement you predicted. Quote the assertion's diff, not the assertion.
- Script the check when you can. A rerunnable script beats a one-time look.
- **Project specifics:** AR, sensors and GPS can't be proven in a JVM test. Say which device produced the evidence. Emulators give breadth; shake feel, AR tracking and GPS drift need real hardware.

## 2. Fix root causes

Fix the fault, not the place where it surfaced.

- Reproduce first (`diagnosing-bugs` Phase 1), then ask "why" until the answer is a wrong decision in the code.
- Ask whether the state that triggered the symptom is legitimate. If it is, handle it where the code broke. If it should never exist, a guard there hides the bug, so find what produced it. Retries, swallowed exceptions, clamped values and `?: return` are the usual ways to hide a bug.
- Fix the pattern, not the instance: find every place with the same fault.
- If the deciding fact took a deep dig, propose the cheap, always-on signal (a log tag, an assertion) that would have shown it at first look.

## 3. Boundary discipline

Validate where data crosses a boundary. Trust types inside.

- **Boundaries in this project:** location fixes and sensor events (noisy hardware), OSM/backend JSON (HTTP DTOs), AI service output (structured JSON that may be malformed), camera frames, user input.
- Parse raw data into domain types at the boundary (DTO → domain model in the repository). Keep transport and framework types out of the domain layer.
- Game rules (dice resolution, geofence distance, point-type mapping, encounter outcome) are **pure Kotlin functions** with no Android dependencies. The ViewModel, the sensor listener and the AR node are thin shells around them.
- Two tests. Is this data crossing a boundary right now? If not, the validation is redundant. Can this be a pure function the shell just calls? If yes, extract it.

## 4. Experience first

When implementation convenience conflicts with the player's experience, choose the experience. Keep within `ponytail` scope: polish what exists rather than adding features.

- Ship fewer, polished features. A tight walk → arrive → observe → Tera Cap → capture loop beats ten rough systems.
- Every feature, option and screen must serve the core loop or get out of the way.
- Get the feel right: dice-roll feedback, capture moment, sprite sharpness, haptics (`game-feel`).
- The next engineer is a user too. A teammate taking over a ticket should understand the code in one read.
