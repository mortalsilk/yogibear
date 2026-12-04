package hu.yogibear.model;

/** A tile coordinate, measured from the upper-left corner of the park. */
public record Position(int column, int row) {
    /** Returns the adjacent tile in the given direction. */
    public Position next(Direction direction) {
        return new Position(column + direction.getColumnChange(), row + direction.getRowChange());
    }

    /** Orthogonal distance: one unit is one full tile, wider than Yogi's sprite. */
    public int distanceTo(Position other) {
        return Math.abs(column - other.column) + Math.abs(row - other.row);
    }
}
