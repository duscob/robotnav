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
                Math.floorMod(robot.position().x() - robot.direction().dx(), grid.width()),
                Math.floorMod(robot.position().y() - robot.direction().dy(), grid.height())
        );
        if (grid.hasObstacleAt(next)) {
            return new CommandResult(robot, NavigationStatus.STOPPED_BY_OBSTACLE);
        }
        return new CommandResult(robot.withPosition(next), NavigationStatus.SUCCESS);
    }
}
