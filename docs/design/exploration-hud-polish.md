# Exploration HUD polish — 2 December 2026

> Status (3 Desember 2026): tray dan vignette masih berlaku. Gaya kabut kini ditentukan `RegionLook` (kabut abu 42%, wilayah terbuka hijau berbingkai tebal), bukan opasitas 0.38 di bawah.

Based on main 23cfe29 and the user's Pokémon GO map reference. Keep the original Tilas postal/pixel direction. No copied Pokémon assets.

Two options: rebuild HomeScreen and camera/navigation state, or add a stateless catalog tray to the existing map. Choose the latter: GameState and ArrivalGate remain authoritative; selecting a suggestion only invokes existing selection/camera callbacks. No new persistence, teleport or encounter state.

Changes: thinner top vignette; fog opacity 0.38 instead of 0.8 so roads remain visible; horizontal suggestions show up to five uncaptured landmarks, sorted by last position when available. Without a fix the label says choices, not nearby. Simulated positions are labelled. At heights below 480 dp the tray is hidden to preserve map space; Wilayah remains available. Existing marker assets are reused. Completed landmarks disappear from suggestions unless the whole catalog is completed, when cards can be revisited.

Ownership: B presentation only. Small HomeScreen/DioramaMap integration patches; no changes to A's AR, camera, ViewModel, Room, content schema or live outcomes. Work stays on codex/b-exploration-hud for review, not main. The old map-first WIP stash is not applied.

This is a HUD iteration, not full Pokémon GO parity. Human player avatar, richer landmark artwork, audio and motion capture validation remain separate work. Native MapLibre visual evidence needs device screencap; Compose capture alone cannot show its surface.
