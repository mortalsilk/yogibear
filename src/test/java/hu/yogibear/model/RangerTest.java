package hu.yogibear.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class RangerTest {
    @Test
    void horizontalPatrolReversesAtBothEnds() {
        Ranger ranger = new Ranger(new Position(2, 3), new Position(4, 3));

        ranger.advance();
        assertEquals(new Position(3, 3), ranger.getPosition());
        ranger.advance();
        assertEquals(new Position(4, 3), ranger.getPosition());
        ranger.advance();
        assertEquals(new Position(3, 3), ranger.getPosition());
        ranger.advance();
        assertEquals(new Position(2, 3), ranger.getPosition());
        ranger.advance();
        assertEquals(new Position(3, 3), ranger.getPosition());
    }

    @Test
    void verticalPatrolKeepsItsColumn() {
        Ranger ranger = new Ranger(new Position(2, 4), new Position(2, 2));

        ranger.advance();
        ranger.advance();
        ranger.advance();

        assertEquals(new Position(2, 3), ranger.getPosition());
    }

    @Test
    void invalidPatrolIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Ranger(new Position(1, 1), new Position(2, 2)));
        assertThrows(IllegalArgumentException.class, () -> new Ranger(new Position(1, 1), new Position(1, 1)));
    }
}
