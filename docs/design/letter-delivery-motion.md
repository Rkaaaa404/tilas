# Letter delivery transition — 3 December 2026

Presentation-only 1.8 second transition after Terima surat, shared by AR and 2D fallback. The existing onOpen callback still opens dialogue and owns progression. No capture state, GPS gate, evidence or Room data changes.

Use the existing illustrated keeper/Postbird rather than generating a video. The character eases in; a code-drawn envelope moves toward the viewer. Soft paper/sage background, no camera shake or flashing. Skip remains accessible at >=48dp; disabled system animations bypass the transition. One completion guard handles automatic completion and repeated skip taps. Compact landscape layout reduces the envelope size.

This animates 2D layers, not a rigged 3D character or articulated hand. Character art is the pixel Penjaga/Burung Pos ([ADR-0004](../adr/0004-pixel-art-direction.md)). Replacing the AR composable disposes its existing scene before delivery; verify repeated accept/close on an AR-capable physical phone, plus landscape, large font and animation scale zero. Emulator tests cover reduced motion, callback-once behaviour and the complete letter journey. Physical pacing/AR teardown validation remains pending.

Validation on 136cb92: Android CI 47003264949 build/unit tests/lint passed; backend CI 47003264922 passed; API35 device acceptance 47003261218 passed 30 tests. Emulator animations are disabled, so this verifies reduced-motion and gameplay continuity, not the visual pacing of the animated transition. Physical AR and motion review remain pending.

## Cinematic audio pass — 3 December 2026

The scene now lasts 4.2 seconds with a linear master timeline: first 20% character arrival; 30–85% envelope approach; last 12% cream dissolve into dialogue. The existing courtyard art drifts/zooms behind a soft cream veil. This is an in-app 2D motion scene, not a prerecorded video or a 3D skeletal animation.

Original locally synthesized chime/pad cue: scripts/make_delivery_audio.py, raw/letter_delivery.wav (mono PCM16 22050Hz, 4.2s, measured peak 0.264; player gain 0.45). No external samples, licensing dependency or network. Sound preference persists in tilas-presentation. Only a RESUMED scene requests transient audio focus; pause/skip/dispose release it. Focus denial leaves visuals playable without sound; focus loss stops the cue. Animation pauses while backgrounded and audio resumes at its timeline offset when foregrounded. Disabled motion skips both cue and transition.

Physical review still needed: perceived loudness on speaker/headphones, interruption by calls/other audio, Home/resume during delivery, repeated skip, AR-to-delivery teardown, portrait/landscape and motion comfort. Emulator tests cannot establish audiovisual quality.

Validation on 3696308: Android CI 47004846329 build/unit tests/lint passed; backend CI 47004846313 passed; API35 device acceptance 47004847693 passed all 31 tests. Evidence downloaded to docs/evidence/cinematic-3696308/. Emulator animation scale is zero: these results verify reduced-motion flow, preference persistence and audio decoding/release, not perceived sound quality or animated synchronization.
