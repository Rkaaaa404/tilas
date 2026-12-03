# Letter delivery transition — 3 December 2026

Presentation-only 1.8 second transition after Terima surat, shared by AR and 2D fallback. The existing onOpen callback still opens dialogue and owns progression. No capture state, GPS gate, evidence or Room data changes.

Use the existing illustrated keeper/Postbird rather than generating a video. The character eases in; a code-drawn envelope moves toward the viewer. Soft paper/sage background, no camera shake or flashing. Skip remains accessible at >=48dp; disabled system animations bypass the transition. One completion guard handles automatic completion and repeated skip taps. Compact landscape layout reduces the envelope size.

This animates 2D layers, not a rigged 3D character or articulated hand. Character art remains interim pending the pastel 3D direction. Replacing the AR composable disposes its existing scene before delivery; verify repeated accept/close on an AR-capable physical phone, plus landscape, large font and animation scale zero. Emulator tests cover reduced motion, callback-once behaviour and the complete letter journey. Physical pacing/AR teardown validation remains pending.

Validation on 136cb92: Android CI 47003264949 build/unit tests/lint passed; backend CI 47003264922 passed; API35 device acceptance 47003261218 passed 30 tests. Emulator animations are disabled, so this verifies reduced-motion and gameplay continuity, not the visual pacing of the animated transition. Physical AR and motion review remain pending.
