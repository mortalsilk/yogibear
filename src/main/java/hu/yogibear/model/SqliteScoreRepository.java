package hu.yogibear.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** A local SQLite leaderboard, using prepared statements and short-lived connections. */
public final class SqliteScoreRepository implements ScoreRepository {
    private final Path databasePath;

    public SqliteScoreRepository(Path databasePath) {
        this.databasePath = databasePath.toAbsolutePath();
    }

    @Override
    public void save(HighScore score) throws SQLException {
        String sql = "INSERT INTO high_scores (player_name, baskets, level) VALUES (?, ?, ?)";
        try (Connection connection = open(); var statement = connection.prepareStatement(sql)) {
            statement.setString(1, score.playerName());
            statement.setInt(2, score.baskets());
            statement.setInt(3, score.level());
            statement.executeUpdate();
        }
    }

    @Override
    public List<HighScore> findTopTen() throws SQLException {
        String sql = "SELECT player_name, baskets, level FROM high_scores ORDER BY baskets DESC, id ASC LIMIT 10";
        List<HighScore> scores = new ArrayList<>();
        try (Connection connection = open(); var statement = connection.prepareStatement(sql);
             var rows = statement.executeQuery()) {
            while (rows.next()) {
                scores.add(new HighScore(rows.getString("player_name"), rows.getInt("baskets"), rows.getInt("level")));
            }
        }
        return List.copyOf(scores);
    }

    private Connection open() throws SQLException {
        try {
            Files.createDirectories(databasePath.getParent());
        } catch (IOException exception) {
            throw new SQLException("Cannot create the score folder: " + databasePath.getParent(), exception);
        }
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + databasePath);
        try (var statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS high_scores (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        player_name TEXT NOT NULL,
                        baskets INTEGER NOT NULL CHECK (baskets >= 0),
                        level INTEGER NOT NULL CHECK (level >= 1)
                    )
                    """);
            return connection;
        } catch (SQLException exception) {
            connection.close();
            throw exception;
        }
    }
}
