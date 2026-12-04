package hu.yogibear.model;

/** The four legal directions of movement. */
public enum Direction {
    UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);

    private final int columnChange;
    private final int rowChange;

    Direction(int columnChange, int rowChange) {
        this.columnChange = columnChange;
        this.rowChange = rowChange;
    }

    public int getColumnChange() { return columnChange; }
    public int getRowChange() { return rowChange; }
}
