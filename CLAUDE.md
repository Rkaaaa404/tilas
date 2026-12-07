# Tilas: agent guide

Tilas · Kantor Pos Halimun is the final project for the Mobile Programming course. It is a location-based Android map explorer built with Kotlin, Jetpack Compose, and MapLibre:
- Surabaya is fogged per kecamatan.
- The player walks to real landmarks, talks with the Burung Pos or a Penjaga in VN dialogue, observes one detail, shakes the phone for Tera Cap, and captures the landmark as a postcard.

**Running now (Demo: `debug` and the optimized `demo` build, ADR-0005):**
- The map, fog, and 44 landmarks.
- GPS `ArrivalGate` plus a Teleport button in the secret debug mode (triple tap at the top centre of the map).
- An envelope scene that opens in 2D with an opt-in AR switch (SceneView 2.3.3), a shutter with a delete/save review, VN dialogue, camera observation with on-device checks (sketch fallback, photo cropped to the preview), a three-shake die (`ShakeDetector` + `ShakeHaptics`), capture, and the Pokédex-style Album (kecamatan list → #01–#44 grid), all on Room v4 (cards carry an optional player note).
- A local FastAPI backend.
- Tanya Penjaga: free questions in the VN dialogue, answered by Gemini with Google Search through the Cloudflare Worker in `worker/` (ADR-0007). The key lives only in the Worker secret.

**Postponed (M3, ticket 14/16):** the Shared Archive (planned as a Cloudflare Worker, separate from `worker/` today).

**Not yet built:** live mode (an HTTP client to the backend) and surveyed points.

Single sources of truth (read before changing their area):
- [docs/BLUEPRINT.md](docs/BLUEPRINT.md): scope, the 6-phase flow, team split, and milestone status.
- [GLOSSARY.md](GLOSSARY.md): terms and code identifiers.
- [docs/data-contract.md](docs/data-contract.md): content JSON, Room, and HTTP.
- [docs/adr/](docs/adr/): decisions. ADR-0001 is the Demo boundary (amended by ADR-0005, the optimized `demo` build); ADR-0003 is the landmark catalog; ADR-0004 is the pixel art direction.
- [docs/test-results.md](docs/test-results.md): what was actually verified, and on which device.

**Always load the `tilas` skill.** Its rules override generic skill advice.

This folder is its own project inside `D:\main\Documents`. Follow `D:\main\Documents\AGENTS.md` (do not create a Documents-wide git repository; keep nested repos intact).

## Skill routing

Project skills live in `.claude/skills/`. Provenance is in `.claude/skills/SOURCES.md`.

| Phase | Use |
|---|---|
| Discover | `grilling` + `domain-modeling` (writes `GLOSSARY.md` and ADRs) |
| Design | `architect` (two sketches before non-trivial code); `impeccable` for non-game screens; `game-ui-ux`, `game-feel`, `dialogue-systems` for the HUD, juice, and VN flow |
| Plan | `to-tickets` (user-typed only) → `docs/tickets/` |
| Build | `android-dev` (always) plus `compose`, `kotlin-coroutines`, `kotlin-flows`, `android-data-layer`, `android-retrofit`, `camerax`, `android-permissions-security`; `ar-pixel-sprites`, `sensor-shake`; `create-game-assets` for art |
| Test | `tdd` for pure logic; `testing-setup` for Android tooling |
| Always | `ponytail` (smallest complete change) + `tilas-principles` (prove it works, root causes, boundaries) |
| Review | `ponytail-review` |
| Debug | `diagnosing-bugs` + `android-debugging` |
| Handoff | `handoff` (user-typed only) |

When a gamedev skill names an engine skill that isn't installed (Godot, Unity, …), use `android-dev` + `compose` for UI and `ar-pixel-sprites` for the 3D scene.

## Precedence

1. `tilas` rules beat everything else: the server decides live outcomes, no secrets go in the APK, and the cultural guardrails apply.
2. `ponytail` beats `architect` and the gamedev skills on scope.
3. `tdd` covers pure domain logic (dice, geofence math, photo checks, shake detector). Verify AR, camera, and GPS on a named physical device, not with mocks.
4. `game-ui-ux` owns the HUD and capture screens. `impeccable` owns non-game screens and final polish. On look, the pixel-art brief in `PRODUCT.md` wins.
5. Built-in `/code-review` and `/simplify` stay user-typed only. Overlapping global skills (web, video, `karpathy-guidelines`, `design-dna`) are switched off here in `.claude/settings.json`.

## Tickets and domain docs

- Tickets are local markdown files under `docs/tickets/`; see `docs/agents/issue-tracker.md`.
- `GLOSSARY.md` and `docs/adr/` are the domain docs; see `docs/agents/domain.md`.

## Commands

From `android/`:

```
./gradlew assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest
```

The optimized Demo APK is `./gradlew assembleDemo` (`app/build/outputs/apk/demo/`). On Windows, use `.\gradlew.bat`; in Git Bash set `ANDROID_HOME="$LOCALAPPDATA/Android/Sdk"` first. Never use an emulator: device checks wait for the physical phone. Instrumented tests on a connected device run with `bash scripts/device_acceptance.sh` from the repo root.

- Backend tests: `py -m pytest -c backend/pytest.ini backend/tests -q`.
- Cloudflare: use `cf.cmd` or Wrangler. A bare `cf` here is Cloud Foundry.
