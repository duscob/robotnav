package dev.duscob.robotnav.domain;

public record Robot(Position position, Direction direction) {

    public Robot withPosition(Position newPosition) {
        return new Robot(newPosition, direction);
    }

    public Robot withDirection(Direction newDirection) {
        return new Robot(position, newDirection);
    }
}
