---
name: tilas
description: "Project rules and domain for the Tilas location-based AR game (Kotlin/Compose + ARCore, server-authoritative game logic, AI narrator). Load for any feature, design, ticket or review in this project: it carries the fixed rules (server decides outcomes, API key never in the APK, geofence, OSM point mapping, hero-name matching, cultural guardrails) that override generic skill advice."
---

# Tilas: project rules

The source of truth for the concept is the proposal (`idea-en.md` / `idea-id.md`). Once a GDD exists in `docs/design/` (`game-docs`), it is the source for feature detail. Domain vocabulary lives in `GLOSSARY.md`, created lazily by `domain-modeling`. This skill holds the rules that must not drift. **When a generic skill conflicts with these rules, these rules win.**

## The game in one paragraph

*Sang Lupa* (the spirit of forgetting) spreads *Halimun* (forgetting mist) that erases the memory of heroes and legends from real places. The player, a **Lelana** (wanderer, memory keeper), walks to real places (GPS + map). They meet historical heroes and legend figures as **2D pixel-art sprites in AR**, talk with them through an **AI narrator**, fight fog creatures in a **dice duel rolled by shaking the phone** (accelerometer), and complete **camera offerings judged by vision AI**. Recovered memories fill the **Codex**.

## Fixed rules

1. **The server decides every outcome.** Dice values, encounter results and loot are computed on the backend. The app sends intents ("rolled", "chose persuade", "captured photo") and renders results. Shake strength, QTE score, offering results and items are inputs to the server's formula, never results the client computes. The AI narrates outcomes and never decides them.
2. **No secrets in the app.** The AI API key and any service credentials live only on the backend. Verify with a grep of the built APK before every release build.
3. **Three sensors drive gameplay:** GPS (geofence unlock), camera (AR view + offering capture), accelerometer (dice shake). Each must change an outcome, not just decorate.
4. **Geofence:** an interaction unlocks only within ~30–50 m of a point (tune per GPS accuracy; treat `accuracy > radius` as "not yet"). Distance math is a pure function with unit tests.
5. **Location simulation mode** must exist for indoor demos and must be clearly flagged in debug builds only.
6. **Fallbacks are part of the feature:** non-AR 2D camera mode with the same sprites, tap-to-roll instead of shake, prepared narration when the AI service fails or is slow.

## Point types (OSM → game)

| Point type | OSM source (examples) | Content |
|---|---|---|
| **Kisah Pahlawan** (hero story) | `highway=*`, `historic=monument\|memorial`, `tourism=museum` whose `name` contains a known hero name | That hero's story chapter |
| **Legenda** (legend) | `natural=water\|peak\|beach`, `leisure=park`, `waterway=river`, `landuse=meadow` | Regional legend figure |
| **Pusaka** (heirloom) | `amenity=marketplace`, `shop=*` | Items and loot |

- **Hero-name matching:** normalize the OSM `name` (lowercase, strip prefixes such as "Jalan", "Jl.", "Monumen", "Museum", "Taman") and match against the hero table, including spelling variants (e.g. "Diponegoro" / "Dipanegara", "Cut Nyak Dien" / "Cut Nyak Dhien"). This mapping is a pure function and gets table-driven tests.
- If an area has too few points, generate filler points so it stays playable, marked as generated.
- Place data is fetched once and served from our backend, never live from public OSM servers during play.

## Cultural guardrails

- **Real heroes are portrayed respectfully.** Each has a reference sheet (origin region, era, key facts, a source). The humor comes from the mascot/companion, never from mocking a hero.
- **Not used:** religious figures (e.g. Wali Songo) and historically contested figures.
- **Antagonists are abstract** (Sang Lupa, fog creatures). Never colonial nations, ethnic groups or real people as villains.
- **Legends** follow their regional version and name the region. Folk tales are traditional cultural expressions held by the state (Law 28/2014, Art. 38): we own our art and writing, not the stories.
- AI narrator prompts include the reference sheet and these guardrails. Its output is short, light, and never graphic.

## Architecture

```
[Android app: Compose UI, map, GPS, AR, camera, accelerometer, Room]
      │ HTTPS (Retrofit)
[Backend: encounter + dice resolver, OSM place store, AI proxy]
      │
[AI service: text + vision, structured JSON]
```

- Game rules are pure Kotlin/backend functions (`tilas-principles` §3). The UI layer follows `android-dev` (UiState + effects).
- AR rendering: `ar-pixel-sprites`. Shake input: `sensor-shake`. Permissions (fine location, camera, activity recognition if used): `android-permissions-security`.

## Definition of done (every ticket)

- Rules above hold. A reviewer checks rules 1 and 2 explicitly on any networking or encounter change.
- Pure logic has tests at agreed seams (`tdd`). AR, sensor and GPS behaviour is verified on a real device, naming the device (`tilas-principles` §1).
- `ponytail-review` has no must-fix findings.
