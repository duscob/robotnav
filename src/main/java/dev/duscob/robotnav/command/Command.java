package dev.duscob.robotnav.command;

import dev.duscob.robotnav.domain.Grid;
import dev.duscob.robotnav.domain.Robot;

@FunctionalInterface
public interface Command {
    CommandResult execute(Robot robot, Grid grid);
}
