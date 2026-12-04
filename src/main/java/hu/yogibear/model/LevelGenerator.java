package hu.yogibear.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Generates parks whose baskets can all be reached without entering any patrol's danger area. */
public final class LevelGenerator implements LevelSource {
    private static final int WIDTH = 19;
    private static final int HEIGHT = 15;
    private static final int FIRST_BASKET_COUNT = 8;
    private static final int MAX_BASKET_COUNT = 15;
    private static final int TERRAIN_CHOICES = 10;
    private static final int TREE_CHOICES = 2;
    private static final int MOUNTAIN_CHOICES = 1;
    private static final int PATROL_START = 5;
    private static final int PATROL_END = WIDTH - 2;
    private static final List<Integer> PATROL_ROWS = List.of(3, 7, 11);
    private static final Position ENTRANCE = new Position(1, 1);
    private final Random random;

    public LevelGenerator() { this(new Random()); }

    /** Accepts a seeded random source for reproducible model tests. */
    public LevelGenerator(Random random) { this.random = java.util.Objects.requireNonNull(random); }

    @Override
    public Level create(int levelNumber) {
        if (levelNumber < 1) {
            throw new IllegalArgumentException("Level numbers start at one.");
        }
        Terrain[][] terrain = createTerrain();
        List<Ranger> rangers = createRangers();
        List<Position> candidates = findSafeTiles(terrain);
        candidates.remove(ENTRANCE);
        Collections.shuffle(candidates, random);
        int basketCount = Math.min(basketCountFor(levelNumber), candidates.size());
        return new Level(terrain, ENTRANCE, Set.copyOf(candidates.subList(0, basketCount)), rangers);
    }

    private int basketCountFor(int levelNumber) {
        return FIRST_BASKET_COUNT + Math.min(levelNumber - 1, MAX_BASKET_COUNT - FIRST_BASKET_COUNT);
    }

    private Terrain[][] createTerrain() {
        Terrain[][] terrain = new Terrain[HEIGHT][WIDTH];
        for (int row = 0; row < HEIGHT; row++) {
            for (int column = 0; column < WIDTH; column++) {
                terrain[row][column] = chooseTerrain(new Position(column, row));
            }
        }
        return terrain;
    }

    private Terrain chooseTerrain(Position position) {
        if (isBoundary(position)) {
            return Terrain.TREE;
        }
        // Clear lanes two rows away from patrols and a left-side spine form a safe backbone.
        if (position.column() <= 2 || position.row() % 4 == 1 || isPatrolTile(position)) {
            return Terrain.GRASS;
        }
        int choice = random.nextInt(TERRAIN_CHOICES);
        if (choice < TREE_CHOICES) { return Terrain.TREE; }
        if (choice < TREE_CHOICES + MOUNTAIN_CHOICES) { return Terrain.MOUNTAIN; }
        return Terrain.GRASS;
    }

    private List<Ranger> createRangers() {
        return PATROL_ROWS.stream()
                .map(row -> new Ranger(new Position(PATROL_START, row), new Position(PATROL_END, row)))
                .toList();
    }

    private List<Position> findSafeTiles(Terrain[][] terrain) {
        Set<Position> visited = new HashSet<>();
        ArrayDeque<Position> frontier = new ArrayDeque<>();
        frontier.add(ENTRANCE);
        visited.add(ENTRANCE);
        while (!frontier.isEmpty()) {
            Position current = frontier.remove();
            for (Direction direction : Direction.values()) {
                Position next = current.next(direction);
                if (isSafeGrass(next, terrain) && visited.add(next)) {
                    frontier.add(next);
                }
            }
        }
        // Sort before shuffling so a seed defines the same level on every JVM.
        List<Position> result = new ArrayList<>(visited);
        result.sort(java.util.Comparator.comparingInt(Position::row).thenComparingInt(Position::column));
        return result;
    }

    private boolean isSafeGrass(Position position, Terrain[][] terrain) {
        return !isBoundary(position) && terrain[position.row()][position.column()] == Terrain.GRASS
                && !isDangerous(position);
    }

    private boolean isBoundary(Position position) {
        return position.column() <= 0 || position.column() >= WIDTH - 1
                || position.row() <= 0 || position.row() >= HEIGHT - 1;
    }

    private boolean isPatrolTile(Position position) {
        return PATROL_ROWS.contains(position.row())
                && position.column() >= PATROL_START && position.column() <= PATROL_END;
    }

    private boolean isDangerous(Position position) {
        for (int row : PATROL_ROWS) {
            int nearestColumn = Math.max(PATROL_START, Math.min(PATROL_END, position.column()));
            if (position.distanceTo(new Position(nearestColumn, row)) <= GameModel.DANGER_DISTANCE) {
                return true;
            }
        }
        return false;
    }
}
