package hu.yogibear.model;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ScoreRepositoryTest {
    @TempDir Path directory;

    @Test
    void newDatabaseHasNoScores() throws SQLException {
        ScoreRepository repository = new SqliteScoreRepository(directory.resolve("new/scores.db"));

        var scores = repository.findTopTen();

        assertTrue(scores.isEmpty());
    }

    @Test
    void scoresPersistAcrossRepositoryInstancesIncludingSqlCharacters() throws SQLException {
        Path database = directory.resolve("scores.db");
        ScoreRepository repository = new SqliteScoreRepository(database);
        HighScore score = new HighScore("  O'Brien; DROP TABLE scores;  ", 12, 2);

        repository.save(score);

        assertEquals(java.util.List.of(score), new SqliteScoreRepository(database).findTopTen());
        assertEquals("O'Brien; DROP TABLE scores;", score.playerName());
    }

    @Test
    void leaderboardReturnsOnlyBestTenInDescendingOrder() throws SQLException {
        ScoreRepository repository = new SqliteScoreRepository(directory.resolve("scores.db"));
        for (int score = 0; score < 15; score++) { repository.save(new HighScore("Player " + score, score, 1)); }

        var scores = repository.findTopTen();

        assertEquals(10, scores.size());
        assertEquals(14, scores.get(0).baskets());
        assertEquals(5, scores.get(9).baskets());
    }

    @Test
    void tiesKeepSaveOrder() throws SQLException {
        ScoreRepository repository = new SqliteScoreRepository(directory.resolve("scores.db"));
        repository.save(new HighScore("First", 10, 1));
        repository.save(new HighScore("Second", 10, 2));

        var scores = repository.findTopTen();

        assertEquals("First", scores.get(0).playerName());
        assertEquals("Second", scores.get(1).playerName());
    }

    @Test
    void invalidNamesAndScoresAreRejected() {
        assertAll(() -> assertThrows(IllegalArgumentException.class, () -> new HighScore(" ", 0, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new HighScore(null, 0, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new HighScore("a".repeat(31), 0, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new HighScore("a\nb", 0, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new HighScore("Yogi", -1, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new HighScore("Yogi", 0, 0)));
    }

    @Test
    void inaccessibleDatabaseRaisesAnErrorInsteadOfPretendingToSave() throws Exception {
        Path file = Files.createFile(directory.resolve("not-a-folder"));
        ScoreRepository repository = new SqliteScoreRepository(file.resolve("scores.db"));

        assertThrows(SQLException.class, () -> repository.save(new HighScore("Yogi", 5, 1)));
    }
}
