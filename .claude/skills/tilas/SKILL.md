---
name: tilas
description: "Project rules and domain for the Tilas location-based AR game (Kotlin/Compose + ARCore, server-authoritative game logic, AI narrator). Load for any feature, design, ticket or review in this project: it carries the fixed rules (server decides outcomes, API key never in the APK, geofence, OSM point mapping, hero-name matching, cultural guardrails) that override generic skill advice."
---

# Tilas: project rules

The source of truth for the concept is the proposal (`idea-en.md` / `idea-id.md`). Once a GDD exists in `docs/design/` (`game-docs`), it is the source for feature detail. Domain vocabulary lives in `GLOSSARY.md`, created lazily by `domain-modeling`. This skill holds the rules that must not drift. **When a generic skill conflicts with these rules, these rules win.**

## The game in one paragraph

*Sang Lupa* (the spirit of forgetting) spreads *Halimun* (forgetting mist) that erases the memory of heroes and legends from real places. The player, a **Lelana** (wanderer, memory keeper), walks to real places (GPS + map). They meet historical heroes and legend figures as **2D pixel-art sprites in AR**, talk with them through a **text-only AI narrator**, **photograph real-world traces at the location (verified on-device via ML Kit OCR and sharpness/edge analysis to save AI tokens, then compressed and watermarked as a Tilas Postcard for the Shared Archive)**, and fight back the mist in a **dice/stamp roll triggered by shaking the phone** (accelerometer) followed by a **haptic stamp press** that awards tiered stamp rarity. Recovered postcards and stamps fill the **Album/Codex**.

## Fixed rules

1. **The server decides every live outcome.** Dice values, encounter results and stamp rarity are computed on the backend (with an explicit debug-only offline demo exception documented in `docs/adr/0001-debug-demo-and-live-boundary.md`). The app sends intents ("rolled", "observed", "resolved") and renders results. On-device photo quality score (+1 dice bonus when sharp & valid) is an input to the server's formula, never a final dice roll computed by the client. Shake intensity only drives dice animation/haptics (a valid 3-peak shake triggers the roll). **AI is used strictly for text generation (narration & dialogue)** to conserve tokens and never decides outcomes.
2. **No secrets in the app.** The AI API key and any service credentials live only on the backend. Verify with a grep of the built APK before every release build.
3. **Three sensors drive gameplay:** GPS (geofence unlock via `ArrivalGate`), camera (AR view + observation photo verified on-device for a +1 dice bonus and compressed/watermarked for the shared postcard archive), accelerometer (dice shake trigger via `ShakeDetector`). Each must play an active role in the core loop, not just decorate.
4. **Geofence:** an interaction unlocks only within ~30–50 m of a point (tune per GPS accuracy; treat `accuracy > radius` as "not yet"). Distance math is a pure function with unit tests.
5. **Location simulation mode** must exist for indoor demos and must be clearly flagged in debug builds only.
6. **Fallbacks are part of the feature:** non-AR 2D camera mode with the same sprites, tap-to-roll instead of shake, prepared narration when the AI service fails or is slow.

## Point types (OSM → game)

| Point type | OSM source (examples) | Content |
|---|---|---|
| **Kisah Pahlawan** (hero story) | `highway=*`, `historic=monument\|memorial`, `tourism=museum` whose `name` contains a known hero name; plus `amenity=university\|library` or `building=university` as archetype fallbacks in campus areas | That hero's story chapter |
| **Legenda** (legend) | `natural=water\|peak\|beach`, `leisure=park`, `waterway=river`, `landuse=meadow` | Regional legend figure |
| **Pusaka** (heirloom) | `amenity=marketplace\|cafe\|restaurant`, `shop=*` | Items and loot |

- **Hero-name matching:** normalize the OSM `name` (lowercase, strip prefixes and titles such as "Jalan", "Jl.", "Monumen", "Museum", "Taman", "Dr.", "Ir.", "H.", "Prof.", "Jenderal") and match against the hero table, including spelling variants (e.g. "Diponegoro" / "Dipanegara", "Cut Nyak Dien" / "Cut Nyak Dhien") and historical event markers (e.g. "Sepuluh Nopember" → Surabaya hero such as Bung Tomo). This mapping is a pure function and gets table-driven tests.
- **Campus / archetype fallback & filler points:** in campus areas (such as ITS Sukolilo) where internal roads aren't named after heroes, university buildings/libraries map to scholar/local heroes, and if an area still has too few points, generate filler points so it stays playable, marked as generated.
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
