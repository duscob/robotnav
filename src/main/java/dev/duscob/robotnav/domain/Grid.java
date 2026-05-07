package dev.duscob.robotnav.domain;

import java.util.Set;

public record Grid(int width, int height, Set<Position> obstacles) {

    public boolean isInBounds(Position p) {
        return p.x() >= 0 && p.x() < width && p.y() >= 0 && p.y() < height;
    }

    public boolean hasObstacleAt(Position p) {
        return obstacles.contains(p);
    }
}
