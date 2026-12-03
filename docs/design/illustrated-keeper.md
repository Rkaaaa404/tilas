# Illustrated Penjaga — 2026-12-02

> **Digantikan (3 Desember 2026)** oleh [ADR-0004](../adr/0004-pixel-art-direction.md): aset dunia kembali ke pixel art. Dokumen ini disimpan sebagai riwayat.


The user's physical AR screenshot showed the old code-grid Penjaga, not the generated map art. This change replaces that character input in EnvelopeScene, the 2D fallback and DialogueScreen with keeper_halimun.png. Shared neutral delivery pose for all keepers; individual keeper identities and dialogue moods do not yet have separate illustrations. The postcard-map miniatures are unchanged.

Original fantasy postal lantern spirit, not a real person or religious figure. Built-in imagegen prompt: full-body friendly lantern courier, sculptural painted volume, teal helmet/tunic, terracotta cape, gold ornament, leather satchel, gloves offering sealed letter, boots, upper-left lighting, transparent background; no text, Pokémon imagery, pixel grid or religious symbols. A follow-up edit preserved the design and removed exterior halo/background. Both generated sources are retained in art/source/keeper-generated.png and keeper-cutout-generated.png. Selected cutout verified over checkerboard.

scripts/normalize_keeper.py trims alpha bounds and scales to 512x768 RGBA with feet at bottom and transparent horizontal margins. PNG 485415 bytes; uncompressed texture 1.5 MiB. Existing AR anchor, floor shadow, Y billboard, sampler and resource teardown remain unchanged. This is a detailed 2D billboard, not a rigged 3D character. No new SceneView API or paid runtime service.

Verify on the team's physical AR phone: install latest debug APK, enter a keeper landmark in Demo, place on a detected floor, inspect at 1.5–3m on light/dark backgrounds, walk sideways, check boots/shadow alignment, tracking recovery and repeated open/close. Compare fallback 2D and dialogue. Emulator tests cannot prove AR grounding or native Filament teardown on an AR-capable phone. Burung Pos is still the old sprite; unique keeper art, expressions and character animation remain pending.
