# Tilas: agent guide (pointer)

The full guide for agents working in this folder is [CLAUDE.md](CLAUDE.md): skill routing by phase, precedence rules, engine-skill mapping, issue tracker and domain docs.

Agents that don't read `.claude/skills/` automatically (Codex, Gemini, Cursor, …) can read the same skills directly: each is a plain `SKILL.md` folder under [.claude/skills/](.claude/skills/). Start with `.claude/skills/tilas/SKILL.md`: its rules override generic advice.
