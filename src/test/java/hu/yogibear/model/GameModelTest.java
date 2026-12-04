package hu.yogibear.model;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GameModelTest {
    @Test
    void newGameStartsAtEntranceWithThreeLivesAndNoScore() {
        GameModel game = new GameModel(number -> quietLevel());

        assertAll(() -> assertEquals(new Position(1, 1), game.getPlayer()),
                () -> assertEquals(3, game.getLives()), () -> assertEquals(0, game.getScore()),
                () -> assertEquals(1, game.getLevelNumber()), () -> assertEquals(0, game.getElapsedMillis()));
    }

    @Test
    void wallsAndOutsideTilesBlockMovement() {
        GameModel game = new GameModel(number -> quietLevel());

        game.move(Direction.LEFT);
        game.move(Direction.UP);

        assertEquals(new Position(1, 1), game.getPlayer());
    }

    @Test
    void collectedBasketCannotBeCountedTwice() {
        GameModel game = new GameModel(number -> quietLevel());

        game.move(Direction.RIGHT);
        game.move(Direction.LEFT);
        game.move(Direction.RIGHT);

        assertEquals(1, game.getScore());
        assertEquals(Set.of(new Position(3, 1)), game.getBaskets());
    }

    @Test
    void lastBasketLoadsNextLevelAndResetsOnlyLevelTime() {
        GameModel game = new GameModel(number -> quietLevel());
        game.advanceTime(1_500);

        game.move(Direction.RIGHT);
        game.move(Direction.RIGHT);

        assertAll(() -> assertEquals(2, game.getLevelNumber()), () -> assertEquals(2, game.getScore()),
                () -> assertEquals(0, game.getElapsedMillis()), () -> assertEquals(3, game.getLives()),
                () -> assertEquals(game.getLevel().getEntrance(), game.getPlayer()));
    }

    @Test
    void pauseFreezesMovementClockAndRangers() {
        GameModel game = new GameModel(number -> guardedLevel());
        List<Position> before = game.getRangerPositions();
        game.togglePause();

        game.move(Direction.DOWN);
        game.advanceTime(5_000);

        assertAll(() -> assertEquals(new Position(1, 1), game.getPlayer()),
                () -> assertEquals(before, game.getRangerPositions()), () -> assertEquals(0, game.getElapsedMillis()));
    }

    @Test
    void adjacentRangerCostsOneLifeAndReturnsYogiToEntrance() {
        GameModel game = new GameModel(number -> guardedLevel());
        game.advanceTime(GameModel.PROTECTION_MILLIS);

        game.move(Direction.RIGHT);

        assertAll(() -> assertEquals(2, game.getLives()),
                () -> assertEquals(game.getLevel().getEntrance(), game.getPlayer()), () -> assertTrue(game.isProtected()));
    }

    @Test
    void protectionPreventsRepeatedDamageAndPreservesBaskets() {
        GameModel game = new GameModel(number -> guardedLevel());
        game.move(Direction.DOWN);
        game.move(Direction.DOWN);
        game.move(Direction.UP);
        game.move(Direction.UP);
        game.advanceTime(GameModel.PROTECTION_MILLIS);
        game.move(Direction.RIGHT);

        game.move(Direction.RIGHT);
        game.move(Direction.RIGHT);
        game.advanceTime(100);

        assertAll(() -> assertEquals(2, game.getLives()), () -> assertEquals(1, game.getScore()),
                () -> assertEquals(1, game.getBaskets().size()));
    }

    @Test
    void diagonalRangerDoesNotCauseDamage() {
        GameModel game = new GameModel(number -> guardedLevel());
        game.advanceTime(GameModel.PROTECTION_MILLIS);
        game.move(Direction.DOWN);

        game.move(Direction.RIGHT);

        assertEquals(new Position(2, 2), game.getPlayer());
        assertEquals(3, game.getLives());
    }

    @Test
    void rangerMovementAlsoChecksForContact() {
        GameModel game = new GameModel(number -> guardedLevel());
        game.move(Direction.RIGHT);

        game.advanceTime(GameModel.PROTECTION_MILLIS);

        assertEquals(2, game.getLives());
    }

    @Test
    void largeTimeAdvanceChecksContactWhenProtectionExpiresBetweenPatrolSteps() {
        GameModel game = new GameModel(number -> guardedLevel());
        game.move(Direction.RIGHT);

        game.advanceTime(2_250);

        assertEquals(2, game.getLives());
        assertEquals(game.getLevel().getEntrance(), game.getPlayer());
        assertEquals(2_250, game.getElapsedMillis());
    }

    @Test
    void threeCatchesEndGameAndFreezeFurtherInput() {
        GameModel game = new GameModel(number -> guardedLevel());
        for (int life = 0; life < 3; life++) {
            game.advanceTime(GameModel.PROTECTION_MILLIS);
            while (game.getLives() == 3 - life) { game.move(Direction.RIGHT); }
        }
        Position finalPosition = game.getPlayer();
        long finalTime = game.getElapsedMillis();

        game.move(Direction.DOWN);
        game.advanceTime(5_000);
        game.togglePause();

        assertAll(() -> assertTrue(game.isGameOver()), () -> assertEquals(0, game.getLives()),
                () -> assertEquals(finalPosition, game.getPlayer()), () -> assertEquals(finalTime, game.getElapsedMillis()));
    }

    @Test
    void restartClearsTheWholeRunIncludingPause() {
        GameModel game = new GameModel(number -> quietLevel());
        game.move(Direction.RIGHT);
        game.advanceTime(500);
        game.togglePause();

        game.restart();

        assertAll(() -> assertEquals(0, game.getScore()), () -> assertEquals(3, game.getLives()),
                () -> assertEquals(1, game.getLevelNumber()), () -> assertEquals(0, game.getElapsedMillis()),
                () -> assertFalse(game.isPaused()), () -> assertEquals(2, game.getBaskets().size()));
    }

    @Test
    void negativeTimeIsRejected() {
        GameModel game = new GameModel(number -> quietLevel());

        assertThrows(IllegalArgumentException.class, () -> game.advanceTime(-1));
    }

    @Test
    void returnedBasketCollectionCannotChangeTheGame() {
        GameModel game = new GameModel(number -> quietLevel());

        assertThrows(UnsupportedOperationException.class, () -> game.getBaskets().clear());
        assertEquals(2, game.getBaskets().size());
    }

    private Level quietLevel() {
        return new Level(terrain(), new Position(1, 1), Set.of(new Position(2, 1), new Position(3, 1)), List.of());
    }

    private Level guardedLevel() {
        return new Level(terrain(), new Position(1, 1), Set.of(new Position(1, 3), new Position(6, 3)),
                List.of(new Ranger(new Position(3, 1), new Position(4, 1))));
    }

    private Terrain[][] terrain() {
        Terrain[][] result = new Terrain[5][8];
        for (Terrain[] row : result) { Arrays.fill(row, Terrain.GRASS); }
        Arrays.fill(result[0], Terrain.TREE);
        Arrays.fill(result[4], Terrain.TREE);
        for (Terrain[] row : result) { row[0] = Terrain.TREE; row[7] = Terrain.MOUNTAIN; }
        return result;
    }
}
