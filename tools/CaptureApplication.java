import hu.yogibear.model.*;
import hu.yogibear.view.GameWindow;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Reproducible GUI evidence. Play invokes Swing key bindings; dialogs use Robot. No game state is edited. */
public final class CaptureApplication {
    private static Robot robot;
    private static GameWindow window;
    private static Path output;

    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        output = Path.of(args.length == 0 ? "docs/screenshots" : args[0]);
        Files.createDirectories(output);
        Path database = Files.createTempDirectory("yogi-black-box-").resolve("scores.db");
        robot = new Robot();
        robot.setAutoDelay(30);
        boolean lossOnly = args.length > 1 && args[1].equals("loss");
        SwingUtilities.invokeAndWait(() -> {
            LevelSource levels = lossOnly ? number -> lossFixture() : new LevelGenerator(new Random(42));
            window = new GameWindow(new GameModel(levels), new SqliteScoreRepository(database));
            window.start();
            window.setLocation(0, 0);
        });
        boolean basicOnly = args.length > 1 && args[1].equals("basic");
        Thread.sleep(700);
        if (!lossOnly) {
            capture("01-gameplay.png");
            pressGameKey(KeyEvent.VK_P);
            capture("02-paused.png");
            menu("High scores");
            awaitDialog("Top 10 picnics");
            capture("03-empty-scores.png");
            tap(KeyEvent.VK_ENTER);
            resumeGame();
            menu("How to play");
            awaitDialog("How to play");
            capture("04-help.png");
            tap(KeyEvent.VK_ENTER);
            resumeGame();
            solveFirstLevel();
            capture("05-next-level.png");
            menu("Restart");
            capture("06-restarted.png");
            SwingUtilities.invokeAndWait(() -> window.setSize(810, 790));
            capture("12-minimum-size.png");
            SwingUtilities.invokeAndWait(() -> window.setSize(900, 866));
            if (basicOnly) { SwingUtilities.invokeAndWait(window::dispose); return; }
        }
        if (!lossOnly) {
            SwingUtilities.invokeAndWait(window::dispose);
            SwingUtilities.invokeAndWait(() -> {
                window = new GameWindow(new GameModel(number -> lossFixture()), new SqliteScoreRepository(database));
                window.start();
                window.setLocation(0, 0);
            });
            Thread.sleep(700);
        }
        // A fixed near-entrance patrol makes the loss flow independent of a long keyboard route.
        for (int life = 0; life < 3; life++) {
            pressGameKey(KeyEvent.VK_D);
            Thread.sleep(3_000);
            System.out.println("Patrol contact " + (life + 1));
            if (life == 0) { capture("13-respawn.png"); }
        }
        awaitDialog("The picnic is over");
        capture("07-game-over.png");
        tap(KeyEvent.VK_ENTER);
        awaitDialog("Check your name");
        capture("08-name-error.png");
        tap(KeyEvent.VK_ENTER);
        awaitDialog("The picnic is over");
        typeName("Yogi");
        tap(KeyEvent.VK_ENTER);
        awaitDialog("Top 10 picnics");
        capture("09-saved-score.png");
        tap(KeyEvent.VK_ENTER);
        SwingUtilities.invokeAndWait(window::dispose);
        // A second repository/window uses the same real database file.
        SwingUtilities.invokeAndWait(() -> {
            window = new GameWindow(new GameModel(), new SqliteScoreRepository(database));
            window.start();
            window.setLocation(0, 0);
        });
        Thread.sleep(400);
        menu("High scores");
        awaitDialog("Top 10 picnics");
        capture("10-persisted-score.png");
        tap(KeyEvent.VK_ENTER);
        SwingUtilities.invokeAndWait(window::dispose);
        Path notFolder = Files.createTempFile("yogi-db-error-", ".txt");
        SwingUtilities.invokeAndWait(() -> {
            window = new GameWindow(new GameModel(), new SqliteScoreRepository(notFolder.resolve("scores.db")));
            window.start();
            window.setLocation(0, 0);
        });
        Thread.sleep(400);
        menu("High scores");
        awaitDialog("Score database unavailable");
        capture("11-database-error.png");
        tap(KeyEvent.VK_ENTER);
        SwingUtilities.invokeAndWait(window::dispose);
        System.out.println("Captured gameplay, pause, help, level progression, restart, game over, validation, SQLite persistence and database failure.");
    }

    private static Level lossFixture() {
        Level generated = new LevelGenerator(new Random(42)).create(1);
        Terrain[][] terrain = new Terrain[generated.getHeight()][generated.getWidth()];
        for (int row = 0; row < generated.getHeight(); row++) {
            for (int column = 0; column < generated.getWidth(); column++) {
                terrain[row][column] = generated.getTerrain(new Position(column, row));
            }
        }
        return new Level(terrain, generated.getEntrance(), generated.getBaskets(),
                List.of(new Ranger(new Position(3, 1), new Position(4, 1))));
    }

    private static void solveFirstLevel() throws Exception {
        Level level = new LevelGenerator(new Random(42)).create(1);
        Position current = level.getEntrance();
        List<Position> targets = new ArrayList<>(level.getBaskets());
        targets.sort(Comparator.comparingInt(Position::row).thenComparingInt(Position::column));
        for (Position target : targets) {
            for (Direction direction : safePath(level, current, target)) {
                pressGameKey(switch (direction) {
                    case UP -> KeyEvent.VK_W;
                    case DOWN -> KeyEvent.VK_S;
                    case LEFT -> KeyEvent.VK_A;
                    case RIGHT -> KeyEvent.VK_D;
                });
            }
            current = target;
        }
    }

    private static List<Direction> safePath(Level level, Position start, Position target) {
        Map<Position, Position> parents = new HashMap<>();
        ArrayDeque<Position> queue = new ArrayDeque<>();
        parents.put(start, null);
        queue.add(start);
        while (!queue.isEmpty() && !parents.containsKey(target)) {
            Position current = queue.remove();
            for (Direction direction : Direction.values()) {
                Position next = current.next(direction);
                boolean dangerous = false;
                for (int row : List.of(3, 7, 11)) {
                    int nearestColumn = Math.max(5, Math.min(17, next.column()));
                    dangerous |= next.distanceTo(new Position(nearestColumn, row)) <= 1;
                }
                if (level.isWalkable(next) && !dangerous && !parents.containsKey(next)) {
                    parents.put(next, current);
                    queue.add(next);
                }
            }
        }
        LinkedList<Direction> result = new LinkedList<>();
        for (Position current = target; !current.equals(start); current = parents.get(current)) {
            Position previous = parents.get(current);
            Position destination = current;
            result.addFirst(Arrays.stream(Direction.values()).filter(direction -> previous.next(direction).equals(destination))
                    .findFirst().orElseThrow());
        }
        return result;
    }

    private static void resumeGame() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JMenu game = window.getJMenuBar().getMenu(0);
            for (int index = 0; index < game.getItemCount(); index++) {
                JMenuItem item = game.getItem(index);
                if (item != null && item.getText().equals("Resume")) { item.doClick(); }
            }
        });
        Thread.sleep(150);
    }

    private static void pressGameKey(int key) throws Exception {
        dispatchBinding(KeyStroke.getKeyStroke(key, 0, false));
        Thread.sleep(55);
        dispatchBinding(KeyStroke.getKeyStroke(key, 0, true));
        Thread.sleep(120);
    }

    private static void dispatchBinding(KeyStroke stroke) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JComponent panel = (JComponent) window.getContentPane();
            Object binding = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(stroke);
            if (binding != null) {
                panel.getActionMap().get(binding).actionPerformed(new ActionEvent(panel, ActionEvent.ACTION_PERFORMED, "capture"));
            }
        });
    }

    private static void tap(int key) throws Exception {
        robot.keyPress(key);
        Thread.sleep(55);
        robot.keyRelease(key);
        Thread.sleep(100);
    }

    private static void typeName(String name) throws Exception {
        for (char character : name.toCharArray()) {
            boolean upper = Character.isUpperCase(character);
            if (upper) { robot.keyPress(KeyEvent.VK_SHIFT); }
            int code = KeyEvent.getExtendedKeyCodeForChar(Character.toUpperCase(character));
            tap(code);
            if (upper) { robot.keyRelease(KeyEvent.VK_SHIFT); }
        }
    }

    private static void menu(String title) throws Exception {
        SwingUtilities.invokeLater(() -> {
            JMenu game = window.getJMenuBar().getMenu(0);
            for (int index = 0; index < game.getItemCount(); index++) {
                JMenuItem item = game.getItem(index);
                if (item != null && item.getText().equals(title)) { item.doClick(); return; }
            }
            throw new IllegalStateException("Menu item missing: " + title);
        });
        Thread.sleep(350);
    }

    private static void awaitDialog(String title) throws Exception {
        for (int attempt = 0; attempt < 30; attempt++) {
            boolean[] found = {false};
            SwingUtilities.invokeAndWait(() -> {
                for (Window candidate : Window.getWindows()) {
                    if (candidate instanceof JDialog dialog && dialog.isShowing() && dialog.getTitle().equals(title)) {
                        found[0] = true;
                    }
                }
            });
            if (found[0]) { Thread.sleep(250); return; }
            Thread.sleep(100);
        }
        capture("unexpected-state.png");
        SwingUtilities.invokeAndWait(window::dispose);
        throw new IllegalStateException("Dialog not shown: " + title);
    }

    private static void capture(String filename) throws Exception {
        Thread.sleep(300);
        BufferedImage[] captured = {null};
        SwingUtilities.invokeAndWait(() -> {
            BufferedImage screenshot = new BufferedImage(window.getWidth(), window.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = screenshot.createGraphics();
            // Capture live Swing painting without relying on a window manager's screen coordinates.
            window.getRootPane().printAll(graphics);
            for (Window candidate : Window.getWindows()) {
                if (candidate instanceof JDialog dialog && dialog.isShowing() && dialog.getOwner() == window) {
                    Graphics2D dialogGraphics = (Graphics2D) graphics.create();
                    dialogGraphics.translate(dialog.getX() - window.getX(), dialog.getY() - window.getY());
                    dialog.getRootPane().printAll(dialogGraphics);
                    dialogGraphics.dispose();
                }
            }
            graphics.dispose();
            captured[0] = screenshot;
        });
        ImageIO.write(captured[0], "png", output.resolve(filename).toFile());
        System.out.println(filename);
    }
}
