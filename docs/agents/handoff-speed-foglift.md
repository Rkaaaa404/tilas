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


## 2026-12-05 · B: local soundtrack and intro (validated debug slice)

- [x] Fetch + fast-forward pull `origin/main`: already at `91dc155`; local animation edits preserved.
- [x] Keep the existing pixel postal art; extend HowToPlay with a Burung Pos letter intro, observation illustration, optional three-tap cap practice, back/skip, scroll and saved page.
- [x] One lifecycle-owned ThemeMusic player, sound setting, audio focus, pause outside RESUMED and during envelope/camera. Two shapes considered: screen-owned players versus app-owned player; app-owned avoids overlapping copies across guide/map/settings.
- [x] User-supplied MP3 copied to ignored `android/app/src/debug/assets/local-audio/theme.mp3`. Optional local debug asset only; absent asset is silent. Not included in Git, demo or release builds. No redistribution permission is recorded for this recording.
- [x] Backend: 41 passed.
- [x] Android assembleDebug + assembleDebugAndroidTest + lintDebug successful; 66 unit tests passed (0 failures/errors), lint 0 errors / 45 warnings.
- [x] Physical M2101K6G / Android 13: full suite OK (44 tests), including intro practice + recreation and card-flight. Runtime screenshots inspected. Audio dumps show started foreground, paused on Home, no player when Suara off, new started player after Suara on. APK installed without manual data clearing; suite resets Demo fixtures as authorized. Evidence: docs/evidence-playability/theme-intro-phone/. Subjective listening/mix, interruption by phone calls, and outdoor sensors remain unverified.
- [ ] Commit/push only on explicit request.


## 2026-12-05 - B: cinematic tutorial follow-up (pre-sync evidence)

- [x] Fetch/pull origin/main again: already up to date; prior local work preserved.
- [x] Chosen shape: evolve HowToPlay into a full-screen staged rehearsal. Alternative: a separate cutscene route before the old modal (rejected because skip/back/seen state would have two owners).
- [x] Postal courtyard backdrop, Burung Pos arrival, fog reveal, landmark selection, observation target, three animated practice stamps, dialogue panel. Practice stays outside Room, GPS and camera. Back/skip, scroll, saved stage and reduced motion retained.
- [x] Per user's follow-up, supplied track moved to shared content/audio/theme.mp3 with source/hash README. Supersedes the prior local-only choice. Playback tests do not establish license clearance.
- [x] Pre-sync build/unit/lint passed. Tutorial regression passed on M2101K6G; full suite 42/44, two ExploreTray tests reported no Compose hierarchy after the ADB/screen wake issue. Isolated ExploreTray rerun OK (2 tests); full clean rerun not yet established. Evidence: cinematic-instrumentation.txt and tray-recheck.txt. Do not label that full run passed.
- [ ] Commit/push only when explicitly requested (root AGENTS.md).


## 2026-12-06 - B: sync main 829e8c8 and integrate music/tutorial

- [x] Saved local changes in named stash before fast-forward pull (91dc155 -> 829e8c8). Applied stash; one docs/test-results.md conflict resolved by retaining both chronological logs. Stash retained as backup; no unresolved index entries.
- [x] Reviewed PRs #10/#11: reference sprites, map pin sizing/radius, postcard clean photo and foil, new stamp renderer, Album motifs/silhouettes, AR toggle and overlay hit handling.
- [x] Preserved teammate implementations. Tutorial now receives DemoContent and uses the same Tugu Pahlawan sprite and PostalStamp renderer as the game, replacing the old generic practice icon.
- [x] Shared soundtrack remains content/audio/theme.mp3 with provenance; no ignored local file dependency.
- [x] Backend regression: 41 passed, 2 deprecation warnings.
- [x] Combined assembleDebug/assembleDebugAndroidTest/testDebugUnitTest/lintDebug passed: 76 unit tests, lint 0 errors / 47 warnings.
- [x] User reconnected M2101K6G / Android 13. Combined APK installed; full suite OK (44 tests), 147.034s, screen verified awake/unlocked. New sprite and stamp practice screenshots inspected. Theme playback started foreground / paused background. Evidence: docs/evidence-playability/main-829e8c8/. Outdoor sensors and optimized demo remain unchecked.
- [ ] No commit/push without explicit request.


## 2026-12-07 - B: publish music and refine the playable tutorial

- [x] User explicitly authorized commit/push/merge. Fetched and fast-forwarded Rayka's README revision `4dae336`; music/tutorial PR #12 merged to main as `bd2b79c` after both GitHub checks passed.
- [x] Fetch/pull again before this follow-up: no newer main commits. Keep current pixel/postal palette, sprites, motifs and postcard renderer.
- [x] Album region cards and landmark cells reuse paperPress; opened postcards reuse paperEntrance. No new art dependencies.
- [x] Fix two observed failures: explicitly enter Dispatchers.Main.immediate for MapLibre setup after off-thread asset preparation; cancel the shake tilt when a roll arrives so it cannot cancel the landing callback. Added roll-during-shake regression in LetterMotionTest.
- [x] Tutorial: clearer target instructions, labelled SURABAYA board, real ObserveShake sensor during the dice practice only, shared tap/shake counter and haptic pulses, DiceStage landing, visible tap fallback, repeat practice. Fixed example roll 4 is explicitly labelled rehearsal; no encounter, GPS, camera or Album writes.
- [x] Keep supplied soundtrack unchanged per current request; provenance now also listed in art/credits.csv. Free-license replacement remains a team decision, not completed.
- [x] Device script temporarily extends screen timeout and restores it with an EXIT trap; bash syntax checked. This prevents sleeping mid-suite but does not prove every launch-related flake is fixed.
- [ ] Rayka: run the final 45-test instrumented suite on a physical unlocked phone, then manually try 3 separate shakes, mixed tap/shake, Getaran off/on, retry, background/resume, Back/skip and large text. User explicitly chose build/PR now and device validation with Rayka.
- [ ] Previous M2101K6G timeout was temporarily changed from 60000 to 600000 ms; restore attempt failed after USB disconnect. Restore with `adb shell settings put system screen_off_timeout 60000` when it reconnects.
- [ ] Optimized Demo, outdoor GPS/AR/camera and subjective vibration/audio remain unverified for this revision. Do not mark the final device pass complete.

- [x] Final tutorial host checks: debug APK + test APK assembled, 76 unit tests passed, lint 0 errors / 47 warnings; backend 41 passed. `git diff --check` and device script `bash -n` passed. Fetch/pull before publishing: main still bd2b79c.
