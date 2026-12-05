# Handoff: speed, fog-lift moment, subtle motion

Branch: `feat/speed-foglift-motion` (from `main` at `1b33202`). **Not committed yet**: the work below is in the working tree. The approved plan's location is at the end of this file.

## Done (builds green, NOT yet run on a device)

`./gradlew assembleDebug assembleDemo testDebugUnitTest lintDebug assembleDebugAndroidTest` passes. Nothing has run on a phone yet, so treat every runtime claim as unverified.

- **A1 optimized Demo build + secret debug toggle**
  - `android/app/build.gradle.kts`: new `demo` build type (non-debuggable, R8, shrink, debug signing). `BuildConfig.DEMO` (true for debug/demo, false for release) and `BuildConfig.DEBUG_TOOLS_DEFAULT` (on in debug only). Added `profileinstaller`. New empty `android/app/proguard-rules.pro`.
  - Demo gates switched from `BuildConfig.DEBUG` to `BuildConfig.DEMO` in `MainActivity.kt` and `GameRepository.kt`.
  - `GameViewModel.debugTools` is stored in the `tilas-demo` SharedPreferences, and `toggleDebugTools()` flips it. `HomeScreen.DebugToggleTarget` is an invisible target at the top center: 3 taps within 600 ms toggle it, with a haptic and a "Mode debug aktif/nonaktif" chip. It hides the Teleport button and the shake readout in `StampDesk`.
  - Test: `OfflineJourneyTest.tripleTapAtTheTopHidesAndRestoresTheDebugTools`. The clean rule now also clears the prefs.
- **A2** `GameViewModel` loads `DemoContent` and builds the repository on `Dispatchers.Default`. `content` can be read once `state.loaded` is true. `TilasApp` reads `vm.content` only after the loading screen.
- **A3** `LandmarkIcons` cache (`ui/LandmarkSprites.kt`) is shared by the map pins and `PixelStandee`. `DioramaMap` prepares the style JSON, the mask and all 132 pin bitmaps off the main thread, then calls `addImages` once. `reportFullyDrawn()` fires when the style is ready.
- **A5** `GameState.capturedIds` is stored and `cardFor` is a map lookup. `position` is collected inside `HomeScreen` (it takes a `StateFlow`), so GPS fixes don't recompose the overlay screens.
- **B Fog-lift.** `HomeScreen` detects a kecamatan leaving the fog and passes `reveal` and `playReveal` (= map visible) to `DioramaMap`. The new `fog-lift`/`fog-lift-edge` layers hold the fog while the capture screen covers the map, then fade it over 1.3 s after the camera arrives. A "Kec. X terbuka · got/total" chip pops with a Confirm haptic. With reduce-motion, the fog clears instantly.
- **C Motion**
  - `Modifier.paperPress` (`ui/Paper.kt`) on `RoundPaperButton`, `PostalAction` and the tray cards.
  - Selected pin: spring pop, the unlock ring fades in, 3 pulses on a `selected-pulse` circle layer, and a CLOCK_TICK haptic on tap.
  - Per-route transitions (`routeTransition` in `MainActivity.kt`).
  - `TickingCount` animates the title counter.
  - M5 (trim the capture-screen loops) was not needed: each capture stage auto-advances after 1.9–2.6 s, so those loops already end. Left unchanged on purpose.
  - Dropped from the plan: a pop when a pin's icon changes look. The fog-lift and the selection pop cover that moment.

## Left to do (in order)

- [x] **1. Docs** (done: ADR-0005, tilas rule 5, GLOSSARY, CLAUDE.md, BLUEPRINT) (in Indonesian, like the other ADRs). Default model: Hydrogen.
  - `docs/adr/0005-optimized-demo-build.md`, amending ADR-0001:
    - the Demo is the `debug` and `demo` build types;
    - `release` (live) never includes Teleport or local dice;
    - the debug toggle exists only where `BuildConfig.DEMO` is true;
    - debug tools are on by default in `debug` and hidden in `demo`.
  - Update rule 5 in `.claude/skills/tilas/SKILL.md` to match.
  - `GLOSSARY.md`: add "Mode debug".
  - `CLAUDE.md` Commands: add `assembleDemo`. Install the demo APK from `android/app/build/outputs/apk/demo/`.
  - `docs/BLUEPRINT.md`: one status line.
- [ ] **2. Device pass (USER MUST PLUG IN THEIR PHONE: ask first, never use an emulator).**
  - Baseline: the `main` debug APK is already built in the worktree `C:\Users\Rayka\AppData\Local\Temp\claude\s\180071762497\scratchpad\base` (`android/app/build/outputs/apk/debug/app-debug.apk`). If the scratchpad was cleared, rebuild it with `git worktree add <dir> main`.
  - For each APK (main debug, new debug, new demo): uninstall, install, 3 cold starts of `adb shell am start -W -n id.tilas.demo/.MainActivity` (TotalTime), TTFD from logcat `Fully drawn`, and `adb shell dumpsys gfxinfo id.tilas.demo reset`, then a fixed script (pan the map, open a sheet, Album, scroll the grid), then `dumpsys gfxinfo` jank %.
  - Run `bash scripts/device_acceptance.sh` on the debug build.
  - On the **demo** APK, run the full journey by hand to catch R8 breakage: secret triple tap → Teleport, envelope 2D and the AR switch, dialogue, camera + OCR, shake ×3, capture, watch the fog lift, Album, note. Repeat the fog lift with animations turned off.
  - If R8 breaks something, add the narrowest keep rule to `proguard-rules.pro` (escalate to Neon if it's unclear).
  - Record everything in `docs/test-results.md` with the phone model named.
- [ ] **3. Ask the user to commit** the branch (no AI trailers), then open a PR.
- [ ] **4. A4 offline tiles (separate branch and PR).** Model: Neon.
  - Build Surabaya vector tiles in the OpenMapTiles schema: Geofabrik Jawa Timur → tilemaker (OMT config), bbox from `content/maps/surabaya-mask.geojson`/regions, z10–15, then convert to PMTiles. Add a script under `scripts/`.
  - Point `content/maps/tilas-postal.json` at a `pmtiles://` source. If asset URLs don't work in MapLibre Android 13.7.1, copy the file to `filesDir` on first run.
  - Change the "OpenFreeMap" credit in the `DioramaMap` attribution chip.
  - Verify with airplane mode on the phone, and record the APK size change.

## Approved plan (copy)

Source: `C:\Users\Rayka\.claude\plans\sparkling-bouncing-swan-of-56dcddde-8e38-4214-b294-d6fde2bd82e0.md`. Read it for the reasoning behind each item; the checklist above is the current state.
