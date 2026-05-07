package dev.duscob.robotnav.command;

import dev.duscob.robotnav.domain.Grid;
import dev.duscob.robotnav.domain.NavigationStatus;
import dev.duscob.robotnav.domain.Robot;

public final class TurnRightCommand implements Command {

    @Override
    public CommandResult execute(Robot robot, Grid grid) {
        return new CommandResult(
            robot.withDirection(robot.direction().turnRight()),
            NavigationStatus.SUCCESS
        );
    }
}
