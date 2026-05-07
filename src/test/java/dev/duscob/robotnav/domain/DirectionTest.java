package dev.duscob.robotnav.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DirectionTest {

    @Test
    void turnLeftFourTimesReturnsToOriginal() {
        for (Direction d : Direction.values()) {
            assertEquals(d, d.turnLeft().turnLeft().turnLeft().turnLeft(),
                "LLLL from " + d + " should return to " + d);
        }
    }

    @Test
    void turnRightFourTimesReturnsToOriginal() {
        for (Direction d : Direction.values()) {
            assertEquals(d, d.turnRight().turnRight().turnRight().turnRight(),
                "RRRR from " + d + " should return to " + d);
        }
    }

    @Test
    void turnLeftAndTurnRightAreInverses() {
        for (Direction d : Direction.values()) {
            assertEquals(d, d.turnLeft().turnRight());
            assertEquals(d, d.turnRight().turnLeft());
        }
    }

    @Test
    void movementVectors() {
        assertEquals(0, Direction.N.dx());
        assertEquals(1, Direction.N.dy());
        assertEquals(1, Direction.E.dx());
        assertEquals(0, Direction.E.dy());
        assertEquals(0, Direction.S.dx());
        assertEquals(-1, Direction.S.dy());
        assertEquals(-1, Direction.W.dx());
        assertEquals(0, Direction.W.dy());
    }
}
