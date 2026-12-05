---
name: tilas
description: "Project rules for Tilas, a location-based Android map explorer (Kotlin/Compose, MapLibre, Room, CameraX, ARCore/SceneView; archive planned). Load for any feature, design, ticket or review in this project: it carries the fixed rules (server decides live outcomes, no secrets in the APK, geofence, Demo boundary, OSM points, cultural guardrails) that override generic skill advice."
---

# Tilas: project rules

Where things live:
- Scope, flow, and status: [docs/BLUEPRINT.md](../../../docs/BLUEPRINT.md)
- Schemas and HTTP: [docs/data-contract.md](../../../docs/data-contract.md)
- Terms and identifiers: [GLOSSARY.md](../../../GLOSSARY.md)
- Decisions: [docs/adr/](../../../docs/adr/)

**When a generic skill conflicts with these rules, these rules win.**

## The game in one paragraph

*Sang Lupa* spreads *Halimun*, a forgetting mist that covers Surabaya kecamatan by kecamatan.

The player is a **Lelana**. They walk to real landmarks on a tilted paper-diorama map. On arrival (`ArrivalGate`), a VN dialogue opens with the **Burung Pos** or the landmark's original **Penjaga**. Then the player:
1. Observes one real detail (`OBSERVE`): a camera photo checked on-device by `PhotoCheck`, or the sketch fallback.
2. Shakes the phone for **Tera Cap** (`STAMP`).
3. Captures the landmark as a two-sided **Kartu Pos** (`CARD`).

Each capture lifts the fog of its kecamatan. Cards live in the **Album** (Room) and can optionally be shared to the landmark's **Papan Arsip Bersama**.

## Fixed rules

1. **The server decides every live outcome.** Live dice, encounter resolution, and stamp rarity are computed on the backend.
   - The only exception is the debug-only Demo ([ADR-0001](../../../docs/adr/0001-debug-demo-and-live-boundary.md)).
   - In live mode, `STAMP` and `CARD` need the network. The only offline queue is the archive upload after resolve ([ADR-0002](../../../docs/adr/0002-live-outcomes-require-network.md)).
   - The on-device photo check yields a quality tier and a signal. These are inputs to the server's roll (+1 at most, capped at 6), never a roll the client invents.
   - Shake intensity only drives animation and haptics.
   - AI generates text only and never decides outcomes.
2. **No secrets in the app.** AI keys, archive moderation tokens, and any service credentials live only on the server (the backend env or Worker secrets). Grep the built APK before every release.
3. **Three sensors drive gameplay:**
   - GPS: `ArrivalGate` needs 2 fresh fixes within the radius at ≤25 m accuracy.
   - Camera: the observation photo and the AR envelope (SceneView 2.3.3).
   - Accelerometer: `ShakeDetector`, three separate shakes (each needs a calm gap before the next).
   
   Each one changes the game state; none is decoration.
4. **Arrival is latched; evidence is taken on site.** Once `ARRIVED` is in Room, GPS drift or a restart does not relock the letter. The photo or sketch (`OBSERVE`) still needs `EvidenceGate`: a fresh, accurate fix within the radius, recorded on the encounter ([ADR-0006](../../../docs/adr/0006-evidence-at-location.md)). Distance and boundary math are pure functions with tests.
5. **The Demo is isolated.** Teleport, local dice, and the OSM-snapshot catalog (`content/places/surabaya-landmarks.json`, `surveyed: false`) exist only in Demo builds (`BuildConfig.DEMO`: the `debug` and optimized `demo` build types, never `release`/live) and `tilas-demo.db`. Teleport sits behind the secret debug mode (triple tap at the top centre of the map; on by default in `debug`, hidden in `demo`), [ADR-0005](../../../docs/adr/0005-optimized-demo-build.md). Demo points are never presented as navigation or as surveyed.
6. **Fallbacks are part of the feature:** sketch when the camera is denied or unhelpful, 2D by default (AR is an opt-in switch and falls back to 2D when unsupported), tap when shake fails, and local text when AI is slow.

## Places

- The Demo catalog is a one-time OSM snapshot, validated by `LandmarkCatalog.parse`: every point sits inside its kecamatan, and nothing claims a survey. Each landmark uses one of three chapter templates (`suara-tertinggal`, `dua-bayang`, `sudut-kota`); see [ADR-0003](../../../docs/adr/0003-landmark-catalog-and-regions.md).
- Live points go in `content/places/surabaya-live.json`. They are published only after field survey metadata passes `SurveyCatalog` (city boundary, aliases checked by `AliasMatcher`). The file stays empty until then.
- Never query Overpass or Nominatim during play. Places come from bundled or backend snapshots.

## Cultural guardrails

- Real heroes are portrayed respectfully, with sources (`sources[]`). Humor comes from the Burung Pos, never from mocking a hero.
- **Not used:** religious figures, places of worship, or historically contested figures.
- Penjaga are original spirits of a place, never real people.
- **Antagonists are abstract** (*Sang Lupa*, *Halimun*). Never colonial nations, ethnic groups, or real people.
- Legends follow their regional version and label the adaptation. Folk tales belong to the state (Law 28/2014, Art. 38): we own our art and writing, not the stories.
- AI prompts include these guardrails. Output is short, light, and never graphic.

## Architecture

Pure rules are separate from Android shells (`tilas-principles` §3):
- Pure: `GameRules`, `PhotoCheck`, `ArrivalGate`, `ShakeDetector`, `LandmarkCatalog`, `DialogueGraph`, `SurveyCatalog`.
- Shells: `GameViewModel` and the Compose UI. UI state follows `android-dev` (UiState plus Room Flows).
- AR rendering follows `ar-pixel-sprites`, shake follows `sensor-shake`, and permissions follow `android-permissions-security`.

## Definition of done (every ticket)

- The rules above hold. A reviewer checks rules 1 and 2 explicitly on any networking or encounter change.
- Pure logic has tests (`tdd`). AR, sensor, camera, and GPS behaviour is verified on a real device, and the device is named in `docs/test-results.md`.
- `ponytail-review` has no must-fix findings.
