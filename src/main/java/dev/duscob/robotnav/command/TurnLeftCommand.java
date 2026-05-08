package dev.duscob.robotnav.command;

import dev.duscob.robotnav.domain.Grid;
import dev.duscob.robotnav.domain.NavigationStatus;
import dev.duscob.robotnav.domain.Robot;

public final class TurnLeftCommand implements Command {

    public static final TurnLeftCommand INSTANCE = new TurnLeftCommand();

    private TurnLeftCommand() {}

    @Override
    public CommandResult execute(Robot robot, Grid grid) {
        return new CommandResult(
            robot.withDirection(robot.direction().turnLeft()),
            NavigationStatus.SUCCESS
        );
    }
}
