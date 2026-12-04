package hu.yogibear.model;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LevelGeneratorTest {
    @Test
    void everyBasketIsReachableWithoutEnteringAnyPatrolDangerArea() {
        for (int seed = 0; seed < 120; seed++) {
            LevelGenerator generator = new LevelGenerator(new Random(seed));
            for (int number : List.of(1, 10, 100)) {
                Level level = generator.create(number);
                Set<Position> unsafe = patrolDangerArea(level);

                Set<Position> reachable = safePaths(level, unsafe).keySet();

                assertTrue(reachable.containsAll(level.getBaskets()), "Unreachable basket: seed " + seed);
                assertFalse(unsafe.contains(level.getEntrance()));
                assertTrue(level.getBaskets().size() >= 8);
            }
        }
    }

    @Test
    void followingSafeRoutesCompletesActualGamesWithoutLosingLives() {
        for (int seed = 0; seed < 20; seed++) {
            GameModel game = new GameModel(new LevelGenerator(new Random(seed)));
            game.advanceTime(GameModel.PROTECTION_MILLIS);
            Map<Position, Position> parents = safePaths(game.getLevel(), patrolDangerArea(game.getLevel()));
            List<Position> targets = List.copyOf(game.getBaskets());

            for (Position target : targets) {
                if (game.getLevelNumber() != 1) { break; }
                walkBackToEntrance(game, parents);
                var path = new ArrayDeque<Position>();
                for (Position current = target; parents.get(current) != null; current = parents.get(current)) {
                    path.push(current);
                }
                while (!path.isEmpty() && game.getLevelNumber() == 1) { walk(game, path.pop()); }
            }

            assertEquals(2, game.getLevelNumber());
            assertEquals(3, game.getLives());
            assertEquals(targets.size(), game.getScore());
        }
    }

    @Test
    void seededGeneratorIsReproducibleAndDifficultyIsBounded() {
        Level first = new LevelGenerator(new Random(42)).create(1);
        Level second = new LevelGenerator(new Random(42)).create(1);

        assertEquals(first.getBaskets(), second.getBaskets());
        assertEquals(15, new LevelGenerator(new Random(42)).create(Integer.MAX_VALUE).getBaskets().size());
        assertThrows(IllegalArgumentException.class, () -> new LevelGenerator().create(0));
    }

    private Set<Position> patrolDangerArea(Level level) {
        Set<Position> unsafe = new HashSet<>();
        List<Ranger> rangers = level.createRangers();
        for (int step = 0; step < level.getWidth() * 2; step++) {
            for (Ranger ranger : rangers) {
                Position position = ranger.getPosition();
                unsafe.add(position);
                for (Direction direction : Direction.values()) { unsafe.add(position.next(direction)); }
                ranger.advance();
            }
        }
        return unsafe;
    }

    private Map<Position, Position> safePaths(Level level, Set<Position> unsafe) {
        Map<Position, Position> parents = new HashMap<>();
        ArrayDeque<Position> queue = new ArrayDeque<>();
        parents.put(level.getEntrance(), null);
        queue.add(level.getEntrance());
        while (!queue.isEmpty()) {
            Position current = queue.remove();
            for (Direction direction : Direction.values()) {
                Position next = current.next(direction);
                if (level.isWalkable(next) && !unsafe.contains(next) && !parents.containsKey(next)) {
                    parents.put(next, current);
                    queue.add(next);
                }
            }
        }
        return parents;
    }

    private void walkBackToEntrance(GameModel game, Map<Position, Position> parents) {
        while (game.getLevelNumber() == 1 && !game.getPlayer().equals(game.getLevel().getEntrance())) {
            walk(game, parents.get(game.getPlayer()));
        }
    }

    private void walk(GameModel game, Position destination) {
        Position origin = game.getPlayer();
        Direction direction = java.util.Arrays.stream(Direction.values())
                .filter(candidate -> origin.next(candidate).equals(destination)).findFirst().orElseThrow();
        game.move(direction);
        game.advanceTime(140);
    }
}
