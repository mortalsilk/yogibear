# Game display direction

Platform: desktop Swing. Mode: operate. Build: code-led; the skill explicitly uses code-first for app screens. The user pins simple Graphics2D graphics and the existing bear sprites; this takes precedence over elaborate visual exploration.

## Product truth
Third-semester Java project. One park at a time; collect baskets, avoid orthogonally moving rangers, maintain three lives, save scores to a database. Standard native menus and dialogs. No browser, web framework or mobile surface.

## Grounded systems considered
1. School atlas: restrained printed colors and readable map hierarchy.
2. Board-game field: grid, discrete tokens and immediate state.
3. Field guide: readable serif headings, quiet natural palette.
4. Park trail map: cream ground, forest ink, olive grass, golden destinations.
5. Nature-center display: large status labels and plain instructions.
6. Picnic game box: warm palette and recognizable basket shapes.
7. Classroom exercise: compact standard Swing controls and clear board.

FORM: seed:a6b1561b4eda829a assigned index 4. No catalog challengers were returned. The brief's simple graphics constrain the choice to a trail-map palette and density with standard Swing controls. No generated comp or generated image assets are used. Open constraint question was not answered during independent work; Java 17/Maven/SQLite remain explicitly documented implementation assumptions.

## First viewport
Native Game menu; title at top left; park, total baskets, remaining lives and active level time at top right. A 19 by 15 tile park dominates the window. Counts and protection message sit immediately over the board. Movement and pause instructions stay visible under it. No scrolling. Preferred panel 900 by 810; minimum window 810 by 790.

## Signature interaction
The supplied bear's walking frames animate while a movement key is held. A pale gold disc marks the two-second respawn protection; the entrance has a permanent outlined tile. Rangers have red outlined tiles so the hazard is recognizable independently of their uniform.

## State contract
Pause dims the board and explains the resume key. Game over dims the board, then offers native name entry. Validation explains required input and offers correction; Cancel discards the score. Scores have a distinct empty state, a ranked table, and a recoverable database-error dialog. Restart clears the run. Focus loss pauses the model and clears held keys.

## Quality bar and honest risk
Readable, native, unambiguous controls at the two shipped desktop sizes. The supplied detective, SimpleTrees pine and golden chest represent rangers, trees and golden baskets; only mountains and state markers remain procedural. Color-blind hazard identification also uses outlines and shapes. Graphics2D text derives its size and weight from the system look and feel’s Label.font, with no fixed font family; no web typography or mobile conventions apply. Desktop game content is not fully screen-reader navigable.

## Requested asset and font update
Use the supplied detective for rangers, SimpleTrees pine for trees, and golden chest artwork for collectibles still called golden baskets. Omit the header subtitle. All UI text follows the current system look and feel’s default font.
