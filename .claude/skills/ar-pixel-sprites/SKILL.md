---
name: ar-pixel-sprites
description: "Render 2D pixel-art characters inside an ARCore/SceneView scene: textured sprite planes, nearest-neighbor filtering, flipbook sprite-sheet animation, billboard vs fixed facing, a floor shadow plane, and the non-AR 2D fallback. Use when building or debugging the AR encounter view, placing characters or the envelope on detected planes, or when sprites look blurry, wrongly scaled or wrongly lit."
---

# Pixel-art sprites in AR

Characters are flat 2D sprites standing in 3D space, not 3D models. This keeps asset production fast (`create-game-assets`), keeps one visual style across map, UI and AR, and lets the non-AR fallback reuse the same files.

> **API caution:** SceneView's Android API changes between major versions (node classes, material helpers, Compose vs View setup). **Check the version pinned in `libs.versions.toml` and read that version's docs and samples before writing code.** Treat the class names below as concepts, not exact signatures.

## The sprite plane

1. **Geometry:** a quad (two triangles) sized from the sprite's real-world height. A character is ~1.2–1.7 m tall; pick a pixels-per-metre constant once (e.g. a 96 px-tall sprite = 1.5 m) and use it everywhere so scale stays consistent.
   - Either build the quad in code (SceneView/Filament geometry helpers for your version), or export a 1×1 plane GLB from Blender with its origin at the **bottom centre** (feet on the floor) and scale it.
2. **Material:** unlit (lighting must not shade pixel art), with the sprite PNG as base colour and **alpha blending or alpha masking** on. Prefer alpha **mask** (cutout) for pixel art: crisp edges, no sorting problems between overlapping transparent planes.
3. **Sharp pixels:** set the texture sampler to **nearest-neighbor** for both min and mag filters and **disable mipmaps**. Linear filtering is the #1 cause of "blurry sprite". Use power-of-two or padded atlases with 1–2 px transparent gutters to avoid bleeding between frames.
4. **Placement:** hit-test on a detected horizontal plane and anchor the node there. Keep characters 1.5–3 m from the camera on first spawn. Too close clips; too far looks like a sticker.

## Facing

- **Billboard (Y-axis only):** every frame, rotate the node around world Y to face the camera position. Never tilt on X or Z, or the character leans when the phone looks down. Best default for characters.
- **Fixed:** the sprite stays where it was placed. Walking around it reveals that it's flat. Acceptable for props such as the envelope and signs.
- Flip the sprite horizontally (negate UV x or scale x) instead of drawing left and right variants.

## Flipbook animation

- Pack frames in a sprite sheet (one row per animation, such as idle and celebrate; 4–8 frames each) with a JSON manifest from `create-game-assets`.
- Animate by **changing the UV offset/scale** per frame (a material parameter), not by swapping textures. Swapping re-uploads to the GPU and stutters.
- Drive frames from a frame clock (e.g. 8–12 fps for pixel art), independent of render fps.
- `game-feel` effects (hit flash, squash) are also material parameters or node scale. Keep them short.

## Shadow

- A second quad lying flat on the plane under the feet: a soft dark ellipse (or the sprite silhouette squashed and darkened) at ~30–40% opacity, slightly above the plane (≈1 mm) to avoid z-fighting.
- The shadow sells "standing on the floor" more than any other effect. Ship it in the first AR ticket.

## Performance and robustness

- Few nodes. Reuse sprite nodes instead of creating and destroying them (`compose/references/performance.md` for the Compose overlay side).
- Pause animation and hit-testing when tracking is lost, and show a "move your phone slowly" hint. Resume on regained tracking.
- AR is opt-in: the scene starts in 2D, and ARCore availability (`ArCoreApk.checkAvailability`) is checked only when the player turns the AR switch on. If it's unsupported or not installed, stay in 2D and say why; don't jump to the Play Store.

## Non-AR fallback (same assets)

- Camera preview (`camerax`) or a static background with the sprite drawn on a Compose `Canvas` using `FilterQuality.None` (nearest) and the same sprite sheet and manifest.
- The game logic and UI overlay are identical. Only the rendering surface changes.

## Verify on device

- [ ] Sprite edges are pixel-crisp at 0.5 m and 3 m (screenshot both).
- [ ] Feet stay on the floor while walking around (billboard only rotates on Y).
- [ ] The shadow is visible on light and dark floors.
- [ ] Animation runs at the intended fps with no stutter on the slowest team phone.
- [ ] The fallback mode shows the same character with the same animation.
