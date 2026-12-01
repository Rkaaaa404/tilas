---
name: tilas
description: "Project rules and domain for the Tilas location-based AR game (Kotlin/Compose + ARCore, server-authoritative game logic, AI narrator). Load for any feature, design, ticket or review in this project: it carries the fixed rules (server decides outcomes, API key never in the APK, geofence, OSM point mapping, hero-name matching, cultural guardrails) that override generic skill advice."
---

# Tilas: project rules

The Single Source of Truth (SSOT) for production scope, 6-phase flow, and team milestones is **[docs/BLUEPRINT.md](../../../docs/BLUEPRINT.md)**. Data schemas, Room tables, and HTTP contracts live in **[docs/data-contract.md](../../../docs/data-contract.md)**. Domain vocabulary and code identifiers live in **[GLOSSARY.md](../../../GLOSSARY.md)**. The academic background and IP analysis live in `idea-id.md` / `idea-en.md`. **When a generic skill conflicts with these rules, these rules win.**

## The game in one paragraph

In **Tilas · Kantor Pos Halimun**, *Sang Lupa* (the spirit of forgetting) spreads *Halimun* (forgetting mist) that fades letters carrying the memory of historical heroes and regional legends at real places in Surabaya. The player, a **Lelana** (wanderer-courier), guided by a **Postbird (Burung Pos)** mascot, walks to real places (GPS + MapLibre OSM). Upon arrival (`ArrivalGate`), they open the letter in **AR (2D pixel-art sprites standing on the real floor)** with a **text-only AI narrator**, **photograph real-world traces at the location (`OBSERVE`, verified on-device via ML Kit OCR and sharpness/edge analysis for a +1 dice bonus, then compressed ≤50 KB and framed with the Tilas Postcard Watermark)**, **shake the phone to roll the stamp die (`STAMP` / Tera Cap via accelerometer)**, and **long-press a haptic stamp** to mint a two-sided **Postcard (`CARD`)** with tiered stamp rarity (*Perunggu / Perak / Emas*). Completed postcards are saved locally in the **Album** (Room) and can be shared to the location's **Shared Archive Board (`Papan Arsip Bersama`)**.

**Exploration layer (Demo implemented 1 Dec 2026; see `docs/design/exploration-and-capture.md` and `docs/adr/0003-landmark-catalog-and-regions.md`):** a Pokémon GO-style explorer. The map is home, and each kecamatan sits under **Halimun mist**. Each **landmark** is one letter. Arriving triggers a **visual-novel dialogue** with the Postbird or an original **Penjaga** (place keeper, never a real or religious figure). Finishing the postcard **captures** the landmark: "captured" is derived from the postcard, with no separate flag. That lifts the district's mist and shows its pixel-art building. A **Wilayah** menu tracks progress across 31 kecamatan. The digital twin (3D from multi-angle capture photos) is long-term vision only. The fixed rules below do not change.

## Fixed rules

1. **The server decides every live outcome.** Live dice values, encounter resolution, and stamp rarity are computed on the backend (with an explicit debug-only offline demo exception documented in `docs/adr/0001-debug-demo-and-live-boundary.md`). In live mode, `STAMP` and `CARD` require the network; the only offline queue is the archive image upload after the server resolved the card (`docs/adr/0002-live-outcomes-require-network.md`). The app sends intents ("started", "observed", "rolled", "resolved") and renders results. On-device photo verification quality (+1 dice bonus when sharp & path-valid) is an input to the server's roll formula, never a final dice roll invented by a live client. Shake intensity only drives dice animation/haptics (a valid 3-peak shake triggers the roll). **AI is used strictly for text generation (narration & archive notes)** to conserve tokens and never decides outcomes.
2. **No secrets in the app.** The AI API key and any service credentials live only on the backend. Verify with a grep of the built APK before every release build.
3. **Three sensors drive gameplay:** GPS (`ArrivalGate` unlock requiring 2 fresh accurate fixes within ≤50 m), camera (AR view + observation photo verified on-device via OCR/edge/sharpness for a +1 dice bonus and compressed/watermarked for the shared postcard archive), accelerometer (`ShakeDetector` 3-peak trigger for the stamp roll). Each plays an active role in the core loop, not decoration.
4. **Geofence (`ArrivalGate`):** an interaction unlocks only after 2 distinct fresh readings within ~50 m of a point with accuracy ≤25 m (`LocationRules.kt`). Once `ARRIVED` is persisted in Room, GPS drift or process restart does not relock the letter. Distance and boundary math are pure functions with unit tests.
5. **Location simulation mode** exists for indoor demos (`geofence-demo.json` / `surabaya-demo.json`) and is strictly isolated to debug builds and `tilas-demo.db` (`docs/adr/0001-debug-demo-and-live-boundary.md`).
6. **Fallbacks are part of the feature:** non-AR 2D mode with the same sprites, sketch observation fallback when camera is denied or offline, tap-to-roll instead of shake, and bundled local narration when the AI service fails or is slow.

## Curated places & OSM matching (`SurveyCatalog` & `AliasMatcher`)

| Chapter kind | Candidate Surabaya / ITS locations | Two observation paths (`OBSERVE`) |
|---|---|---|
| **Sejarah (`history`)** — e.g. *Suara yang Tertinggal* (Bung Tomo) | Tugu Pahlawan / Museum 10 Nopember; or ITS campus area (Graha Sepuluh Nopember / Plasa Dr. Angka / Jl. Ir. Soekarno MERR) | **Aksara (Script):** public inscriptions/signs (verified via on-device ML Kit OCR).<br/>**Pilar (Form):** vertical monument silhouettes/pillars (verified via edge-density & sharpness). |
| **Legenda (`legend`)** — e.g. *Dua Bayang di Satu Kota* (Sura & Baya) | Taman Sejarah Surabaya; or ITS campus area (Danau Rektorat/Fasor ITS / Taman Alumni) | **Arus (Flow):** curved patterns or water/park ripples.<br/>**Tepian (Edge):** boundary lines between two surfaces (water edge/stone). |

- **Alias & hero/place matching (`AliasMatcher`):** normalize the OSM `name` (NFKD, lowercase, strip punctuation and prefixes such as "Jalan", "Jl.", "Monumen") and match against the place aliases. Ambiguous aliases across places are flagged for review by `SurveyCatalog`.
- **Survey boundary gate (`SurveyBoundary`):** live points in `content/places/surabaya-live.json` are only published after field survey metadata and city boundary containment checks pass. Place data is served from bundled/backend snapshots, never live from public Overpass servers during play.

## Cultural guardrails

- **Real heroes are portrayed respectfully.** Each chapter has verified sources (`sources[]` in JSON). The humor comes from the Postbird mascot/companion, never from mocking a hero.
- **Not used:** religious figures (e.g. Wali Songo) and historically contested figures.
- **Antagonists are abstract** (*Sang Lupa*, *Halimun* mist). Never colonial nations, ethnic groups or real people as villains.
- **Legends** follow their regional version and label the adaptation clearly. Folk tales are traditional cultural expressions held by the state (Law 28/2014, Art. 38): we own our art and writing, not the stories.
- AI narrator prompts include the reference sheet and these guardrails. Its output is short, light, and never graphic.

## Architecture

```
[Android app: Compose UI, MapLibre OSM, LocationManager GPS, ARCore/2D, CameraX + On-Device OCR/Edge + Watermark, SensorManager ShakeDetector, Room]
      │ HTTPS (Retrofit)
[Backend (FastAPI): encounter + stamp dice resolver, curated place store, text AI proxy, Shared Postcard Archive]
      │
[AI service: text generation only (narration & archive comment), structured JSON]
```

- Game rules (`GameRules`, `ArrivalGate`, `AliasMatcher`, `SurveyBoundary`, `ShakeDetector`, `SurveyCatalog`) are pure Kotlin/backend functions (`tilas-principles` §3). The UI layer follows `android-dev` (UiState + Room Flows).
- AR rendering: `ar-pixel-sprites`. Shake input: `sensor-shake`. Permissions (fine/coarse location, camera): `android-permissions-security`.

## Definition of done (every ticket)

- Rules above hold. A reviewer checks rules 1 and 2 explicitly on any networking or encounter change.
- Pure logic has tests at agreed seams (`tdd`). AR, sensor and GPS behaviour is verified on a real device, naming the device (`tilas-principles` §1).
- `ponytail-review` has no must-fix findings.
