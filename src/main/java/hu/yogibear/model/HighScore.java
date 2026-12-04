package hu.yogibear.model;

/** A validated leaderboard entry; one basket is one point. */
public record HighScore(String playerName, int baskets, int level) {
    public static final int MAX_NAME_LENGTH = 30;

    public HighScore {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("Enter a name before saving your score.");
        }
        playerName = playerName.strip();
        if (playerName.length() > MAX_NAME_LENGTH || playerName.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Use a name of 1–30 characters without control characters.");
        }
        if (baskets < 0 || level < 1) {
            throw new IllegalArgumentException("Score and level are invalid.");
        }
    }
}
