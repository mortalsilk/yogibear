package hu.yogibear.view;

import hu.yogibear.model.Direction;
import hu.yogibear.model.GameModel;
import hu.yogibear.model.ScoreRepository;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/** Owns Swing events and the game loop, translating user actions into model calls. */
public final class GameWindow extends JFrame {
    private static final int FRAME_MILLIS = 25;
    private static final int PLAYER_STEP_MILLIS = 140;
    private final GameModel model;
    private final GamePanel panel;
    private final ScoreDialogs scoreDialogs;
    private final Set<Direction> heldDirections = new LinkedHashSet<>();
    private final Timer timer;
    private final JMenuItem pauseItem = new JMenuItem("Pause");
    private long previousNanos;
    private long movementMillis;
    private boolean scoreOffered;

    public GameWindow(GameModel model, ScoreRepository repository) {
        super("Yogi Bear · Yellowstone picnic");
        this.model = model;
        panel = new GamePanel(model);
        scoreDialogs = new ScoreDialogs(this, repository);
        setContentPane(panel);
        setJMenuBar(createMenu());
        bindKeys();
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(810, 790));
        pack();
        setLocationRelativeTo(null);
        timer = new Timer(FRAME_MILLIS, event -> updateGame());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) { timer.stop(); }
        });
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent event) { pauseOnFocusLoss(); }
        });
    }

    /** Shows the window and starts measuring time only when play begins. */
    public void start() {
        setVisible(true);
        previousNanos = System.nanoTime();
        timer.start();
    }

    private JMenuBar createMenu() {
        JMenuBar bar = new JMenuBar();
        JMenu game = new JMenu("Game");
        game.setMnemonic(KeyEvent.VK_G);
        addMenuItem(game, "Restart", this::restart);
        pauseItem.addActionListener(event -> togglePause());
        game.add(pauseItem);
        game.addSeparator();
        addMenuItem(game, "High scores", this::showScores);
        addMenuItem(game, "How to play", this::showHelp);
        game.addSeparator();
        addMenuItem(game, "Exit", this::dispose);
        bar.add(game);
        return bar;
    }

    private void addMenuItem(JMenu menu, String title, Runnable action) {
        JMenuItem item = new JMenuItem(title);
        item.addActionListener(event -> action.run());
        menu.add(item);
    }

    private void bindKeys() {
        bindMovement(KeyEvent.VK_W, Direction.UP);
        bindMovement(KeyEvent.VK_S, Direction.DOWN);
        bindMovement(KeyEvent.VK_A, Direction.LEFT);
        bindMovement(KeyEvent.VK_D, Direction.RIGHT);
        bindMovement(KeyEvent.VK_UP, Direction.UP);
        bindMovement(KeyEvent.VK_DOWN, Direction.DOWN);
        bindMovement(KeyEvent.VK_LEFT, Direction.LEFT);
        bindMovement(KeyEvent.VK_RIGHT, Direction.RIGHT);
        bindAction("pause", this::togglePause);
        panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("P"), "pause");
        panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "pause");
    }

    private void bindMovement(int key, Direction direction) {
        String press = "press-" + key;
        String release = "release-" + key;
        panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, 0, false), press);
        panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, 0, true), release);
        bindAction(press, () -> pressDirection(direction));
        bindAction(release, () -> heldDirections.remove(direction));
    }

    private void bindAction(String name, Runnable handler) {
        panel.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) { handler.run(); }
        });
    }

    private void pressDirection(Direction direction) {
        if (heldDirections.add(direction) && heldDirections.size() == 1) {
            movementMillis = PLAYER_STEP_MILLIS;
        }
    }

    private void updateGame() {
        long now = System.nanoTime();
        long elapsed = (now - previousNanos) / 1_000_000;
        previousNanos = now;
        model.advanceTime(elapsed);
        moveHeldDirection(elapsed);
        panel.animate(elapsed, !heldDirections.isEmpty() && !model.isPaused() && !model.isGameOver());
        pauseItem.setText(model.isPaused() ? "Resume" : "Pause");
        if (model.isGameOver() && !scoreOffered) {
            scoreOffered = true;
            heldDirections.clear();
            // Defer the modal until the repaint has displayed the final game state.
            javax.swing.SwingUtilities.invokeLater(() -> scoreDialogs.offerSave(model));
        }
    }

    private void moveHeldDirection(long elapsed) {
        if (model.isPaused() || model.isGameOver() || heldDirections.isEmpty()) {
            movementMillis = 0;
            return;
        }
        movementMillis += elapsed;
        if (movementMillis >= PLAYER_STEP_MILLIS) {
            Direction direction = heldDirections.stream().reduce((first, last) -> last).orElseThrow();
            model.move(direction);
            movementMillis = 0;
        }
    }

    private void restart() {
        heldDirections.clear();
        model.restart();
        scoreOffered = false;
        previousNanos = System.nanoTime();
        panel.repaint();
    }

    private void togglePause() {
        heldDirections.clear();
        model.togglePause();
        panel.repaint();
    }

    private void pauseOnFocusLoss() {
        heldDirections.clear();
        if (!model.isPaused() && !model.isGameOver()) { model.togglePause(); }
        panel.repaint();
    }

    private void showScores() {
        withPausedGame(scoreDialogs::showTopTen);
    }

    private void showHelp() {
        withPausedGame(() -> JOptionPane.showMessageDialog(this, """
                Collect every gold picnic basket to enter a new park.
                Move with W A S D or the arrow keys. P / Esc pauses.

                Trees and mountains block your path.
                Rangers walk back and forth along straight patrols.
                Contact on the same tile or an orthogonally adjacent tile costs one life.
                Diagonal neighbors are safe. One unit equals a full tile.

                You have three lives. After a catch, Yogi returns to the entrance
                with two seconds of protection. Collected baskets stay collected.
                The timer measures active time in the current level.

                Game → Restart clears the run. Game → High scores shows the top ten.
                Losing all lives lets you save your basket total under your name.
                The game pauses when its window loses focus; press P to resume.
                """, "How to play", JOptionPane.INFORMATION_MESSAGE));
    }

    private void withPausedGame(Runnable dialog) {
        boolean resume = !model.isPaused() && !model.isGameOver();
        if (resume) { model.togglePause(); }
        heldDirections.clear();
        dialog.run();
        if (resume) { model.togglePause(); }
        previousNanos = System.nanoTime();
    }
}
