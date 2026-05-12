package dev.duscob.robotnav.command;

import dev.duscob.robotnav.domain.Direction;
import dev.duscob.robotnav.domain.Grid;
import dev.duscob.robotnav.domain.NavigationStatus;
import dev.duscob.robotnav.domain.Position;
import dev.duscob.robotnav.domain.Robot;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommandsTest {

    private static final Grid OPEN_5x5 = new Grid(5, 5, Set.of());

    @Test
    void moveForwardNorthIncreasesY() {
        Robot robot = new Robot(new Position(2, 2), Direction.N);
        CommandResult result = MoveForwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(2, 3), result.robot().position());
        assertEquals(Direction.N, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveForwardEastIncreasesX() {
        Robot robot = new Robot(new Position(2, 2), Direction.E);
        CommandResult result = MoveForwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(3, 2), result.robot().position());
        assertEquals(Direction.E, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveForwardSouthDecreasesY() {
        Robot robot = new Robot(new Position(2, 2), Direction.S);
        CommandResult result = MoveForwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(2, 1), result.robot().position());
        assertEquals(Direction.S, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveForwardWestDecreasesX() {
        Robot robot = new Robot(new Position(2, 2), Direction.W);
        CommandResult result = MoveForwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(1, 2), result.robot().position());
        assertEquals(Direction.W, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveForwardWrapsAcrossNorthEdge() {
        Robot robot = new Robot(new Position(2, 4), Direction.N);
        CommandResult result = MoveForwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(2, 0), result.robot().position());
        assertEquals(Direction.N, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveForwardWrapsAcrossEastEdge() {
        Robot robot = new Robot(new Position(4, 2), Direction.E);
        CommandResult result = MoveForwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(0, 2), result.robot().position());
        assertEquals(Direction.E, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveForwardWrapsAcrossSouthEdge() {
        Robot robot = new Robot(new Position(2, 0), Direction.S);
        CommandResult result = MoveForwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(2, 4), result.robot().position());
        assertEquals(Direction.S, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveForwardWrapsAcrossWestEdge() {
        Robot robot = new Robot(new Position(0, 2), Direction.W);
        CommandResult result = MoveForwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(4, 2), result.robot().position());
        assertEquals(Direction.W, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveForwardIntoObstacleStops() {
        Grid grid = new Grid(5, 5, Set.of(new Position(2, 3)));
        Robot robot = new Robot(new Position(2, 2), Direction.N);
        CommandResult result = MoveForwardCommand.INSTANCE.execute(robot, grid);
        assertEquals(new Position(2, 2), result.robot().position());
        assertEquals(Direction.N, result.robot().direction());
        assertEquals(NavigationStatus.STOPPED_BY_OBSTACLE, result.status());
    }

    @Test
    void moveForwardWrapsIntoObstacleStops() {
        Grid grid = new Grid(5, 5, Set.of(new Position(2, 0)));
        Robot robot = new Robot(new Position(2, 4), Direction.N);
        CommandResult result = MoveForwardCommand.INSTANCE.execute(robot, grid);
        assertEquals(new Position(2, 4), result.robot().position());
        assertEquals(Direction.N, result.robot().direction());
        assertEquals(NavigationStatus.STOPPED_BY_OBSTACLE, result.status());
    }

    @Test
    void moveForwardSucceedsPastNonBlockingObstacle() {
        Grid grid = new Grid(5, 5, Set.of(new Position(4, 4)));
        Robot robot = new Robot(new Position(2, 2), Direction.N);
        CommandResult result = MoveForwardCommand.INSTANCE.execute(robot, grid);
        assertEquals(new Position(2, 3), result.robot().position());
        assertEquals(Direction.N, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveBackwardNorthDecreasesY() {
        Robot robot = new Robot(new Position(2, 2), Direction.N);
        CommandResult result = MoveBackwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(2, 1), result.robot().position());
        assertEquals(Direction.N, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveBackwardEastDecreasesX() {
        Robot robot = new Robot(new Position(2, 2), Direction.E);
        CommandResult result = MoveBackwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(1, 2), result.robot().position());
        assertEquals(Direction.E, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveBackwardSouthIncreasesY() {
        Robot robot = new Robot(new Position(2, 2), Direction.S);
        CommandResult result = MoveBackwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(2, 3), result.robot().position());
        assertEquals(Direction.S, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveBackwardWestIncreasesX() {
        Robot robot = new Robot(new Position(2, 2), Direction.W);
        CommandResult result = MoveBackwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(3, 2), result.robot().position());
        assertEquals(Direction.W, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveBackwardWrapsAcrossSouthEdge() {
        Robot robot = new Robot(new Position(2, 0), Direction.N);
        CommandResult result = MoveBackwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(2, 4), result.robot().position());
        assertEquals(Direction.N, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveBackwardWrapsAcrossWestEdge() {
        Robot robot = new Robot(new Position(0, 2), Direction.E);
        CommandResult result = MoveBackwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(4, 2), result.robot().position());
        assertEquals(Direction.E, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveBackwardWrapsAcrossNorthEdge() {
        Robot robot = new Robot(new Position(2, 4), Direction.S);
        CommandResult result = MoveBackwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(2, 0), result.robot().position());
        assertEquals(Direction.S, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveBackwardWrapsAcrossEastEdge() {
        Robot robot = new Robot(new Position(4, 2), Direction.W);
        CommandResult result = MoveBackwardCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(0, 2), result.robot().position());
        assertEquals(Direction.W, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void moveBackwardIntoObstacleStops() {
        Grid grid = new Grid(5, 5, Set.of(new Position(2, 1)));
        Robot robot = new Robot(new Position(2, 2), Direction.N);
        CommandResult result = MoveBackwardCommand.INSTANCE.execute(robot, grid);
        assertEquals(new Position(2, 2), result.robot().position());
        assertEquals(Direction.N, result.robot().direction());
        assertEquals(NavigationStatus.STOPPED_BY_OBSTACLE, result.status());
    }

    @Test
    void moveBackwardWrapsIntoObstacleStops() {
        Grid grid = new Grid(5, 5, Set.of(new Position(2, 4)));
        Robot robot = new Robot(new Position(2, 0), Direction.N);
        CommandResult result = MoveBackwardCommand.INSTANCE.execute(robot, grid);
        assertEquals(new Position(2, 0), result.robot().position());
        assertEquals(Direction.N, result.robot().direction());
        assertEquals(NavigationStatus.STOPPED_BY_OBSTACLE, result.status());
    }

    @Test
    void moveBackwardSucceedsPastNonBlockingObstacle() {
        Grid grid = new Grid(5, 5, Set.of(new Position(4, 4)));
        Robot robot = new Robot(new Position(2, 2), Direction.N);
        CommandResult result = MoveBackwardCommand.INSTANCE.execute(robot, grid);
        assertEquals(new Position(2, 1), result.robot().position());
        assertEquals(Direction.N, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void turnLeftRotatesDirection() {
        Robot robot = new Robot(new Position(2, 2), Direction.N);
        CommandResult result = TurnLeftCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(2, 2), result.robot().position());
        assertEquals(Direction.W, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }

    @Test
    void turnRightRotatesDirection() {
        Robot robot = new Robot(new Position(2, 2), Direction.N);
        CommandResult result = TurnRightCommand.INSTANCE.execute(robot, OPEN_5x5);
        assertEquals(new Position(2, 2), result.robot().position());
        assertEquals(Direction.E, result.robot().direction());
        assertEquals(NavigationStatus.SUCCESS, result.status());
    }
}
