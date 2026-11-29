# Asset alignment · 29 November 2026

Target: the existing postal_courtyard illustration, explicitly selected by the user. Warm cream sunlight, ink outline, teal foliage/wings, brick-red postal accents, restrained gold. Original generated art, not photographs or surveyed geography.

Two implementation shapes: duplicate card designs independently in Compose/export, or share one Canvas stamp and exported card renderer. Chosen: shared artwork; native text remains available beside raster cards for accessibility. No Room/navigation rewrite. A keeps ownership of AR placement, photo capture and persistence integration.

Delivered family:
- Postbird: 32×32 per frame, three frames, 96×32 sheet, at most 32 RGBA colors, binary alpha. Bottom-center pivot (16,30), baseline 30. Generated cell positions drifted; normalized using feet alignment. Manifest describes idle blink and one-shot celebration at 4 fps. Compose consumes the actual sheet/manifest with nearest filtering; animation pauses with lifecycle and respects disabled system animators.
- Four Demo observation illustrations: 640×320 in drawable-nodpi, sign/pillar/flow/edge. Generated blank sign gets real native SURABAYA text. Landing moved to nodpi too, avoiding density-based memory inflation.
- Twelve stamp combinations: four native geometric motifs × three variants. Shared Canvas function draws the UI and JPEG. Bronze inverted motif + arrow, silver neat, gold wings; text identifies every state.
- 320×200 postcard renderer now accepts IllustratedSketch while retaining the existing Sketch/Photo inputs and function signature. The displayed card is this JPEG renderer's output. Input bitmaps remain caller-owned. Album still persists the existing Room card; file-path integration remains A's task.

S2 handoff: content/sprites/postbird.json + postbird.png. This delivers a mascot sheet and concrete manifest; it does not implement ARCore, historical hero sprites, Sura–Baya, fog or floor shadows. No historical figure is invented before source review.

Validation: asset_report exact dimensions/alpha/palette, preview sheets inspected at nearest scale, Python manifest tests, 12 Android rendered-card outputs, portrait journey and large-font landscape journey with process restarts. See test-results-art.md for actual results (do not infer a pass from this plan).
