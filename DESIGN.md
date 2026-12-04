---
name: Yogi Bear
description: A simple desktop picnic game with a park trail-map palette.
colors:
  paper: "#f5f1e1"
  ink: "#214130"
  grass: "#c2d39d"
  grass-alternate: "#bcce97"
  entrance: "#f1e2ad"
  protection: "#fae78d"
  ranger-outline: "#a4402a"
  divider: "#738964"
  pause-veil: "rgba(23, 45, 34, 0.843137)"
typography:
  title:
    fontFamily: "System default (Label.font)"
    fontSize: "32px"
    fontWeight: 700
  display:
    fontFamily: "System default (Label.font)"
    fontSize: "36px"
    fontWeight: 700
  statistic:
    fontFamily: "System default (Label.font)"
    fontSize: "23px"
    fontWeight: 700
  statistic-label:
    fontFamily: "System default (Label.font)"
    fontSize: "11px"
    fontWeight: 400
  body:
    fontFamily: "System default (Label.font)"
    fontSize: "12px"
    fontWeight: 400
  control-label:
    fontFamily: "System default (Label.font)"
    fontSize: "13px"
    fontWeight: 700
  overlay-body:
    fontFamily: "System default (Label.font)"
    fontSize: "15px"
    fontWeight: 400
rounded:
  ranger: "3px"
  entrance: "4px"
spacing:
  dialog-inset: "8px"
  dialog-gap: "12px"
  page-inset: "28px"
components:
  game-panel:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    width: "900px"
    height: "810px"
  statistic:
    textColor: "{colors.ink}"
    typography: "{typography.statistic}"
  basket: {}
  tree: {}
  entrance:
    backgroundColor: "{colors.entrance}"
    rounded: "{rounded.entrance}"
  ranger:
    rounded: "{rounded.ranger}"
  board-overlay:
    backgroundColor: "{colors.pause-veil}"
    textColor: "{colors.paper}"
    typography: "{typography.display}"
---

# Design System: Yogi Bear

## Overview

**Creative North Star: "Park trail map"**

A quiet cream surround and forest ink frame a simple, readable park board. Olive checkerboard tiles distinguish discrete movement; supplied pixel-art trees, rangers and golden baskets sit beside simple Graphics2D mountains and state markers.

The supplied bear, detective, SimpleTrees and chest artwork provide the character and scenery detail. All text follows the current system look and feel’s default font. Standard Swing menus and dialogs preserve native behavior.

**Key Characteristics:**

- Natural map colors with gold collectibles.
- A dominant, centered tile board with visible keyboard guidance.
- Crisp supplied sprites beside simple mountain and state-marker shapes.
- Native Swing menus, input and score dialogs.

## Colors

Warm paper, forest ink and restrained olive tiles establish the map; gold marks rewards and a red outline marks danger. The frontmatter records reused colors and state colors, not every local illustration detail.

### Primary

- **Ink:** title, metrics, instructions and entrance outline.

### Secondary

- **Grass / Grass Alternate:** alternating traversable squares, with a quiet value difference.

### Tertiary

- **Sprite colors:** the supplied PNG artwork owns the tree, detective and golden basket colors; these are not separately redrawn or recolored.
- **Entrance:** permanent pale tile with a dark outline.
- **Protection:** pale gold disc behind the bear, accompanied by a written safety message while active.
- **Ranger Outline:** danger boundary around each ranger’s tile.

### Neutral

- **Paper:** panel ground, mountain snow and overlay text.
- **Divider:** thin header separator.
- **Pause Veil:** translucent dark green over the board.

**The Readable Hazard Rule.** Identify rangers by their outlined tile and figure as well as color.

## Typography

All UI text uses the default font provided by the system Swing look and feel. `GamePanel` reads `UIManager.getFont("Label.font")` and derives only size and weight; it never names a font family. Menus, dialogs, tables and input fields retain their standard look-and-feel fonts. The selected family therefore follows the environment where the application runs.

The size ramp remains title (32), overlay heading (36), statistic value (23), overlay explanation (15), bold movement prompt (13), ordinary guidance (12), and statistic label (11). The former header subtitle is removed. Frontmatter uses px for token notation; the implementation uses Java font sizes and `deriveFont`.

## Layout

The preferred panel is (900 × 810), producing the captured (900 × 833) surface including its menu. The JFrame minimum is (810 × 790); operating-system window decorations can affect outer measurements. The board contains 19 columns and 15 rows. Tile size is the integer minimum of `(panelWidth - 48) / columns` and `(panelHeight - 180) / rows`. The board is horizontally centered at panel y (112). At the preferred panel size this yields (42px) squares and a (798 × 630) board. There are no responsive breakpoints or scrolling.

The header uses roughly (28px) side insets, a divider at y (85), and guidance at y (103). Footer guidance sits (19–38px) above the bottom. These are explicit drawing coordinates rather than a generalized spacing scale. The score dialog uses (8px) padding, a (12px) gap, a preferred (540 × 230) table viewport and (25px) rows.

## Elevation & Depth

The game drawing is flat: no custom shadows, gradients or raised cards. Sprite silhouettes and shape overlap distinguish terrain. The bear is drawn after rangers and terrain. Pause and game over lay a translucent veil over the board, keeping its layout visible beneath centered paper-colored text. Native Swing chrome can have its own theme-provided depth.

**The Board State Rule.** Dim only the board for pause and game over; keep the surrounding status and keyboard guidance visible.

## Shapes

Use square checkerboard cells and simple triangular mountains. Trees, golden baskets and ranger figures are supplied PNG sprites. `ParkSprites` centers them with three pixels of tile padding and preserves their proportions. The pine is selected from the outlined SimpleTrees sheet, the detective from its idle frame, and the golden basket from the supplied chest image. Source images are unchanged. See [asset credits](docs/ASSETS.md).

Ranger boundaries have (6 × 6) round-rectangle arcs and entrance markers have (8 × 8) arcs, both with a (2px) outline. The protection marker is a filled disc inset (2px) from its cell.

## Components

### Status header and keyboard guidance

A title at left and four labeled values at right provide a stable reading order. Remaining basket count and the current safety instruction sit above the board. The footer permanently explains movement and pause. Its right-aligned instruction reads “Collect all golden baskets to proceed to next park.” and is positioned using the current font metrics. Metrics use digits and words rather than decorative glyph icons.

### Park board and collectibles

Terrain and golden baskets are clipped to each tile. Golden chest artwork represents the collectible, which remains named golden basket throughout the UI. Trees and mountains block movement. The entrance has a permanent outlined pale tile. Rangers use the detective sprite inside a red outlined tile.

### Bear and protection

Use the supplied (32px) idle and walking sprite sheets. Frames advance every (120ms), using the sheet width to determine frame count. Draw at integer `tileSize * 3 / 2`, bottom-aligned to the cell, with nearest-neighbor interpolation. Mirror horizontally only when facing left. Walking follows held movement input during active play, including when a held move meets an obstacle. Idle frames also animate, and the animation clock continues while paused. Protection adds a pale disc behind the bear and changes the header guidance for the model’s two-second safety period.

### Pause and game over

Pause centers “Paused” and a resume instruction on the dimmed board. Game over uses “The picnic is over” and a restart instruction before native name entry appears. P and Esc toggle pause; losing window focus pauses play and clears held movement. The Game menu switches its Pause item to Resume. The Swing loop repaints every (25ms); held movement steps at (140ms). These timings describe shipped behavior, not easing curves.

### Native menu, name entry and score dialogs

Use JMenuBar/JMenu/JMenuItem, JOptionPane, JTextField supplied by JOptionPane, and JTable inside JScrollPane without custom control skins. The Game menu provides run actions, help and scores. Name validation and database recovery use native warning/error dialogs; Cancel skips saving. Scores show an empty message or a noneditable Rank/Player/Baskets/Park table. Hover, focus, selection and button appearance belong to the active Swing look and feel.

The sidecar’s static custom-component previews translate the drawn game elements into self-contained HTML/SVG for inspection only. They are documentation previews, not alternate web implementations or replicas of native Swing controls. Sprite previews embed the actual supplied PNGs.

## Do's and Don'ts

### Do:

- **Do** preserve the supplied idle and walking sprite sheets and nearest-neighbor scaling.
- **Do** keep the board centered and all instructions visible at the preferred and minimum window sizes.
- **Do** use native Swing controls for menus, name entry, score tables and recovery dialogs.

### Don't:

- **Don't** replace the simple Graphics2D scenery with elaborate generated artwork.
- **Don't** encode ranger danger or respawn protection using color alone.
- **Don't** freeze a particular operating system’s menu or dialog appearance into custom game tokens.
