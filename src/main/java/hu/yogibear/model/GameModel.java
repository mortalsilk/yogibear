package hu.yogibear.model;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Owns all game rules. Time and input come from the caller; no Swing classes are used here. */
public final class GameModel {
    public static final int INITIAL_LIVES = 3;
    public static final int DANGER_DISTANCE = 1;
    public static final long PROTECTION_MILLIS = 2_000;
    private static final long RANGER_STEP_MILLIS = 450;
    private final LevelSource levelSource;
    private Level level;
    private Position player;
    private Direction facing;
    private Set<Position> baskets;
    private List<Ranger> rangers;
    private int levelNumber;
    private int score;
    private int lives;
    private long elapsedMillis;
    private long rangerMillis;
    private long protectionMillis;
    private boolean paused;

    public GameModel() { this(new LevelGenerator()); }

    public GameModel(LevelSource levelSource) {
        this.levelSource = java.util.Objects.requireNonNull(levelSource);
        restart();
    }

    /** Starts a new run, clearing score, lives, pause, and the level clock. */
    public void restart() {
        levelNumber = 1;
        score = 0;
        lives = INITIAL_LIVES;
        paused = false;
        loadLevel();
    }

    /** Moves by one tile; a caught player cannot also collect a basket on that move. */
    public void move(Direction direction) {
        if (!isRunning()) { return; }
        facing = java.util.Objects.requireNonNull(direction);
        Position destination = player.next(direction);
        if (!level.isWalkable(destination)) { return; }
        player = destination;
        if (checkRangerContact()) { return; }
        if (baskets.remove(player)) {
            score++;
            if (baskets.isEmpty()) {
                levelNumber++;
                loadLevel();
            }
        }
    }

    /** Advances active play by milliseconds; large intervals still check every patrol step. */
    public void advanceTime(long milliseconds) {
        if (milliseconds < 0) {
            throw new IllegalArgumentException("Elapsed time cannot be negative.");
        }
        if (!isRunning()) { return; }
        long remaining = milliseconds;
        while (remaining > 0 && isRunning()) {
            long step = Math.min(remaining, RANGER_STEP_MILLIS - rangerMillis);
            if (protectionMillis > 0) { step = Math.min(step, protectionMillis); }
            elapsedMillis += step;
            protectionMillis = Math.max(0, protectionMillis - step);
            rangerMillis += step;
            remaining -= step;
            if (rangerMillis == RANGER_STEP_MILLIS) {
                rangers.forEach(Ranger::advance);
                rangerMillis = 0;
            }
            checkRangerContact();
        }
    }

    /** Pausing freezes both the level clock and ranger movement. */
    public void togglePause() {
        if (!isGameOver()) { paused = !paused; }
    }

    public Level getLevel() { return level; }
    public Position getPlayer() { return player; }
    public Direction getFacing() { return facing; }
    public Set<Position> getBaskets() { return Set.copyOf(baskets); }
    public List<Position> getRangerPositions() { return rangers.stream().map(Ranger::getPosition).toList(); }
    public int getLevelNumber() { return levelNumber; }
    public int getScore() { return score; }
    public int getLives() { return lives; }
    public long getElapsedMillis() { return elapsedMillis; }
    public boolean isProtected() { return protectionMillis > 0; }
    public boolean isPaused() { return paused; }
    public boolean isGameOver() { return lives == 0; }

    private boolean isRunning() { return !paused && !isGameOver(); }

    private void loadLevel() {
        level = levelSource.create(levelNumber);
        player = level.getEntrance();
        facing = Direction.RIGHT;
        baskets = new HashSet<>(level.getBaskets());
        rangers = level.createRangers();
        elapsedMillis = 0;
        rangerMillis = 0;
        protectionMillis = PROTECTION_MILLIS;
    }

    private boolean checkRangerContact() {
        if (isProtected()) { return false; }
        boolean caught = rangers.stream().anyMatch(ranger ->
                ranger.getPosition().distanceTo(player) <= DANGER_DISTANCE);
        if (caught) {
            lives--;
            if (!isGameOver()) {
                player = level.getEntrance();
                protectionMillis = PROTECTION_MILLIS;
            }
        }
        return caught;
    }
}
