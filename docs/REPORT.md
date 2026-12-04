# Yogi Bear assignment documentation

Exercise 1 implements a desktop collection game in Java. Yogi explores generated parks, collects picnic baskets, avoids ranger patrols, and records the final basket total in a persistent SQLite leaderboard. The implementation uses Swing for interaction and Graphics2D for the board, with the supplied bear sprite sheets.

## Task description and minimum requirements

The park contains grass, trees and mountains. Yogi moves one tile at a time with WASD; arrow keys are also supported. Trees and mountains are impassable. Rangers patrol horizontally or vertically, reversing at the ends of their routes. If Yogi is within one orthogonal tile of a ranger, he loses one life. One unit is one board tile; the visible bear is narrower than a tile. Diagonal neighbors are outside this distance.

A run starts with three lives. After a catch, Yogi returns to the entrance if he has a life left. The collected baskets remain collected. A two-second protection period prevents immediate repeated damage and also applies at level entry. Collecting every basket generates the next park, keeps the score and remaining lives, and resets the level timer. Losing the final life opens a name-entry dialog. A valid name saves the score to a database. The Game menu provides Restart, Pause/Resume, High scores, How to play, and Exit.

The timer measures active time in the current level. Pause, unfocused windows, score dialogs and help dialogs do not advance play. Restart returns to park one with three lives, no score and a fresh timer.

## Analysis and decisions

A tile-based model keeps movement, collision detection and level generation understandable at third-semester level. A position is an immutable pair of coordinates. The player is represented by its position, facing direction and shared game state; a separate Player class would only duplicate fields without owning useful behavior. Rangers have their own class because each owns a patrol and its changing direction.

There are no level files. The assignment's alternative requirement of ten predefined files therefore does not apply. The generator creates an unlimited sequence of randomized parks with a constructive safe route. Increasing the level adds baskets up to a cap of fifteen; ranger speed stays constant so the game remains manageable.

One collected basket equals one point. Ties in the leaderboard retain save order. Names are trimmed, required, limited to thirty UTF-16 code units, and cannot contain control characters. Unicode names and punctuation are accepted. Cancel explicitly skips saving. Scores are not saved before game over.

The project targets Java 17 and uses Maven, JUnit 5 and SQLite JDBC. These are implementation choices; Swing and Graphics2D are assignment requirements. Java records express small immutable values without boilerplate. No dependency-injection framework or additional architectural layers are needed.

## Program structure and UML

![UML class diagram showing the separate model and view packages](class-diagram.svg)

The diagram source is [classes.dot](classes.dot). Solid arrows show associations or use; hollow triangles with dashed lines show interface implementations. Diamonds mark owned helper or patrol objects. `+` is public, `-` private, `#` protected and `~` package access. Routine getters and rendering helpers are omitted for readability. `BearPose` is a small nested rendering record in `BearSprites`.

| Package or class | Responsibility |
| --- | --- |
| `hu.yogibear.YogiBear` | Entry point; creates the model, repository and window on the Swing event dispatch thread. |
| `model.GameModel` | Owns the current run, movement, collection, lives, collision, progression, pause and active time. |
| `model.LevelSource` | Small abstraction that supplies a level by number; allows deterministic test fixtures. |
| `model.LevelGenerator` | Creates terrain, patrols and baskets with a safe-route guarantee. |
| `model.Level` | Immutable level definition with defensive terrain and collection copies. |
| `model.Ranger` | Owns a straight patrol and advances or reverses its direction. |
| `model.Position`, `Direction`, `Terrain` | Coordinates and the finite movement/terrain choices. |
| `model.HighScore` | Immutable, validated name, basket total and reached level. |
| `model.ScoreRepository` | Defines save and top-ten operations without coupling dialogs to JDBC. |
| `model.SqliteScoreRepository` | Creates and queries the SQLite database through prepared statements. |
| `view.GameWindow` | Translates keys, menu actions, focus and timer events into model calls. |
| `view.GamePanel` | Reads model state and draws the park using Graphics2D. |
| `view.BearSprites` | Loads and draws the supplied idle and four-frame walking sheets. |
| `view.ParkSprites` | Draws the supplied detective, SimpleTrees pine and golden basket artwork. |
| `view.SpriteImages` | Shared resource loading and startup error reporting for all sprite images. |
| `view.ScoreDialogs` | Displays native score, validation and database-error dialogs. |

Dependencies flow from the view to the model. The model imports no Swing, AWT or view classes, and never invokes the view. The window polls current state after model operations rather than making the model notify a Swing listener. JDBC remains in the model package because persistent scores are part of the domain boundary and the assignment asks for model-only unit tests.

Fields are private; state is changed through meaningful operations such as `move`, `advanceTime` and `restart`. Getters return immutable values or defensive copies. There are no setters that can bypass game rules. Classes and methods are final or private where extension is unnecessary. Package access limits ranger stepping and internal view helpers.

## Implementation

### Playable level generation

Each park is 19 columns by 15 rows. The outer ring contains trees. The entrance is at column 1, row 1. Columns 1 and 2 form a clear vertical spine, and rows 1, 5, 9 and 13 are clear horizontal lanes. Three horizontal ranger patrols occupy rows 3, 7 and 11, between columns 5 and 17. Other interior tiles are randomly assigned grass (70%), trees (20%) or mountains (10%). Patrol tiles are always grass.

Before placing baskets, the generator excludes the union of every possible ranger position and its orthogonal neighbors. It then uses breadth-first search from the entrance through safe grass. Baskets are sampled without replacement from that connected set, excluding the entrance. The candidate positions are sorted before shuffling to make seeded generation reproducible.

This guarantees solvability: every selected basket has a path from the entrance outside every patrol's danger area. Paths can be retraced because collecting baskets does not change terrain. The clear spine and lanes guarantee a substantial candidate set, independently of the random obstacles. A careful player can collect all baskets without ever relying on the protection period. Other walkable tiles offer optional shortcuts.

Breadth-first search is O(width × height) in time and space. The board contains only 285 tiles, so regeneration is immediate. Levels contain `7 + min(levelNumber, 8)` baskets: eight in park one and at most fifteen. This formulation also avoids integer overflow for very large level numbers.

### Movement, patrols and damage

Yogi moves by one tile after a direction key press, then repeats about every 140 ms while held. The most recently held direction takes priority. Swing key bindings work at window scope, avoiding the focus problems of a KeyListener attached only to the board. Blocked movement leaves the player in place.

A ranger advances one tile every 450 ms. Its endpoint determines the sign of the horizontal or vertical step. Reaching the endpoint reverses its target. The class supports both orientations; the generator chooses horizontal patrols for a simple safe-route proof.

Collision distance is Manhattan distance: `abs(column difference) + abs(row difference)`. A distance of zero or one causes damage when protection has expired. Collision is checked after each player move and after each time slice that may advance a patrol. Contact is processed before basket collection, so a fatal or damaging move cannot simultaneously collect its destination basket. Multiple nearby rangers still cause only one life loss per contact check. Respawn protection prevents the next check from immediately removing another life.

### Time and Swing loop

A 25 ms Swing Timer invokes `updateGame`. The view measures real elapsed time with `System.nanoTime`, converts it to milliseconds, and passes it into the model. The model has no wall-clock dependency and can therefore be tested without sleeping.

The model splits a large elapsed interval at patrol-step boundaries and at protection expiry. This checks intermediate patrol positions instead of letting a delayed frame jump over Yogi. Protection expires as active time advances. Once game over occurs, no remaining interval is processed. Pause returns before any model clock or movement changes.

A fresh level resets its own timer; lives and score belong to the run. Closing a modal dialog resets the view's timing reference so dialog time is not counted. Losing window focus clears held keys and pauses the game; returning requires the player to resume explicitly.

### Graphics and supplied assets

All game graphics are rendered in `GamePanel.paintComponent` using Graphics2D. Mountains and state markers use simple shapes; trees, rangers and golden baskets use the supplied sprite artwork. Board tile size is calculated from available width and height, keeping the complete board and instructions visible at the minimum window size. A copied Graphics2D context is disposed after painting.

The original assets are retained at the repository root and copied into `src/main/resources/sprites` for JAR packaging. `little-bear-idle.png` is one 32 × 32 frame. `little-bear-walk.png` contains four adjacent 32 × 32 frames. The renderer selects a walking frame every 120 ms and mirrors it when Yogi faces left. Nearest-neighbor interpolation preserves the pixel artwork. The ranger uses the detective idle frame from `DetectiveFromTheFutur.rar`; trees use the pine from the outlined SimpleTrees sheet. Golden baskets use the supplied golden chest image while retaining their in-game name. `ParkSprites` selects the visible regions and scales them proportionally inside a tile. The unchanged originals and SimpleTrees license notice are retained; [ASSETS.md](ASSETS.md) records the source files, selected regions and attribution.

All UI text uses the default font provided by the system Swing look and feel. The board takes `UIManager.getFont("Label.font")` and derives only its size and weight for headings and statistics, without naming a font family. Native menus, tables and dialogs keep their system defaults. The header has no subtitle.

### Database and error handling

SQLite stores scores in `~/.yogibear/scores.db` by default. Override the directory with `-Dyogibear.dataDir=/path/to/folder`. Missing directories and the table are created on the first score operation. Database initialization is lazy, so a storage problem does not prevent the game from starting.

```sql
CREATE TABLE IF NOT EXISTS high_scores (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    player_name TEXT NOT NULL,
    baskets INTEGER NOT NULL CHECK (baskets >= 0),
    level INTEGER NOT NULL CHECK (level >= 1)
);
```

Insertion uses three prepared-statement parameters, so apostrophes and SQL-looking text remain literal player names. The top-ten query orders by `baskets DESC, id ASC` and uses `LIMIT 10`. Every connection, statement and result set is closed with try-with-resources.

Invalid input opens a corrective warning and returns to name entry. A failed save offers Retry or declining the save. A failed leaderboard read shows an error explaining that permissions and free space should be checked. The program never reports a failed write as saved. A missing or malformed sprite raises a startup error instead of silently drawing an invisible bear.

## Events and handlers

| Event | Handler | Model operation or result |
| --- | --- | --- |
| WASD / arrow press | `GameWindow.pressDirection` through Swing input/action maps | Tracks the held direction; the next loop moves immediately. |
| Movement-key release | Action-map release callback | Removes the direction from the held set. |
| Swing Timer tick | `GameWindow.updateGame` | `advanceTime`, optionally `move`, then repaint; offers score entry once after game over. |
| P / Escape or Pause menu | `GameWindow.togglePause` | Clears held keys and calls `togglePause`. |
| Window loses focus | `GameWindow.pauseOnFocusLoss` | Clears keys and pauses an active game. |
| Restart menu | `GameWindow.restart` | Calls model `restart`, clears held input and resets timing/dialog state. |
| High scores menu | `GameWindow.showScores` → `ScoreDialogs.showTopTen` | Temporarily pauses, reads the repository and shows a table or error. |
| How to play menu | `GameWindow.showHelp` | Temporarily pauses and displays the rules. |
| Game over | Deferred `ScoreDialogs.offerSave` | Name entry, validation, repository save and leaderboard display. |
| Exit / window close | JFrame disposal and `windowClosed` | Stops the Swing Timer and disposes the window. |
| Swing paint request | `GamePanel.paintComponent` | Reads model state; draws the header, board, sprites, overlays and controls. |

## Build and run

Install JDK 17 or newer and Maven 3.8 or newer. A graphical desktop is required to play. Maven downloads dependencies during the first build.

```bash
mvn clean verify
java -jar target/yogi-bear.jar
```

The executable JAR includes the SQLite driver and sprite resources. No external database server is needed. On newer JDKs the native SQLite driver may produce a native-access warning; use `java --enable-native-access=ALL-UNNAMED -jar target/yogi-bear.jar` if desired. The baseline runtime remains Java 17.

Generate or refresh the API documentation with:

```bash
mvn javadoc:javadoc
```

The result is `target/reports/apidocs/index.html`. A generated copy is included in [javadoc/index.html](javadoc/index.html). Open it locally in a browser. The README is intentionally empty as requested.

## Unit testing

The JUnit tests live only in `src/test/java/hu/yogibear/model`. Each test separates preparation, the action and assertions with blank lines; names describe observable behavior. Model tests use direct time advancement instead of sleeps, and database tests use isolated temporary SQLite files.

| Test class | Tests | Coverage |
| --- | ---: | --- |
| `GameModelTest` | 14 | Initial state, obstacles, collection once, level transition, pause, proximity damage, respawn protection, diagonal safety, moving-ranger contact, game over, restart, invalid time and immutable collections. |
| `LevelGeneratorTest` | 3 | Safe reachability across 120 seeds × three level numbers; actual model completion for twenty seeds; deterministic generation and bounded difficulty. |
| `RangerTest` | 3 | Horizontal and vertical patrol movement, endpoint reversal, invalid patrol rejection. |
| `ScoreRepositoryTest` | 6 | Empty database, durable saves, literal SQL-looking names, best ten, tie order, invalid inputs and inaccessible storage. |

The final verification run passed all 26 tests without failures, errors or skips. See [test-results.txt](test-results.txt) for the final recorded build results.

## Black-box testing

The reproducible capture tool in [tools/CaptureApplication.java](../tools/CaptureApplication.java) launches the real Swing window with a temporary SQLite database. The basic phase uses a seeded production generator; the loss phase uses the same generated terrain with a short, near-entrance patrol fixture to reach score dialogs reliably. Game controls invoke the registered Swing key-binding actions; menus invoke the same Swing actions as a click, and Robot enters text in native dialogs. This avoids dependence on a window manager for restoring keyboard focus in Xvfb. Captures render the live Swing root pane and visible owned dialog content on the event dispatch thread, omitting operating-system decorations and avoiding screen-coordinate artifacts. The script does not change live game state. Its separate route planner knows the generated layout, then supplies only the corresponding key-binding actions to the application. The loss fixture is injected at construction through the same LevelSource interface; it does not edit an active game or bypass any life-loss rules. This is supplementary GUI evidence, outside the model-only JUnit suite.

The following screenshots were recreated from the updated game build on 4 December 2026. The pause heading is “Paused”; the footer reads “Collect all golden baskets to proceed to next park.” They show the detective rangers, SimpleTrees pines, chest artwork still named golden baskets, the system-default UI font and the header without its former subtitle. The complete thirteen-case evidence set, actions and observations are included in [BLACK_BOX_TESTS.md](BLACK_BOX_TESTS.md). Capture provenance and image hashes are recorded in [capture-manifest.json](capture-manifest.json).

### Updated game display

Park one starts with three lives, score zero and eight golden baskets. The entire board and keyboard instructions remain visible.

![Updated game with detective rangers, SimpleTrees pines and golden basket chest artwork](screenshots/01-gameplay.png)

### Collection and level progression

Collecting all eight golden baskets loads park two. The score remains eight, all three lives remain, nine new golden baskets appear and the level timer resets.

![Park two after collecting all eight golden baskets](screenshots/05-next-level.png)

### Input validation

Submitting an empty name displays a corrective warning and returns the player to name entry instead of saving an invalid score.

![Blank-name validation warning in the updated game](screenshots/08-name-error.png)

### Database error handling

An inaccessible database produces a recoverable error dialog. Closing the dialog returns to play; failed reads are not reported as an empty successful leaderboard.

![Database error dialog over the updated game](screenshots/11-database-error.png)

The full black-box report also embeds pause, help, empty and saved leaderboards, persistence, restart, minimum window size, respawn and final-life name entry screenshots.

## Scope and limitations

The safe routes deliberately make every park solvable, so level progression increases the collection task rather than making every basket a forced confrontation. There is no sound, network leaderboard, save-game feature or arbitrary level-file loader. The board has native menu access and visible keyboard controls, but a spatial Graphics2D game is not a fully screen-reader-playable interface. SQLite is intended for a local desktop run.
