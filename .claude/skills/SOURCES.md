# Skill sources and local changes

All third-party skills were copied as plain files (no installer run), read before copying, and pinned to the commit below. Licenses: MIT or Apache-2.0. Each upstream license applies to its files, and Apache-2.0 files carry the change notes below as required. Codex-only `agents/openai.yaml` files were not copied.

| Skill | Upstream | Commit | License | Local changes |
|---|---|---|---|---|
| `grilling` | [mattpocock/skills](https://github.com/mattpocock/skills) `skills/productivity/grilling` | `d6539114` | MIT | none |
| `domain-modeling` | mattpocock/skills `skills/engineering/domain-modeling` | `d6539114` | MIT | none |
| `to-tickets` | mattpocock/skills `skills/engineering/to-tickets` | `d6539114` | MIT | Tracker points at `docs/agents/issue-tracker.md`; local tickets go in `docs/tickets/` instead of `.scratch/`; no `/setup-matt-pocock-skills` dependency |
| `tdd` | mattpocock/skills `skills/engineering/tdd` | `d6539114` | MIT | `codebase-design` → `architect`; `code-review` → `ponytail-review` |
| `diagnosing-bugs` | mattpocock/skills `skills/engineering/diagnosing-bugs` | `d6539114` | MIT | none (keeps `scripts/hitl-loop.template.sh`, a harmless prompt template) |
| `handoff` | mattpocock/skills `skills/productivity/handoff` | `d6539114` | MIT | none |
| `architect` | [michael-denyer/pstack-claude](https://github.com/michael-denyer/pstack-claude) `plugins/pstack/skills/architect` | `103a68d9` | MIT (© Lauren Tan) | Removed non-Claude platform-mapping lines; `arena` → a `grilling` round with the user; scoped by `ponytail`, ADRs via `domain-modeling` |
| `tilas-principles` | **merged** from pstack-claude `principle-prove-it-works`, `principle-fix-root-causes`, `principle-boundary-discipline`, `principle-experience-first` | `103a68d9` | MIT | Condensed into one skill with project specifics |
| `ponytail` | [DietrichGebert/ponytail](https://github.com/DietrichGebert/ponytail) `skills/ponytail` | `ebd8654c` | MIT | none |
| `ponytail-review` | ponytail `skills/ponytail-review` | `ebd8654c` | MIT | none |
| `impeccable` | [pbakaus/impeccable](https://github.com/pbakaus/impeccable) `.claude/skills/impeccable` | `9e460a87` | Apache-2.0 | **Changed:** added a project note (launcher `scripts/` not installed, so the documented "Launcher unavailable" path is used; native Android only; pixel-art brief wins; scope). `scripts/` (launcher, downloaded binary, browser helpers) not copied. `reference/` copied unchanged. |
| `game-feel`, `game-ui-ux`, `dialogue-systems`, `rpg`, `create-game-assets`, `game-docs`, `prototype-fast` | [gamedev-skills/awesome-gamedev-agent-skills](https://github.com/gamedev-skills/awesome-gamedev-agent-skills) `skills/{disciplines,genres,workflows}/…` | `c6ca6c41` | Apache-2.0 | **Changed:** a project note after the front matter (native Android; uninstalled engine skills → `CLAUDE.md` mapping); `save-systems` → `android-data-layer`; `performance-optimization` → `compose` (performance reference); related-skill lists in `game-docs` and `prototype-fast` rewritten for this project; `prototype-fast` verify step uses Gradle/Logcat. Scripts `create-game-assets/scripts/*.py` (Pillow) and `game-docs/scripts/check_docs.py` (stdlib) were audited (no network or subprocess calls; they write only the output image the user names) and kept. |
| `camerax`, `android-permissions-security`, `testing-setup` | [android/skills](https://github.com/android/skills) (Google) | `7f7b2173` | Apache-2.0 | none |
| `compose`, `android-dev`, `kotlin-coroutines`, `kotlin-flows`, `android-retrofit`, `android-data-layer`, `android-debugging` | [rcosteira79/android-skills](https://github.com/rcosteira79/android-skills) `plugins/android-skills/skills/…` | `fa39ae26` | MIT | `android-skills:` plugin prefix removed; `android-dev` routing table rewritten for installed skills; references to removed skills point to `compose`'s performance guide; `android-ux` → `impeccable`; `android-source-search`, `kmp-ktor`, `coil-compose`, `koin` references removed |
| `tilas`, `ar-pixel-sprites`, `sensor-shake` | written for this project | — | — | — |

## OpenGame addition (2026-11-29)

`opengame-playability` is locally authored guidance inspired by [leigest519/OpenGame](https://github.com/leigest519/OpenGame/tree/c9bea37786af524bf3bbe802f2b67d23816fa5c0), pinned to `c9bea37786af524bf3bbe802f2b67d23816fa5c0`. Reviewed README Game Skill/OpenGame-Bench and the asset/debug protocols. No upstream source, templates or executable code copied. The repository has no installable SKILL.md; this is explicitly an Android-compatible adaptation, not an official upstream skill. A user-level Codex copy was installed as well. Existing Tilas precedence remains unchanged.

## Removed in the second trim (overlap or premature)

Upstream and commit as above; re-copy from there if needed later.

- `jetpack-compose-performance` (android/skills): duplicated `compose/references/performance.md`.
- `blast-radius` (pstack): `ponytail-review` already greps every caller; the extra proof step is overkill at this stage.
- `grill-with-docs` (mattpocock): a one-line wrapper; use `grilling` + `domain-modeling` directly.
- `ohmygame-studio` (ohmygame): only useful with the OhMyGame desktop app installed.
- `android-cli`, `edge-to-edge` (android/skills), `audio-design` (awesome-gamedev): not needed yet; add back when the work starts (`android skills add <name>` for Google's).

## Deliberately not installed (redundant or out of scope)

- **mattpocock:** `grill-me` (→ `grilling`), `to-spec` (→ `game-docs`), `codebase-design` and `improve-codebase-architecture` (→ `architect`), `prototype` (→ `prototype-fast`), `code-review` (→ `ponytail-review`), `triage`, `wizard`, `pr`, `wayfinder`, `setup-matt-pocock-skills` (its output was written by hand: `docs/agents/`, `CLAUDE.md`), `claude-handoff`.
- **pstack:** `interrogate` (→ `grilling`), `deslop`, `unslop` and `no-comments` (→ `ponytail` + `android-dev` comment rules), `principle-laziness-protocol` (→ `ponytail`), `principle-model-the-domain` (→ `domain-modeling`), the remaining `principle-*` skills, `arena`, `poteto-mode` and PR/CI helpers.
- **ponytail:** `ponytail-audit`, `ponytail-debt`, `ponytail-gain`, `ponytail-help` (covered by `ponytail-review`).
- **awesome-gamedev:** `router` (routing lives in `CLAUDE.md`), engine-specific skills, `save-systems` (→ `android-data-layer`), genre skills other than `rpg`.
- **Global skills:** left installed globally, but switched off for this folder via `skillOverrides` in `../settings.json` (see `CLAUDE.md` precedence 5–6).

## Updating

Re-fetch an upstream at a newer commit, diff it against the copy here, and re-apply the "Local changes" column. Update the commit hash in this table.
