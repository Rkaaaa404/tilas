# Domain docs

How the skills consume this project's domain documentation.

## Before exploring, read these

- **`GLOSSARY.md`** at this folder's root (single-context project SSOT for vocabulary and code mapping).
- **`docs/BLUEPRINT.md`**: production blueprint, 6-phase flow, and milestone scope.
- **`docs/data-contract.md`**: JSON schemas, Room entities, and HTTP endpoints.
- **`docs/adr/`**: ADRs that touch the area you're working in.
- **`.claude/skills/tilas/SKILL.md`**: fixed project rules.

## Use the glossary's vocabulary

When output names a domain concept (ticket title, test name, class name), use the glossary term from [../../GLOSSARY.md](../../GLOSSARY.md): *Lelana* (player), *Kantor Pos Halimun* (setting), *Burung Pos* (mascot), *Titik / Pos Tujuan* (`Place` / `SurveyPlace`), *Bab Surat* (`Chapter`), *Pertemuan* (`Encounter` with 6 phases `MAP → ARRIVED → ENVELOPE → OBSERVE → STAMP → CARD`), *Jejak Pengamatan* (`OBSERVE` via on-device camera verification or sketch), *Tera Cap* (`STAMP` shake-to-roll stamp rarity + haptic stamp), *Kartu Pos* (`Card`), *Album* (local Room collection), and *Papan Arsip Bersama* (shared watermarked postcard archive).

Code identifiers are English (`EncounterEntity`, `CardEntity`, `ArrivalGate`, `ShakeDetector`, `Phase`), and `GLOSSARY.md` maps each to its Indonesian game term so UI copy and code stay aligned. Never reintroduce deprecated terms (*Sesaji*, *Duel Dadu*, *Duel Cap*, *Codex*).

## Flag ADR conflicts

If output contradicts an ADR, say so explicitly rather than silently overriding it:

> _Contradicts ADR-0002 (server-authoritative dice), but worth reopening because…_
