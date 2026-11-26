# Domain docs

How the skills consume this project's domain documentation.

## Before exploring, read these

- **`GLOSSARY.md`** at this folder's root (single-context project).
- **`docs/adr/`**: ADRs that touch the area you're working in.
- **`.claude/skills/tilas/SKILL.md`**: fixed project rules.

If `GLOSSARY.md` or `docs/adr/` don't exist yet, **proceed silently**. `domain-modeling` (used alongside `grilling`) creates them lazily when a term or decision is actually resolved.

## Use the glossary's vocabulary

When output names a domain concept (ticket title, test name, class name), use the glossary term. Expected core terms, to be confirmed in the first `grilling` + `domain-modeling` session: *Lelana* (player), *Titik* (map point) with types *Kisah Pahlawan* / *Legenda* / *Pusaka*, *Pertemuan* (encounter), *Duel Dadu* (dice duel), *Sesaji* (camera offering), *Halimun* (mist creatures), *Codex*.

Code identifiers may be English (`Encounter`, `DiceRoll`), but the glossary maps each to its Indonesian game term so UI copy and code stay aligned.

## Flag ADR conflicts

If output contradicts an ADR, say so explicitly rather than silently overriding it:

> _Contradicts ADR-0002 (server-authoritative dice), but worth reopening because…_
