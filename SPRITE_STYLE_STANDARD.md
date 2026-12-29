# Unified Detailed Stickman Sprite Standard

This document defines the visual and technical standard for migrating every SINOBI fighter to the same detailed stickman-style sprite system.

## Visual direction

- Keep the readable, simple stickman silhouette and side-view fighting-game proportions.
- Do **not** use blank line-only or featureless silhouettes: every fighter needs recognizable character details.
- Give each ninja their own hair silhouette, headband, face details, costume layers, gloves, footwear, weapons, and signature accessories.
- Use a consistent outline weight, shading approach, head/body ratio, and foot baseline across the roster.
- Keep character-specific palettes and materials. Do not apply one global purple tint to every frame.
- Preserve signature visual effects as separate VFX layers so they do not obscure the sprite.

## Sprite sheet contract

Use one sheet per fighter and animation, with a consistent frame grid and transparent background.

Required animation states:
1. idle
2. run
3. jump
4. crouch / block
5. punch
6. kick
7. skill 1
8. skill 2
9. skill 3
10. ultimate
11. hitstun
12. fall / defeat

All sheets for a fighter must share the same cell dimensions, origin, scale, and ground baseline. Frames must not drift or change apparent character size.

## Runtime requirements

- Resolve a fighter's sprite set by stable character ID, not by display name.
- Keep the current segmented renderer as a temporary fallback while a fighter's sprite set is incomplete.
- Apply hit flash as a temporary overlay/filter only while hit feedback is active; otherwise preserve the source sprite's original colors.
- Flip the sprite for facing direction without changing its feet anchor.
- Cache decoded sheets and avoid decoding assets during frame rendering.
- Validate every sheet for frame count, dimensions, transparent padding, and missing files before enabling it in the roster.

## Migration order

1. Establish and validate the sprite-sheet contract with Eza.
2. Build detailed sprite sheets for Naruto and Sasuke as the first roster pair.
3. Move the renderer to a character-ID-based sprite registry.
4. Migrate the remaining roster in batches, retaining the old renderer as a safe fallback.
5. Test every animation, facing direction, hit flash, skin, and VFX combination on device.

## Acceptance checklist

- [ ] All fighters share the same visual style and proportions.
- [ ] Each fighter remains individually recognizable from silhouette and costume details.
- [ ] No sprite is a plain featureless stick figure.
- [ ] No global tint destroys the character's costume colors.
- [ ] No animation frame jitters, clips, or changes scale.
- [ ] Every listed animation exists or intentionally falls back.
- [ ] Android build and in-game device tests pass.
