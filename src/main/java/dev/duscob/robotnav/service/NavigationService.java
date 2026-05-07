package dev.duscob.robotnav.service;

import dev.duscob.robotnav.api.NavigationRequest;
import dev.duscob.robotnav.api.NavigationResponse;
import dev.duscob.robotnav.command.Command;
import dev.duscob.robotnav.command.CommandParser;
import dev.duscob.robotnav.command.CommandResult;
import dev.duscob.robotnav.domain.Grid;
import dev.duscob.robotnav.domain.NavigationStatus;
import dev.duscob.robotnav.domain.Position;
import dev.duscob.robotnav.domain.Robot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class NavigationService {

    private static final Logger log = LoggerFactory.getLogger(NavigationService.class);

    public NavigationResponse execute(NavigationRequest request) {
        Grid grid = buildGrid(request);
        Robot robot = new Robot(
            new Position(request.startX(), request.startY()),
            request.startDirection()
        );

        validateStart(robot, grid);

        List<Command> commands = CommandParser.parse(request.commands());
        log.info("Executing {} commands on {}x{} grid with {} obstacles",
                 commands.size(), grid.width(), grid.height(), grid.obstacles().size());

        for (Command command : commands) {
            CommandResult result = command.execute(robot, grid);
            robot = result.robot();
            if (result.shouldHalt()) {
                return toResponse(robot, result.status());
            }
        }
        return toResponse(robot, NavigationStatus.SUCCESS);
    }

    private Grid buildGrid(NavigationRequest request) {
        if (request.width() <= 0 || request.height() <= 0) {
            throw new IllegalArgumentException("Grid dimensions must be positive");
        }
        Set<Position> obstacles = new HashSet<>();
        if (request.obstacles() != null) {
            for (Position p : request.obstacles()) {
                if (p.x() < 0 || p.y() < 0
                    || p.x() >= request.width() || p.y() >= request.height()) {
                    throw new IllegalArgumentException(
                        "Obstacle out of grid bounds: " + p);
                }
                obstacles.add(p);
            }
        }
        return new Grid(request.width(), request.height(), Set.copyOf(obstacles));
    }

    private void validateStart(Robot robot, Grid grid) {
        if (!grid.isInBounds(robot.position())) {
            throw new IllegalArgumentException(
                "Starting position out of grid bounds: " + robot.position());
        }
        if (grid.hasObstacleAt(robot.position())) {
            throw new IllegalArgumentException(
                "Starting position is on an obstacle: " + robot.position());
        }
    }

    private NavigationResponse toResponse(Robot robot, NavigationStatus status) {
        return new NavigationResponse(
            robot.position().x(),
            robot.position().y(),
            robot.direction(),
            status
        );
    }
}
