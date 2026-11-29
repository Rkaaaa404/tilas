---
name: opengame-playability
description: Review Tilas asset integration and a playable slice using OpenGame-inspired build-health, visual-usability and intent-alignment checks.
---

# OpenGame-inspired Tilas acceptance

Locally authored adaptation, not an upstream SKILL.md or OpenGame runtime installation. Sources: [OpenGame at c9bea37786af524bf3bbe802f2b67d23816fa5c0](https://github.com/leigest519/OpenGame/tree/c9bea37786af524bf3bbe802f2b67d23816fa5c0), README Game Skill/OpenGame-Bench, `agent-test/docs/debug_protocol.md` cross-script consistency and `asset_protocol.md` key consistency. Reviewed 2026-11-29. No upstream code or templates copied.

Tilas rules and existing Android stack take precedence. Use alongside ponytail-review for asset integration or playable-slice acceptance; do not introduce OpenGame CLI, Phaser or provider keys.

- **Build health:** run relevant existing Gradle/backend tests. Trace content IDs through manifests, physical files and renderer use. Verify frame bounds, alpha, timing and lifecycle cleanup. Name unresolved mappings explicitly.
- **Visual usability:** inspect runtime screenshots and exported postcards against the approved reference. Check crop, lettering, touch access, overlay order, safe insets, landscape and large text. Concept art does not prove runtime appearance; stills do not prove animation or AR tracking.
- **Intent alignment:** complete one Demo letter, inspect its card, force-stop/reopen and verify the same Album entry persists without duplication. Exercise the relevant fallback. Keep Demo claims separate from live behavior.

Record the source commit, environment, results and evidence paths. Fix observed defects at their responsible boundary and rerun affected checks. Add regression checks for meaningful failures. Retain physical GPS, camera, shake and AR checks as explicit field work until verified on a named device. Stop at the agreed slice, not an unsolicited engine migration or full-game expansion.
