# Supplied game artwork

The game packages the following user-supplied artwork in `src/main/resources/sprites`. The original files and archives remain at the repository root.

| Game item | Source | Packaged file and selected region |
| --- | --- | --- |
| Yogi | `little-bear-idle.png`, `little-bear-walk.png` | Original 32 × 32 idle frame and four-frame walking sheet. |
| Ranger | `DetectiveFromTheFutur.rar`, `Idle/Idle_01.png` | `detective.png`; visible character at (23, 26), 15 × 22 pixels. |
| Tree | `SimpleTrees_By_Jestan.zip`, `Tree_SpriteSheet_Outlined.png` | `simple-trees.png`; pine at (288, 0), 64 × 128 pixels. |
| Golden basket | `golden-chest.png` | `golden-chest.png`; visible artwork at (30, 36), 138 × 130 pixels. The game continues to call this collectible a golden basket. |

Images are copied unchanged. `ParkSprites` selects the regions during loading, then centers and scales them within each tile, preserving their proportions. Nearest-neighbor interpolation keeps the pixel edges clear.

SimpleTrees is by Jestan. Its supplied Readme identifies the license as [Creative Commons Attribution-ShareAlike 4.0](https://creativecommons.org/licenses/by-sa/4.0/). The original notice is packaged as `simple-trees-license.txt`.
