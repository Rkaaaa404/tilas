# Tilas: agent guide

Mobile Programming final project: **Tilas · Kantor Pos Halimun**, a location-based Android adventure game (Kotlin + Jetpack Compose + MapLibre OSM + ARCore/SceneView) with GPS, camera (on-device verification + watermarked postcards) and accelerometer gameplay, a text-only AI narrator and pixel-art AR sprites.
- **Production Blueprint (SSOT):** [docs/BLUEPRINT.md](docs/BLUEPRINT.md)
- **Domain Glossary (SSOT):** [GLOSSARY.md](GLOSSARY.md)
- **Data & API Contract (SSOT):** [docs/data-contract.md](docs/data-contract.md)
- **Academic Proposals:** [idea-id.md](idea-id.md) / [idea-en.md](idea-en.md) (kept in sync)

**Always load the `tilas` skill**: its rules override generic skill advice.

This folder is its own project inside `D:\main\Documents`. Follow `D:\main\Documents\AGENTS.md` (no Documents-wide git, keep nested repos intact).

## Skill routing by phase

Project skills live in `.claude/skills/` (provenance and local changes: `.claude/skills/SOURCES.md`).

| Phase | Use | What it does here |
|---|---|---|
| **Discover** | `grilling` + `domain-modeling` (use together) | Interview the team about a feature. `domain-modeling` writes `GLOSSARY.md` and ADRs in `docs/adr/` as decisions settle. |
| **Design** | `game-docs` | GDD and feature notes in `docs/design/`, starting from the proposal. |
| | `architect` | Two sketches of types and modules, pick one, before non-trivial code. |
| | `impeccable` | Visual direction and critique for non-game screens (reads `PRODUCT.md`). |
| | `game-ui-ux`, `game-feel`, `rpg`, `dialogue-systems` | Game HUD, juice, stats/dice/loot numbers, AI-narrator dialogue flow. |
| **Spike** | `prototype-fast` | Throwaway answer to one question (shake threshold, sprite scale). Lives in `prototypes/`. |
| **Plan** | `to-tickets` | Tracer-bullet tickets in `docs/tickets/` (see `docs/agents/issue-tracker.md`). |
| **Build** | `android-dev` (always) + `compose`, `kotlin-coroutines`, `kotlin-flows`, `android-data-layer`, `android-retrofit`, `camerax`, `android-permissions-security` | Android implementation. |
| | `ar-pixel-sprites`, `sensor-shake` | Project-specific AR rendering and shake input. |
| | `create-game-assets` | Sprite sheets, palette, manifests; validate with its scripts. |
| | `tdd` + `testing-setup` | Test-first for pure game logic; Android test tooling. |
| | `ponytail` (always on) + `tilas-principles` | Smallest complete change; prove it works, fix root causes, boundary discipline, experience first. |
| **Review** | `ponytail-review` | The project's code review (correct → safe → load → tested → fast → lean). |
| | `opengame-playability` | OpenGame-inspired asset wiring, runtime visual checks, and complete Demo/restart acceptance; local adaptation for Android. |
| | `impeccable` (`critique`, `audit`, `polish`) | UI quality pass on device screenshots. |
| | `compose` (`references/performance.md`) | Jank and recomposition problems. |
| **Debug** | `diagnosing-bugs` + `android-debugging` | Feedback loop first; Logcat, ANR, profiler. |
| **Handoff** | `handoff` | Hand a session to a teammate or a fresh agent. |

## Precedence (when skills disagree)

1. `tilas` rules beat everything else (server decides outcomes, no secrets in the APK, cultural guardrails).
2. `ponytail` beats `architect` and the gamedev skills on scope: sketch and build only what the current ticket needs.
3. `tdd` applies to pure domain logic (dice resolver, geofence math, OSM/hero mapping, shake detector). `prototype-fast` spikes are exempt. AR, camera and GPS behaviour is verified on a real device (`tilas-principles` §1), not with mocks.
4. `game-ui-ux` owns the encounter view and HUD. `impeccable` owns non-game screens and final polish. Material 3 applies to non-game screens; the pixel-art brief in `PRODUCT.md` wins on look.
5. `ponytail-review` is the default review. Claude Code's built-in `/code-review` and `/simplify` are hidden from the model here and stay available only when typed (optional second pass).
6. Overlapping global skills are switched off for this folder in `.claude/settings.json` (`skillOverrides`): `karpathy-guidelines` (→ `ponytail` + `tilas-principles`), `design-dna` (→ `impeccable`), and the web/video skills (Vercel, Next.js, Tailwind, Remotion, bang-motion) that don't apply to a native Android app. Your global setup is unchanged; other folders still see them.

## Engine-skill mapping

The gamedev skills mention engine skills that aren't installed. Map them like this:

| Mentioned | Use here |
|---|---|
| `godot-*`, `unity-*`, `phaser-*`, `pixijs-*`, `threejs-*`, `roblox-*` | `android-dev` + `compose` (UI), `ar-pixel-sprites` (3D scene) |
| `save-systems` | `android-data-layer` (Room) |
| `input-systems` | `sensor-shake` (shake), Compose input (taps) |
| `camera-systems`, `shader-programming` | `ar-pixel-sprites` (the AR camera is the phone; effects are material parameters) |
| `performance-optimization` | `compose` (performance reference), `android-debugging` (profiler) |
| `level-design` | `tilas` (point placement on real places) |
| `audio-design` | not installed; add it back when sound work starts |
| `game-jam`, `steam-publish`, `itch-publish`, `roguelike`, `visual-novel`, `game-ai`, `router` | not used |

## Agent skills

### Issue tracker

Local markdown tickets under `docs/tickets/`. See `docs/agents/issue-tracker.md`.

### Domain docs

Single-context: `GLOSSARY.md` and `docs/adr/` at this folder's root, created lazily. See `docs/agents/domain.md`.

## Commands

Android app code now lives in `android/` (single module for the current milestone). From that directory use `./gradlew assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest` (Windows: `.\gradlew.bat`), and `./gradlew connectedDebugAndroidTest` with an emulator/device. Install `app/build/outputs/apk/debug/app-debug.apk` using `adb install -r`.

Current user-directed scope and the debug-only offline exception are recorded in `docs/adr/0001-debug-demo-and-live-boundary.md`. See `README.md`, `docs/BLUEPRINT.md`, and `docs/test-results.md` for actual verification; field GPS/shake/AR claims still require a named physical device.
