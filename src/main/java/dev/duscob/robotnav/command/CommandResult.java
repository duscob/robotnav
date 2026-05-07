package dev.duscob.robotnav.command;

import dev.duscob.robotnav.domain.NavigationStatus;
import dev.duscob.robotnav.domain.Robot;

public record CommandResult(Robot robot, NavigationStatus status) {

    public boolean shouldHalt() {
        return status != NavigationStatus.SUCCESS;
    }
}
