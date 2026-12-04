---
name: Yogi Bear
description: A simple desktop picnic game with a park trail-map palette.
colors:
  paper: "#f5f1e1"
  ink: "#214130"
  grass: "#c2d39d"
  grass-alternate: "#bcce97"
  tree: "#355f40"
  gold: "#f4bf4a"
  basket-outline: "#71431f"
  entrance: "#f1e2ad"
  protection: "#fae78d"
  ranger-outline: "#a4402a"
  divider: "#738964"
  pause-veil: "rgba(23, 45, 34, 0.843137)"
typography:
  title:
    fontFamily: "Serif"
    fontSize: "32px"
    fontWeight: 700
  display:
    fontFamily: "Serif"
    fontSize: "36px"
    fontWeight: 700
  statistic:
    fontFamily: "SansSerif"
    fontSize: "23px"
    fontWeight: 700
  statistic-label:
    fontFamily: "SansSerif"
    fontSize: "11px"
    fontWeight: 400
  subtitle:
    fontFamily: "SansSerif"
    fontSize: "13px"
    fontWeight: 400
  body:
    fontFamily: "SansSerif"
    fontSize: "12px"
    fontWeight: 400
  control-label:
    fontFamily: "SansSerif"
    fontSize: "13px"
    fontWeight: 700
  overlay-body:
    fontFamily: "SansSerif"
    fontSize: "15px"
    fontWeight: 400
rounded:
  basket: "2px"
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
  basket:
    backgroundColor: "{colors.gold}"
    rounded: "{rounded.basket}"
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

A quiet cream surround and forest ink frame a simple, readable park board. Olive checkerboard tiles distinguish discrete movement; flat trees, mountains, baskets and rangers keep the Graphics2D drawing understandable at third-semester level.

The supplied bear sprite sheets provide the character detail. Java logical fonts and standard Swing menus and dialogs preserve portability; this is a desktop game rather than a web component system.

**Key Characteristics:**

- Natural map colors with gold collectibles.
- A dominant, centered tile board with visible keyboard guidance.
- Crisp supplied sprites beside simple procedural scenery.
- Native Swing menus, input and score dialogs.

## Colors

Warm paper, forest ink and restrained olive tiles establish the map; gold marks rewards and a red outline marks danger. The frontmatter records reused colors and state colors, not every local illustration detail.

### Primary

- **Ink:** title, metrics, instructions and entrance outline.

### Secondary

- **Grass / Grass Alternate:** alternating traversable squares, with a quiet value difference.
- **Tree:** the darker tier of the two-tone tree canopy.

### Tertiary

- **Gold / Basket Outline:** collectible basket body, handle and details; gold also supplies ranger badges.
- **Entrance:** permanent pale tile with a dark outline.
- **Protection:** pale gold disc behind the bear, accompanied by a written safety message while active.
- **Ranger Outline:** danger boundary around each ranger’s tile.

### Neutral

- **Paper:** panel ground, mountain snow and overlay text.
- **Divider:** thin header separator.
- **Pause Veil:** translucent dark green over the board.

**The Readable Hazard Rule.** Identify rangers by their outlined tile and figure as well as color.

## Typography

Java logical **Serif** supplies the bold game title and overlay heading. Java logical **SansSerif** supplies metrics and instructions. These map to installed platform fonts; their exact glyphs and metrics can differ between machines. They are an explicit portability choice for this Swing assignment, not a recommendation for unrelated display typography.

The observed ramp is title (32), overlay display (36), statistic value (23), overlay explanation (15), subtitle and bold movement prompt (13), ordinary guidance (12), and statistic label (11), all Java font sizes. Frontmatter uses px for portable token notation; the implementation uses `new Font` integer sizes. Text baselines are explicitly positioned; there is no shared line-height or letter-spacing token. Uppercase PARK, BASKETS, LIVES and LEVEL TIME are functional metric labels. Menus, dialogs, tables and input fields retain the active Swing look and feel’s font defaults.

## Layout

The preferred panel is (900 × 810), producing the captured (900 × 833) surface including its menu. The JFrame minimum is (810 × 790); operating-system window decorations can affect outer measurements. The board contains 19 columns and 15 rows. Tile size is the integer minimum of `(panelWidth - 48) / columns` and `(panelHeight - 180) / rows`. The board is horizontally centered at panel y (112). At the preferred panel size this yields (42px) squares and a (798 × 630) board. There are no responsive breakpoints or scrolling.

The header uses roughly (28px) side insets, a divider at y (85), and guidance at y (103). Footer guidance sits (19–38px) above the bottom. These are explicit drawing coordinates rather than a generalized spacing scale. The score dialog uses (8px) padding, a (12px) gap, a preferred (540 × 230) table viewport and (25px) rows.

## Elevation & Depth

The game drawing is flat: no custom shadows, gradients or raised cards. Shape overlap and darker tree tiers distinguish terrain. The bear is drawn after rangers and terrain. Pause and game over lay a translucent veil over the board, keeping its layout visible beneath centered paper-colored text. Native Swing chrome can have its own theme-provided depth.

**The Board State Rule.** Dim only the board for pause and game over; keep the surrounding status and keyboard guidance visible.

## Shapes

Use square checkerboard cells, triangular tree and mountain silhouettes, and small recognizable basket and ranger figures. Basket and entrance outlines use (2px) strokes, as do ranger tile outlines. Graphics2D round-rectangle arc dimensions are (4 × 4) for baskets, (6 × 6) for ranger boundaries and (8 × 8) for entrances; the rounded tokens express their equivalent half-arc corner radii. These are small local curves, not a global rounded-container style. The protection marker is a filled disc inset (2px) from its cell.

## Components

### Status header and keyboard guidance

A title at left and four labeled values at right provide a stable reading order. Remaining basket count and the current safety instruction sit above the board. The footer permanently explains movement, pause and gold baskets. Metrics use digits and words rather than decorative glyph icons.

### Park board and collectibles

Terrain and baskets are clipped to each tile; basket handles and brown outlines keep rewards recognizable. Trees and mountains block movement. The entrance has a permanent outlined pale tile. Rangers have red rounded tile boundaries independently of their small uniform figures.

### Bear and protection

Use the supplied (32px) idle and walking sprite sheets. Frames advance every (120ms), using the sheet width to determine frame count. Draw at integer `tileSize * 3 / 2`, bottom-aligned to the cell, with nearest-neighbor interpolation. Mirror horizontally only when facing left. Walking follows held movement input during active play, including when a held move meets an obstacle. Idle frames also animate, and the animation clock continues while paused. Protection adds a pale disc behind the bear and changes the header guidance for the model’s two-second safety period.

### Pause and game over

Pause centers “Taking a breather” and a resume instruction on the dimmed board. Game over uses “The picnic is over” and a restart instruction before native name entry appears. P and Esc toggle pause; losing window focus pauses play and clears held movement. The Game menu switches its Pause item to Resume. The Swing loop repaints every (25ms); held movement steps at (140ms). These timings describe shipped behavior, not easing curves.

### Native menu, name entry and score dialogs

Use JMenuBar/JMenu/JMenuItem, JOptionPane, JTextField supplied by JOptionPane, and JTable inside JScrollPane without custom control skins. The Game menu provides run actions, help and scores. Name validation and database recovery use native warning/error dialogs; Cancel skips saving. Scores show an empty message or a noneditable Rank/Player/Baskets/Park table. Hover, focus, selection and button appearance belong to the active Swing look and feel.

The sidecar’s five static custom-component previews translate the drawn game elements into self-contained HTML/SVG for inspection only. They are not alternate web implementations or replicas of native Swing controls, and have no invented hover interactions.

## Do's and Don'ts

### Do:

- **Do** preserve the supplied idle and walking sprite sheets and nearest-neighbor scaling.
- **Do** keep the board centered and all instructions visible at the preferred and minimum window sizes.
- **Do** use native Swing controls for menus, name entry, score tables and recovery dialogs.

### Don't:

- **Don't** replace the simple Graphics2D scenery with elaborate generated artwork.
- **Don't** encode ranger danger or respawn protection using color alone.
- **Don't** freeze a particular operating system’s menu or dialog appearance into custom game tokens.
