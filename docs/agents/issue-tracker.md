# Issue tracker: Local Markdown

Tickets for this project live as markdown files in `docs/tickets/`, so the whole team sees them alongside the code.

## Conventions

- One feature per directory: `docs/tickets/<feature-slug>/`
- The feature's design note lives in the GDD (`docs/design/`, written by `game-docs`), not in the ticket folder.
- One file per ticket: `docs/tickets/<feature-slug>/<NN>-<slug>.md`, numbered from `01` in dependency order. Never a single combined tickets file.
- Each ticket has a `Blocked by:` line and a `Status:` line near the top. Status values:
  - `ready-for-agent`: fully specified; an agent can pick it up
  - `ready-for-human`: needs a person (device testing, art, a decision)
  - `claimed: <name>`: someone is working on it
  - `done`: acceptance criteria met and verified
  - `wontfix`
- Comments and history append at the bottom under `## Comments`.
- Add an `Owner:` line with the team member's role (`Anggota A (Rayka)` or `Anggota B (Ardhan)` from [../BLUEPRINT.md](../BLUEPRINT.md) §7) when a ticket is claimed.

## When a skill says "publish to the issue tracker"

Create the file under `docs/tickets/<feature-slug>/` (create the directory if needed).

## When a skill says "fetch the relevant ticket"

Read the file at the referenced path. The user normally passes the path or the ticket number.

## Frontier

The tickets that can start now: `Status: ready-for-agent` or `ready-for-human`, and every ticket listed in `Blocked by:` is `done`. Lowest number first.
