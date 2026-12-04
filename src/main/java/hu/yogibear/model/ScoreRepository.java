package hu.yogibear.model;

import java.sql.SQLException;
import java.util.List;

/** Persistence boundary used by the score dialogs. */
public interface ScoreRepository {
    void save(HighScore score) throws SQLException;
    List<HighScore> findTopTen() throws SQLException;
}
