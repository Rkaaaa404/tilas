# Product

> Brand, users, and accessibility for UI work (read by `impeccable`). Scope, flow, and status live in [docs/BLUEPRINT.md](docs/BLUEPRINT.md); terms in [GLOSSARY.md](GLOSSARY.md); fixed rules in the `tilas` skill.

## Platform

android

## Stack

Kotlin, Jetpack Compose (Material 3 + custom postal theme), MapLibre Native with a tilted OpenFreeMap paper-diorama style, Room. Planned and in-progress parts are tracked in the blueprint.

## Users

Indonesian Gen Z and students in Surabaya (including the ITS Sukolilo campus community) who play on mobile and walk around city landmarks and campus spots. For the course: the lecturer and classmates at the final demo (indoors using debug location simulation, plus outdoor field evidence).

## Product Purpose

A location-based cultural map explorer (*Tilas · Kantor Pos Halimun*): Surabaya is covered in *Halimun* fog per kecamatan, and players (**Lelana**) walk to real landmarks, talk with the **Burung Pos** mascot or a landmark's **Penjaga**, observe one real detail, shake their phone for **Tera Cap**, and capture the landmark as a two-sided **Kartu Pos**. Each capture lifts the fog.

## Positioning

Unlike global location-based games (foreign content) and Indonesian folklore games (almost all horror), this is **playful, non-horror cultural geocaching**, rooted in Surabaya/Indonesian history and legends, combining physical observation, tactile postcard stamping, and a community postcard archive.

## Operating Context

Outdoors in daylight, one-handed, walking, often on mid-range Android phones with variable GPS accuracy and mobile data. Also indoors in a classroom demo with simulated location (`tilas-demo.db`).

## Constraints that shape the UI

- Two-person student team; one semester. Every screen has a fallback that keeps the loop playable (sketch instead of camera, 2D instead of AR, tap instead of shake).
- Demo points are unsurveyed OSM snapshots: copy must never read as navigation advice.

## Brand Commitments

- **Target art direction (user steering, 3 Dec 2026): pastel stylized 3D / postal heritage.** World characters and major interactive props should have real volume, rounded readable silhouettes, matte surfaces and restrained detail. UI and postcards remain 2D. Preserve warm paper backgrounds and readable dark text; use softer cream, sage, muted terracotta and pale gold on world materials. Avoid glossy realistic metals and saturated painted assets that clash with the UI.
- **Implementation status:** the current map has 3D building extrusions, but character and landmark PNGs remain 2D billboards. Generated illustrations are interim assets/reference, not completion of the 3D target. The old 32–64px sprite direction is superseded for new world art. Validate one actual 3D character and one prop in runtime before producing a full family; retain the playable 2D fallback.
- Existing accessible UI palette (do not lighten text merely to make it pastel):
  - **Paper Cream (`#F4E8CE`)**
  - **Deep Ink (`#20333D`)**
  - **Stamp Red (`#A23A35`)**
  - **Map Green (`#416A5E`)**, darkened from `#49766B` on 1 Dec 2026 for ≥4.5:1 on cream
  - **Winged Stamp Gold (`#C8963E`)**
- **Tone: semi-playful, warm, and slightly mysterious.** The fog antagonist (*Sang Lupa*, *Halimun*) fades letters and resists stamps, but there are **no ghosts, gore or horror**.
- Heroes are always portrayed respectfully with cited sources. Humor comes from the **Burung Pos** mascot.
- Indonesian-first copy using consistent terms from [GLOSSARY.md](GLOSSARY.md) (*Lelana*, *Kantor Pos Halimun*, *Surat*, *Pengamatan*, *Jejak Aksara/Bentuk*, *Tera Cap*, *Kartu Pos*, *Album*, *Papan Arsip Bersama*).

## Evidence on Hand

The running Demo (`android/`), the FigCraft wireframe (`design/tilas-wireframe.figcraft`), and device screenshots referenced from `docs/test-results.md`.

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
