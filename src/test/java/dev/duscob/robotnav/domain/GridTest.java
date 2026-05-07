package dev.duscob.robotnav.domain;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GridTest {

    @Test
    void positionInsideBoundsIsInBounds() {
        Grid grid = new Grid(5, 5, Set.of());
        assertTrue(grid.isInBounds(new Position(0, 0)));
        assertTrue(grid.isInBounds(new Position(4, 4)));
        assertTrue(grid.isInBounds(new Position(2, 3)));
    }

    @Test
    void positionOutsideBoundsIsNotInBounds() {
        Grid grid = new Grid(5, 5, Set.of());
        assertFalse(grid.isInBounds(new Position(-1, 0)));
        assertFalse(grid.isInBounds(new Position(0, -1)));
        assertFalse(grid.isInBounds(new Position(5, 0)));
        assertFalse(grid.isInBounds(new Position(0, 5)));
    }

    @Test
    void hasObstacleAtDetectsObstacles() {
        Position blocker = new Position(2, 3);
        Grid grid = new Grid(5, 5, Set.of(blocker));
        assertTrue(grid.hasObstacleAt(blocker));
        assertTrue(grid.hasObstacleAt(new Position(2, 3)));
        assertFalse(grid.hasObstacleAt(new Position(0, 0)));
    }
}
