package hu.yogibear.model;

import java.util.List;
import java.util.Set;

/** An immutable level definition; the game keeps its own remaining baskets and patrols. */
public final class Level {
    private final Terrain[][] terrain;
    private final Position entrance;
    private final Set<Position> baskets;
    private final List<Ranger> rangers;

    public Level(Terrain[][] terrain, Position entrance, Set<Position> baskets, List<Ranger> rangers) {
        if (terrain.length < 3 || terrain[0].length < 3 || baskets.isEmpty()) {
            throw new IllegalArgumentException("A level needs a park and at least one basket.");
        }
        int width = terrain[0].length;
        this.terrain = new Terrain[terrain.length][width];
        for (int row = 0; row < terrain.length; row++) {
            if (terrain[row].length != width) {
                throw new IllegalArgumentException("The park must be rectangular.");
            }
            for (int column = 0; column < width; column++) {
                this.terrain[row][column] = java.util.Objects.requireNonNull(terrain[row][column]);
            }
        }
        this.entrance = entrance;
        this.baskets = Set.copyOf(baskets);
        this.rangers = rangers.stream().map(Ranger::copy).toList();
        if (!isWalkable(entrance) || this.baskets.contains(entrance)
                || this.baskets.stream().anyMatch(position -> !isWalkable(position))) {
            throw new IllegalArgumentException("Entrance and baskets must occupy separate grass tiles.");
        }
    }

    public boolean isWalkable(Position position) {
        return position.row() >= 0 && position.row() < getHeight()
                && position.column() >= 0 && position.column() < getWidth()
                && getTerrain(position) == Terrain.GRASS;
    }

    public Terrain getTerrain(Position position) { return terrain[position.row()][position.column()]; }
    public int getWidth() { return terrain[0].length; }
    public int getHeight() { return terrain.length; }
    public Position getEntrance() { return entrance; }
    public Set<Position> getBaskets() { return baskets; }
    public List<Ranger> createRangers() { return rangers.stream().map(Ranger::copy).toList(); }
}
