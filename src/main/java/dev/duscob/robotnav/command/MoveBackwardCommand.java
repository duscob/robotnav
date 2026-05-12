package dev.duscob.robotnav.command;

import dev.duscob.robotnav.domain.Grid;
import dev.duscob.robotnav.domain.NavigationStatus;
import dev.duscob.robotnav.domain.Position;
import dev.duscob.robotnav.domain.Robot;

public final class MoveBackwardCommand implements Command {

    public static final MoveBackwardCommand INSTANCE = new MoveBackwardCommand();

    private MoveBackwardCommand() {}

    @Override
    public CommandResult execute(Robot robot, Grid grid) {
        Position next = new Position(
                robot.position().x() - robot.direction().dx(),
                robot.position().y() - robot.direction().dy()
        );

        if (!grid.isInBounds(next)) {
            if (0 <= next.x() && next.x() < grid.width()) {
                next = new Position(next.x(), next.y() < 0 ? grid.height() - 1 : 0);
            }
            else {
                next = new Position(next.x() < 0 ? grid.width() - 1 : 0, next.y());
            }
        }
        if (grid.hasObstacleAt(next)) {
            return new CommandResult(robot, NavigationStatus.STOPPED_BY_OBSTACLE);
        }
        return new CommandResult(robot.withPosition(next), NavigationStatus.SUCCESS);
    }
}
