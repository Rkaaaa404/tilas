# Product

> Status: **draft, taken from the proposal (`idea-en.md`) and the team's stated preferences.** Not yet confirmed through an `impeccable init` interview. Run `/impeccable init` to confirm or correct each section before the first visual-design pass. Items marked *(inferred)* weren't stated directly.

## Platform

android

## Stack

Kotlin, Jetpack Compose (Material 3 for non-game screens), ARCore via SceneView, MapLibre or osmdroid with OpenStreetMap tiles, Fused Location Provider, CameraX, Retrofit, Room. The backend (FastAPI / Supabase / Firebase Functions) proxies a text + vision AI model.

## Users

Indonesian Gen Z and students (target audience in the proposal) who play on mobile and are willing to walk around their city. For the course: the lecturer and classmates at the final demo (often indoors, using location simulation).

## Product Purpose

A location-based AR adventure that brings Indonesian historical heroes and regional legends back into real places. Players walk to real streets, monuments and nature spots, meet the figures as pixel-art sprites in AR, and restore their stories. The aim is to make culture and history engaging in a short, mobile, outdoor format.

## Positioning

Unlike global location-based games (foreign content) and Indonesian folklore games (almost all horror), this is **playful and non-horror**, rooted in Indonesian history and legends, with AI narration that adapts to the real place.

## Operating Context

Outdoors in daylight, one-handed, walking, often on mid-range Android phones with variable GPS accuracy and mobile data. Also indoors in a classroom demo with simulated location.

## Capabilities and Constraints

- Gameplay uses GPS (geofence ~30–50 m), the camera (AR + real-world observation capture verified on-device via OCR/edge/sharpness analysis, compressed & watermarked as a Tilas Postcard for the album and shared location archive) and the accelerometer (shake-to-roll dice for stamp rarity, paired with haptic stamping). AI usage is focused on text generation (narration and dialogue) to conserve tokens.
- Outcomes are decided by the server. No API keys in the app.
- Fallbacks are required: non-AR 2D mode, tap-to-roll, prepared narration when AI fails.
- Four-week build by a 3–4 person student team, so scope must stay small.

## Brand Commitments

- **Art style: pixel art / semi-pixel 2D.** Sprites drawn at roughly 64–128 px, rendered with nearest-neighbor filtering, plus soft modern lighting and particles. The same sprites appear on the map, in the UI and in AR.
- **Tone: semi-playful, with a light edge of menace.** The fog antagonist (*Sang Lupa*, *Halimun*) can feel eerie, but there are **no ghosts, gore or horror**.
- Heroes are always portrayed respectfully. Humor comes from a mascot/companion.
- Indonesian-first copy (game terms such as *Lelana*, *Kisah Pahlawan*, *Legenda*, *Pusaka*, *Sesaji*). English is secondary *(inferred)*.

## Evidence on Hand

The proposal with market and culture data and its references (`idea-en.md`, `idea-id.md`). No screens, mockups or assets exist yet.

## Product Principles

- Every sensor and feature must change an outcome, not decorate.
- A tight core loop (walk → encounter → duel → reward) beats many rough systems.
- Fair play: the client never decides results.
- Respect for the culture it represents.

## Accessibility & Inclusion

- Tap alternatives for every motion input (shake, move-to-dodge).
- 48 dp touch targets on non-game screens; legible pixel fonts with a non-pixel fallback for long text *(inferred)*.
- Respect the system settings for reduced motion and disabled haptics.
- Readable outdoors: high-contrast HUD *(inferred)*.
