# Domain docs

How the skills consume this project's domain documentation.

## Before exploring, read these

- **`GLOSSARY.md`** at this folder's root (single-context project SSOT for vocabulary and code mapping).
- **`docs/BLUEPRINT.md`**: production blueprint, 6-phase flow, and milestone scope.
- **`docs/data-contract.md`**: JSON schemas, Room entities, and HTTP endpoints.
- **`docs/adr/`**: ADRs that touch the area you're working in.
- **`.claude/skills/tilas/SKILL.md`**: fixed project rules.

## Use the glossary's vocabulary

When output names a domain concept (ticket title, test name, class name, UI copy), use the term and identifier from [../../GLOSSARY.md](../../GLOSSARY.md). Never reintroduce the deprecated terms listed in its last section.

## Flag ADR conflicts

If output contradicts an ADR, say so explicitly rather than silently overriding it:

> _Contradicts ADR-0002 (server-authoritative dice), but worth reopening because…_
