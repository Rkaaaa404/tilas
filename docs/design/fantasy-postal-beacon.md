# Fantasy postal beacon

> **Digantikan (3 Desember 2026)** oleh [ADR-0004](../adr/0004-pixel-art-direction.md): aset dunia kembali ke pixel art. Dokumen ini disimpan sebagai riwayat.


2026-12-02 — B presentation work, on top of Rayka's MapLibre map.

The chosen small slice is an original floating postal beacon shared by map markers and catalog cards. An alternative of separate 3D landmark models would require a larger asset and renderer pipeline; this slice uses transparent 2D billboards in the existing renderer.

The generated source is `art/source/postal-beacon-generated.png`; `scripts/normalize_postal_beacon.py` crops transparent margins and scales to 128 × 160 with real alpha. Runtime PNG: 23,671 bytes. The illustration uses a cream display, red postal roof, teal mist, floating moss island and gold seal. It is a painted miniature, not a strict limited-palette pixel sprite.

Generation: OpenAI built-in imagegen, 2026-12-02. Brief: one original Indonesian fantasy postal beacon, three-quarter miniature, transparent background, blank central parchment panel for a runtime category glyph; warm cream, teal, terracotta and gold; no text, characters, religious figures, Pokémon imagery or geographic claim. No paid runtime API is introduced.

`fantasyLandmarkBitmap` overlays the existing category glyph, an envelope/check badge, selection ring and fog opacity. Map and Compose use this same renderer. The twelve category glyphs are variants of one foundation, not twelve separately authored landmarks. At 96 map state textures the raw RGBA budget is approximately 7.5 MiB, excluding engine copies. Native renderer tests check category/state distinctions and alpha. Source normalization is reproducible.

Acceptance on a phone: install debug, choose Demo, open the map, zoom into a landmark, select it, complete a letter and reopen the app. Verify the green check and Album persist, the gold selection ring is visible, markers do not obscure nearby targets, and the same category appears in the exploration tray. Check both a small screen and landscape. MapLibre's SurfaceView is absent from Compose screenshot captures; use adb screencap or a physical screenshot for the complete map.

Remaining: unique landmark silhouettes, animated world props, a player avatar and music are not delivered by this asset. This is not a 3D AR model. GPS accuracy, safe access, observation details and camera/AR performance still require field validation; all bundled Surabaya points remain unsurveyed Demo fixtures.

Validation result (code b560e97): local assembleDebug, testDebugUnitTest (42 tests), lintDebug and assembleDebugAndroidTest passed. CI Android build 46917698820 and backend 46917698809 passed; device acceptance 46917677616 passed all 27 tests on API 35 emulator. Inspected 05-wilayah-empty.png and 03-sheet.png from that run: beacon/category/badge visible, no rectangular asset background. Full map surface is black in Compose captures and remains unverified visually. No physical device was attached. Evidence downloaded to ignored docs/evidence/fantasy-b560e97/.
