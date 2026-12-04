# Yogi Bear black box testing

The game was exercised through its Swing interface on 4 December 2026 using JDK 25 with Java 17 compilation. Screenshots were captured from an isolated Xvfb display. The screenshots have no operating-system window decorations because the virtual display has no window manager. Game controls were exercised through their registered Swing key-binding and menu actions; Robot entered text in native dialogs. No live model state was inspected or edited during the recorded checks. Production game rules handled every action. The automated GUI driver is a development tool, not part of the submitted game's runtime or JUnit suite.

The refreshed captures include the detective rangers, SimpleTrees pines, golden chest artwork still named golden baskets, and system-default UI font. The removed header subtitle is absent at both window sizes.

## Observed cases

| Case | Input and expected result | Observed result and evidence |
| --- | --- | --- |
| Start | Launch a fresh game. Show Yogi at the entrance, eight baskets, three lives, park one and a level timer. | Passed. [Gameplay](screenshots/01-gameplay.png). |
| Pause | Press P. The board dims and explains how to resume; time and ranger movement stop. | Passed. [Pause](screenshots/02-paused.png); the paused timer remains unchanged in the subsequent help and leaderboard captures. |
| Empty leaderboard | Open Game → High scores on a new database. Show a clear empty state and no invented players. | Passed. [Empty scores](screenshots/03-empty-scores.png). |
| Rules | Open Game → How to play. Explain controls, collision distance, lives, collection and saving. | Passed. [Help](screenshots/04-help.png). |
| Movement and collection | Use WASD to follow legal grass routes and collect all eight baskets. | Passed. [Next level](screenshots/05-next-level.png) shows park two, score eight, three lives, nine new baskets and a reset timer. |
| Restart | Open Game → Restart after completing a level. | Passed. [Restarted run](screenshots/06-restarted.png) shows park one, score zero, three lives and a new park. |
| Minimum window | Resize the window to 810 × 790. | Passed. [Minimum size](screenshots/12-minimum-size.png) shows all board tiles, status text and controls without overlap. |
| Ranger contact and respawn | Stand next to the short fixture patrol and let protection expire. | Passed. [Respawn](screenshots/13-respawn.png) shows two lives and Yogi back at the entrance. |
| Final life | Repeat contact after protection expires until all three lives are lost. | Passed. [Game over](screenshots/07-game-over.png) shows zero lives and the name-entry dialog. |
| Blank name | Submit the empty name field. | Passed. [Name validation](screenshots/08-name-error.png) explains how to correct the input and returns to entry. |
| Save | Enter Yogi and submit. | Passed. [Saved score](screenshots/09-saved-score.png) shows the entry in the ranked table. |
| Persistence | Close the first window and create a fresh window/repository against the same SQLite file; reopen scores. | Passed. [Persisted score](screenshots/10-persisted-score.png) shows the same saved player. |
| Storage failure | Open scores with a configured database path whose parent is a regular file. | Passed. [Database error](screenshots/11-database-error.png) explains the failure; closing the dialog returns to the game. |

## Reproduce the capture

Build the game first. On Linux, an installed Xvfb package provides `xvfb-run`; on a desktop, omit that wrapper and keep focus on the game while the driver runs.

```bash
mvn package
javac -cp target/yogi-bear.jar -d target/capture tools/CaptureApplication.java
xvfb-run -a java -cp target/yogi-bear.jar:target/capture CaptureApplication docs/screenshots basic
xvfb-run -a java -cp target/yogi-bear.jar:target/capture CaptureApplication docs/screenshots loss
```

The `basic` phase covers collection and level progression. The separate `loss` phase uses seeded production terrain with one short near-entrance patrol fixture for repeated contact and persistence checks. The injected level is defined before play; lives, protection, collision, game over and saving all use the unchanged production code. On Windows, use a semicolon between classpath entries. Generated evidence is not a substitute for the model tests: both checks are included because they detect different failures.
