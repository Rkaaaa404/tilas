# Tilas: guide for agy (and any non-Claude agent)

This project's full agent guide is [CLAUDE.md](CLAUDE.md). **Read it first; everything in it applies to you.** Its skills live in `.claude/skills/<name>/SKILL.md`. agy does not load them automatically, so open the SKILL.md files named below yourself before working in their area:
- `tilas` always: its fixed rules beat everything else (server decides live outcomes, no secrets in the APK, Demo boundary, cultural guardrails).
- `ponytail` always: the smallest complete change.
- `tilas-principles` when finishing (prove it works) or debugging (root causes).
- `android-dev` + `compose` for any Kotlin/Compose work. Other skills by area, as routed in CLAUDE.md.

Also follow `D:\main\Documents\AGENTS.md`: no Documents-wide git repository, and keep nested repos intact.

## Current work queue

The live handoff is [docs/agents/handoff-speed-foglift.md](docs/agents/handoff-speed-foglift.md): what is done, what is left, and in what order. Update its checklist as you finish items.

## Model routing (agy)

| Use | Model id | When |
|---|---|---|
| Daily driver | `gemini-4-hydrogen-medium` | Scoped edits, docs, tests, boilerplate, reading code. Default for everything. |
| Escalation | `gemini-4-neon-high` | Hydrogen failed the same task twice, or the task is cross-file design, a tricky bug, R8/proguard breakage, MapLibre/Compose lifecycle or concurrency. |
| Orchestrator | `gemini-pro-orchestrator-neon` | Running the whole queue: plans with Neon, executes with Hydrogen (global `orchestrator` setting). |
| Last resort | `claude-sonnet-5-5-high` (via agy, Google quota) | Neon failed too. Say so in the handoff. |

When you escalate, note in the handoff which model failed and why, so the next attempt starts from it.

## Environment (this Windows machine)

- In Git Bash, set the SDK before Gradle: `export ANDROID_HOME="$LOCALAPPDATA/Android/Sdk"`, then from `android/`: `./gradlew assembleDebug assembleDemo testDebugUnitTest lintDebug assembleDebugAndroidTest`.
- adb is at `$LOCALAPPDATA/Android/Sdk/platform-tools/adb.exe` (not on PATH).
- **Never start an emulator.** Anything that needs a device (instrumented tests, `scripts/device_acceptance.sh`, performance numbers, AR/camera/GPS/shake checks) waits for the user's physical phone. Stop and ask the user to plug it in, saying exactly what you will run on it.
- Cloudflare: `cf.cmd` or Wrangler; a bare `cf` is Cloud Foundry.

## Git

- Work on the current feature branch. Commit or push only when the user asks.
- Commit messages: concise and imperative. **No `Co-Authored-By`, `Signed-off-by` or any AI attribution trailers**, in commits or PR descriptions.
- Do not commit secrets, `local.properties` or build outputs.

## Definition of done

The `tilas` rules hold, pure logic has tests, and device behaviour is verified on the named phone and recorded in `docs/test-results.md`. If you could not verify something on a device, say so plainly in the handoff. Never mark it passed.
