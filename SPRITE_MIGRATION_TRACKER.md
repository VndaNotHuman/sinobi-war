# SINOBI Sprite Migration Tracker

This tracker is based on the current `GameData.characters` declarations in `GameData.kt` on `main`.
The source currently contains **36 character names**, not 35. Do not remove or silently rename entries during the art migration.

## Locked visual direction

- Side-view 2D fighting-game sprites.
- Keep Eza's readable stickman-like silhouette and proportions, but add character-specific anime details.
- Distinct hair/headband/face, costume layers, gloves, footwear, weapons and accessories.
- Consistent outline weight, shading, cell size, feet baseline and transparent padding.
- Preserve each character's own palette. No permanent global tint.
- Keep VFX as separate runtime effects wherever possible.

## Runtime animation contract

Each character must eventually provide: `idle`, `run`, `jump`, `crouch_block`, `punch`, `kick`, `skill_1`, `skill_2`, `skill_3`, `ultimate`, `hitstun`, and `defeat`.

Do not enable a character's sprite set until dimensions, frame counts, alpha transparency, frame alignment, facing flip, and all required animation keys have been validated. Keep the segmented rig as fallback until then.

## Roster and status

Status values: **Existing** = source asset/path already exists; **Draft** = visual exploration only, not wired into the game; **Pending** = not migrated.

| # | Character | Status |
|---:|---|---|
| 1 | Naruto | Draft — first visual exploration only; not a runtime-ready sheet |
| 2 | Sasuke | Pending |
| 3 | Sakura | Pending |
| 4 | Kakashi | Pending |
| 5 | Obito | Pending |
| 6 | Madara | Pending |
| 7 | Hashirama | Pending |
| 8 | Tobirama | Pending |
| 9 | Minato | Pending |
| 10 | Jiraiya | Pending |
| 11 | Tsunade | Pending |
| 12 | Orochimaru | Pending |
| 13 | Itachi | Pending |
| 14 | Pain | Pending |
| 15 | Konan | Pending |
| 16 | Kisame | Pending |
| 17 | Deidara | Pending |
| 18 | Hidan | Pending |
| 19 | Kakuzu | Pending |
| 20 | Sasori | Pending |
| 21 | Gaara | Pending |
| 22 | Rock Lee | Pending |
| 23 | Neji | Pending |
| 24 | Hinata | Pending |
| 25 | Shikamaru | Pending |
| 26 | Might Guy | Pending |
| 27 | Kaguya | Pending |
| 28 | Boruto | Pending |
| 29 | Sarada | Pending |
| 30 | Mitsuki | Pending |
| 31 | Kawaki | Pending |
| 32 | Himawari | Pending |
| 33 | Shisui | Pending |
| 34 | Killer Bee | Pending |
| 35 | Eza | Existing — current sprite-sheet path is implemented; use as style/proportion reference |
| 36 | Temari | Pending |

## Migration sequence

1. Finish Naruto's production sprite sheets and validate the runtime contract.
2. Build Sasuke next, then migrate the remaining roster in source order.
3. Add a stable `CharacterId`-keyed sprite registry; never dispatch by display name.
4. Keep segmented rendering as fallback per character until their complete set passes validation.
5. Test idle/combat/skill/ultimate, both facing directions, hit flash, skins, VFX, and device performance.

## Important scope note

A generated concept image is not automatically a game-ready sprite sheet. It must be sliced into consistent cells, have a genuinely transparent background, be checked for frame alignment, stored in the Android assets/resources location expected by the loader, and wired into the renderer before it can be marked complete. Never mark a character migrated merely because a concept image exists.
