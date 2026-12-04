# Yogi Bear black box testing

This report records the updated game's visible behavior, input validation and database error handling. All thirteen screenshots were recreated from the current game build on 4 December 2026. They show the detective rangers, SimpleTrees pines, chest artwork still called golden baskets, system-default UI font and header without the former subtitle. The pause heading reads “Paused” and the footer reads “Collect all golden baskets to proceed to next park.”

## Test environment and method

The game was built for Java 17 and run with JDK 25 on an isolated 1280 × 1024 Xvfb display. The capture driver renders the live Swing root pane and any visible owned dialogs on the event dispatch thread. This preserves the actual application painting while avoiding virtual-display coordinate errors. Operating-system window decorations are omitted. The preferred captured window is 900 × 833; the minimum-size case is 810 × 790.

The [capture driver](../tools/CaptureApplication.java) exercises the real Swing window. Game controls invoke the registered key-binding and menu actions; Robot enters text in native dialogs. The driver does not inspect or edit live model state. The basic phase uses a seeded production level generator. The loss phase uses the same terrain with a short near-entrance patrol fixture, supplied before play through `LevelSource`, so game over can be reached reliably. Collision, protection, lives and score saving still use the normal game rules. Scores are written to temporary SQLite files.

## Results

All thirteen recorded cases completed successfully. These GUI checks supplement the 26 passing model tests; they are outside the model-only JUnit suite. The [capture manifest](capture-manifest.json) records the source revision, capture time, image dimensions and SHA-256 hashes for this screenshot set.

| Case | Expected visible behavior | Result |
| --- | --- | --- |
| 1. Start and updated artwork | Park 1 starts with score 0, three lives and eight golden baskets. | Passed |
| 2. Pause | The board is dimmed, the heading reads “Paused”, and a resume instruction is displayed. | Passed |
| 3. Empty high scores | The leaderboard displays its empty-state message and the Rank, Player, Baskets and Park columns without invented entries. | Passed |
| 4. How to play | The rules explain movement, obstacles, ranger proximity, three lives, respawn protection, collection, pause and saving. | Passed |
| 5. Collection and next park | Park 2 is loaded with score 8, three lives, nine remaining golden baskets and a reset level timer. | Passed |
| 6. Restart | A new park 1 starts with score 0, three lives, eight golden baskets and a fresh timer. | Passed |
| 7. Minimum window size | The complete board, system-font status text, sprite artwork and keyboard instructions fit without overlap or clipping. | Passed |
| 8. Ranger contact and respawn | One life is lost and Yogi returns to the entrance with two lives remaining. | Passed |
| 9. Game over and name entry | The lives counter reaches 0 / 3, the board is dimmed and the name-entry dialog offers saving or cancellation. | Passed |
| 10. Invalid name | A warning asks the player to enter a name before saving. | Passed |
| 11. Save a score | The SQLite save succeeds and the leaderboard displays Yogi with score 0 and reached park 1. | Passed |
| 12. Database persistence | The saved Yogi entry remains visible, demonstrating persistence across window and repository recreation. | Passed |
| 13. Database error handling | An error explains that the scores could not be loaded and suggests checking permissions and space. | Passed |

## Screenshots and observations

### 1. Start and updated artwork

**Action:** Launch a fresh run.

**Observed:** Park 1 starts with score 0, three lives and eight golden baskets. Yogi is at the outlined entrance. Rangers use the detective sprite, trees use the SimpleTrees pine and golden baskets use the supplied chest artwork. The header has no subtitle; text uses the system look-and-feel font.

![Start and updated artwork in the updated Yogi Bear game](screenshots/01-gameplay.png)

### 2. Pause

**Action:** Press P during active play.

**Observed:** The board is dimmed, the heading reads “Paused”, and a resume instruction is displayed. The surrounding status and movement instructions remain readable. Clock and patrol freezing are covered by the model tests; this image records the visible paused state.

![Pause in the updated Yogi Bear game](screenshots/02-paused.png)

### 3. Empty high scores

**Action:** Open Game → High scores with a new temporary database.

**Observed:** The leaderboard displays its empty-state message and the Rank, Player, Baskets and Park columns without invented entries.

![Empty high scores in the updated Yogi Bear game](screenshots/03-empty-scores.png)

### 4. How to play

**Action:** Open Game → How to play.

**Observed:** The rules explain movement, obstacles, ranger proximity, three lives, respawn protection, collection, pause and saving. The game board is paused behind the dialog.

![How to play in the updated Yogi Bear game](screenshots/04-help.png)

### 5. Collection and next park

**Action:** Follow legal grass routes using the registered WASD actions and collect all eight golden baskets.

**Observed:** Park 2 is loaded with score 8, three lives, nine remaining golden baskets and a reset level timer. The new park retains the updated artwork.

![Collection and next park in the updated Yogi Bear game](screenshots/05-next-level.png)

### 6. Restart

**Action:** Select Game → Restart after completing the first park.

**Observed:** A new park 1 starts with score 0, three lives, eight golden baskets and a fresh timer.

![Restart in the updated Yogi Bear game](screenshots/06-restarted.png)

### 7. Minimum window size

**Action:** Resize the window to 810 × 790.

**Observed:** The complete board, system-font status text, sprite artwork and keyboard instructions fit without overlap or clipping. The removed subtitle remains absent.

![Minimum window size in the updated Yogi Bear game](screenshots/12-minimum-size.png)

### 8. Ranger contact and respawn

**Action:** In the loss fixture, stand beside the short near-entrance patrol and let protection expire.

**Observed:** One life is lost and Yogi returns to the entrance with two lives remaining. The normal collision and respawn rules process the contact.

![Ranger contact and respawn in the updated Yogi Bear game](screenshots/13-respawn.png)

### 9. Game over and name entry

**Action:** Repeat ranger contact after protection expires until all three lives are lost.

**Observed:** The lives counter reaches 0 / 3, the board is dimmed and the name-entry dialog offers saving or cancellation.

![Game over and name entry in the updated Yogi Bear game](screenshots/07-game-over.png)

### 10. Invalid name

**Action:** Submit the empty name field.

**Observed:** A warning asks the player to enter a name before saving. Dismissing the warning returns to name entry; the invalid entry is not saved.

![Invalid name in the updated Yogi Bear game](screenshots/08-name-error.png)

### 11. Save a score

**Action:** Enter Yogi and submit the game-over dialog.

**Observed:** The SQLite save succeeds and the leaderboard displays Yogi with score 0 and reached park 1. Zero is a valid score for this loss fixture.

![Save a score in the updated Yogi Bear game](screenshots/09-saved-score.png)

### 12. Database persistence

**Action:** Close the game window, create a fresh window and repository using the same SQLite file, and reopen High scores.

**Observed:** The saved Yogi entry remains visible, demonstrating persistence across window and repository recreation.

![Database persistence in the updated Yogi Bear game](screenshots/10-persisted-score.png)

### 13. Database error handling

**Action:** Open High scores with a database path whose parent is a regular file rather than a directory.

**Observed:** An error explains that the scores could not be loaded and suggests checking permissions and space. Dismissing it returns to the game; the application does not present an empty table as a successful read.

![Database error handling in the updated Yogi Bear game](screenshots/11-database-error.png)

## Reproduce the screenshots

Build the game first. On Linux, an installed Xvfb package provides `xvfb-run`; on a desktop, omit that wrapper and keep focus on the game while the driver runs.

```bash
mvn package
javac -cp target/yogi-bear.jar -d target/capture tools/CaptureApplication.java
xvfb-run -a java -cp target/yogi-bear.jar:target/capture CaptureApplication docs/screenshots basic
xvfb-run -a java -cp target/yogi-bear.jar:target/capture CaptureApplication docs/screenshots loss
```

The `basic` phase covers collection and park progression. The separate `loss` phase covers contact, game over, validation, score saving and database failures. On Windows, use a semicolon between classpath entries.
