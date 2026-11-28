# Product

> Status: **Aligned with [docs/BLUEPRINT.md](docs/BLUEPRINT.md) and [GLOSSARY.md](GLOSSARY.md) ("Tilas · Kantor Pos Halimun" Surabaya Edition).**

## Platform

android

## Stack

Kotlin, Jetpack Compose (Material 3 + custom postal/archive theme), MapLibre Native with OpenStreetMap raster tiles, Android `LocationManager` (GPS/network foreground location via `ArrivalGate`), ARCore via SceneView (with 2D fallback), CameraX + On-Device Image Verification (Google ML Kit Text Recognition OCR + sharpness/edge analysis + postcard watermark & compression), Android `SensorManager` (`ShakeDetector`), Retrofit, Room (`TilasDatabase`). The FastAPI backend proxies a **text-only AI model** (for narration and archive notes) and hosts the **Shared Postcard Archive (`Papan Arsip Bersama`)**.

## Users

Indonesian Gen Z and students in Surabaya (including the ITS Sukolilo campus community) who play on mobile and walk around city landmarks and campus spots. For the course: the lecturer and classmates at the final demo (indoors using debug location simulation, plus outdoor field evidence).

## Product Purpose

A location-based AR cultural geocaching and digital archiving adventure (*Tilas · Kantor Pos Halimun*) that brings Indonesian historical heroes and regional legends back into real places. Players act as **Lelana** (couriers of faded letters), walk to real monuments, streets and nature spots, meet the figures and the **Burung Pos** mascot as pixel-art sprites in AR, photograph real-world traces to complete the letter, shake their phone for **Tera Cap** (stamp rarity roll) and press a **haptic stamp** to mint a two-sided **Kartu Pos** for their **Album** and the location's **Papan Arsip Bersama**.

## Positioning

Unlike global location-based games (foreign content) and Indonesian folklore games (almost all horror), this is **playful, non-horror cultural geocaching**, rooted in Surabaya/Indonesian history and legends, combining physical observation, tactile postcard stamping, and a community postcard archive.

## Operating Context

Outdoors in daylight, one-handed, walking, often on mid-range Android phones with variable GPS accuracy and mobile data. Also indoors in a classroom demo with simulated location (`tilas-demo.db`).

## Capabilities and Constraints

- Gameplay uses GPS (`ArrivalGate` ~50 m radius, 2 accurate fixes), the camera (AR + real-world observation capture verified **on-device** via OCR/edge/sharpness analysis for a +1 dice bonus, compressed ≤50 KB & framed with the Tilas Postcard Watermark for the Album and Papan Arsip Bersama) and the accelerometer (`ShakeDetector` shake-to-roll die for **Tera Cap** stamp rarity, paired with long-press haptic stamping).
- AI usage is strictly **text generation** (narration and short archive notes) to conserve tokens; no photos are sent to LLM Vision.
- Live outcomes are decided by the server (with an explicit debug-only offline demo mode per `docs/adr/0001-debug-demo-and-live-boundary.md`). No API keys in the app.
- Fallbacks are built-in: non-AR 2D mode, sketch fallback when camera is unavailable, tap-to-roll, and bundled local narration when AI is offline.
- Four-week build by a 2-person student team (`Anggota A` & `Anggota B`), scoped tightly to 2 Surabaya chapters (*Bung Tomo* & *Sura–Baya*).

## Brand Commitments

- **Art style: pixel art / postal heritage 2D.** Character sprites drawn at 32×32 to 64×64 px, rendered with nearest-neighbor filtering (`FilterQuality.None`), paired with a warm postal postcard palette:
  - **Paper Cream (`#F4E8CE`)**
  - **Deep Ink (`#20333D`)**
  - **Stamp Red (`#A23A35`)**
  - **Map Green (`#49766B`)**
  - **Winged Stamp Gold (`#C8963E`)**
- **Tone: semi-playful, warm, and slightly mysterious.** The fog antagonist (*Sang Lupa*, *Halimun*) fades letters and resists stamps, but there are **no ghosts, gore or horror**.
- Heroes are always portrayed respectfully with cited sources. Humor comes from the **Burung Pos** mascot.
- Indonesian-first copy using consistent terms from [GLOSSARY.md](GLOSSARY.md) (*Lelana*, *Kantor Pos Halimun*, *Surat*, *Pengamatan*, *Jejak Aksara/Bentuk*, *Tera Cap*, *Kartu Pos*, *Album*, *Papan Arsip Bersama*).

## Evidence on Hand

Working M1 & M2 Android foundation (`android/`), unit & instrumentation test evidence (`docs/evidence/`, `docs/test-results.md`), production blueprint (`docs/BLUEPRINT.md`), data contract (`docs/data-contract.md`), and bilingual proposals (`idea-id.md`, `idea-en.md`).

## Product Principles

- Every sensor and feature must play an active role in the core loop, not decorate.
- A tight 2–4 minute core loop (`MAP → ARRIVED → ENVELOPE → OBSERVE → STAMP → CARD`) beats many rough systems.
- Fair play & token efficiency: on-device image verification (0 AI tokens), server-authoritative live rolls.
- Respect for the history and culture it represents.

## Accessibility & Inclusion

- Tap alternatives for every motion input (tap-to-roll alongside shake, sketch fallback alongside camera).
- 48 dp touch targets; Compose typography that scales with system font size; stamp rarity distinguished by shape, label and color.
- Respect system settings for reduced motion and disabled haptics.
- Readable outdoors: high-contrast ink-on-cream postal UI.
