package hu.yogibear.model;

/** Supplies a fresh playable park for a positive level number. */
@FunctionalInterface
public interface LevelSource {
    Level create(int levelNumber);
}
