# World miniature family — 2026-12-02

> **Digantikan (3 Desember 2026)** oleh [ADR-0004](../adr/0004-pixel-art-direction.md): aset dunia kembali ke pixel art. Dokumen ini disimpan sebagai riwayat.


Four new silhouettes extend the postal beacon: garden/tree, arched bridge, postal signal tower and archive building. Shared miniature palette and upper-left lighting; 2D transparent billboards for native Android MapLibre and Compose, not 3D AR models or accurate replicas of surveyed sites.

Chosen over recolouring the beacon: silhouette differences remain visible at map scale. Garden maps to taman; bridge to jembatan; tower to monumen/menara; archive to gedung/museum/stasiun/pasar. Other categories retain the beacon. Runtime category medallions preserve the finer category distinction. No extra fake map locations are added.

Generated with built-in imagegen using postal-beacon-generated.png as style reference. Prompt: exactly four isolated miniatures in a transparent 2x2 grid; magical garden with tree and postbox, red bridge over turquoise stream, cream/red postal lantern tower, cream archive with red roof and teal door. Preserve cream/teal/terracotta/gold palette, floating moss rocks, mist and upper-left light. Exclude text, religious buildings, people and Pokémon imagery. Source retained in art/source/world-family-generated.png.

Normalization: scripts/normalize_world_family.py slices quadrants, finds bounds ignoring alpha <=16 specks, scales proportionally and aligns bottom at y156 on 128x160 RGBA. Budget <=48 KiB per asset. All four passed asset_report size/alpha checks and native-size contact-sheet inspection. Manifest records paths and provenance. This painted family is not palette-limited pixel art.

Native testing covers decoding all five foundations, distinct silhouettes, category overlays and progress states. Verify map overlap, category legibility, selection and completion on a physical phone; Compose screenshots omit the MapLibre surface. Unique ship/stadium/water assets, avatar, world animation and music remain outstanding.

Validation on 25fe0a0: local assembleDebug/testDebugUnitTest/lintDebug/assembleDebugAndroidTest passed; 42 Android unit tests and 42 backend tests passed. Device acceptance 46922248858 passed 28 tests on API 35 emulator. Inspected runtime 05-wilayah-empty.png: archive/tower/category medallions render correctly. Evidence in ignored docs/evidence/world-25fe0a0/. Physical phone map performance is still pending.
