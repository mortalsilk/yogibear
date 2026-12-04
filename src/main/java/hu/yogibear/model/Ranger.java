package hu.yogibear.model;

/** A ranger walking back and forth along one unobstructed straight segment. */
public final class Ranger {
    private final Position start;
    private final Position end;
    private Position position;
    private boolean returning;

    public Ranger(Position start, Position end) {
        if (start.equals(end) || (start.column() != end.column() && start.row() != end.row())) {
            throw new IllegalArgumentException("A patrol must be a non-empty straight segment.");
        }
        this.start = start;
        this.end = end;
        position = start;
    }

    /** Takes one tile-sized step, reversing at either endpoint. */
    void advance() {
        Position target = returning ? start : end;
        int columnStep = Integer.signum(target.column() - position.column());
        int rowStep = Integer.signum(target.row() - position.row());
        position = new Position(position.column() + columnStep, position.row() + rowStep);
        if (position.equals(target)) {
            returning = !returning;
        }
    }

    public Position getPosition() { return position; }

    /** A fresh patrol prevents a new game from sharing mutable ranger state. */
    Ranger copy() { return new Ranger(start, end); }
}
