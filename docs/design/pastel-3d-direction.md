# Pastel 3D direction — 3 December 2026

> **Digantikan (3 Desember 2026)** oleh [ADR-0004](../adr/0004-pixel-art-direction.md): aset dunia kembali ke pixel art. Dokumen ini disimpan sebagai riwayat.


User steering, incorporating Rayka's feedback: the saturated, detailed painted assets clash with the soft postal UI. New world work should target coherent pastel stylized 3D. This supersedes the old pixel-sprite art direction for world assets, not the gameplay/data contracts.

Two approaches: continue painted billboards with adjusted colours, or create actual volumetric assets. The latter matches the requested world experience. Existing PNGs remain interim art/reference so the playable loop is preserved; recolouring them would not make them 3D.

Visual locks: cream, sage/teal, muted terracotta, pale gold; matte materials, broad soft shading, rounded silhouettes, minimal ornament. Keep UI text dark for outdoor contrast. Retain original postal lantern spirit and local cultural guardrails. UI controls, labels and postcards remain 2D; small particles may use transparent planes. Characters and primary interactive world props require depth and a convincing side/rear view.

Implementation sequence:
1. Build one original low-poly postal character and one postal prop as real glTF/GLB assets, with reproducible source and provenance. Inspect front, side and rear, scale and ground pivot.
2. Validate the character in existing SceneView AR, preserving anchors, tracking lifecycle, fallback and letter callbacks. Test on the team's physical AR phone before claiming acceptance.
3. Prove one geographic 3D prop in the world map renderer. The existing MapLibre SymbolLayer only consumes flat icons; replacing its PNG with a GLB is not sufficient. Prototype model rendering/camera alignment separately before rolling it across the catalog.
4. Expand the approved family, then motion and audio. Render 2D portraits/fallback art from the same approved model/style to avoid divergent identities.

No engine migration is decided here. Continue the free stack and preserve A's gameplay code. Model production, renderer integration and physical acceptance are still pending; automated UI tests cannot establish visual parity with Pokémon GO.
