# Autonomous Robot Grid Navigator

A Spring Boot REST service that executes a sequence of motion commands for a robot navigating a rectangular grid with obstacles. The grid is `W × H` with `(0, 0)` at the bottom-left and `(W − 1, H − 1)` at the top-right. The robot has a position `(x, y)` and a cardinal direction (`N`, `E`, `S`, `W`) and accepts three commands: `F` advances one cell forward, `L` turns 90° counter-clockwise, `R` turns 90° clockwise. Execution halts the moment a forward step would leave the grid or hit an obstacle. The service returns the robot's final pose and a status — `SUCCESS` if every command ran, `STOPPED_BY_OBSTACLE` if an obstacle blocked the next step, or `STOPPED_BY_BOUNDARY` if the next step would leave the grid.

## Build and run

```bash
./mvnw clean verify       # compile, run all tests
./mvnw spring-boot:run    # start on http://localhost:8080
```

## Design

### Command pattern

Each command (`F`, `L`, `R`) is a class implementing a one-method `Command` interface. `CommandParser` maps a character to the corresponding command implementation. Adding a new command — for example `B` for backward, diagonal moves, or `J` for jump-two-cells — requires a new class and a single `case` in the parser. No other layer needs to change.

### Validation

`NavigationService` rejects requests that violate domain rules — non-positive grid dimensions, an obstacle declared outside the grid, a starting position out of grid, or a starting position on an obstacle — by throwing `IllegalArgumentException` from the service.

## Project layout

```
src/main/java/dev/duscob/robotnav/
├── RobotNavApplication.java       # @SpringBootApplication entry point
├── api/
│   ├── NavigationRequest.java     # request record
│   └── NavigationResponse.java    # response record
├── command/
│   ├── Command.java               # functional interface
│   ├── CommandResult.java         # record(Robot, NavigationStatus)
│   ├── MoveForwardCommand.java
│   ├── TurnLeftCommand.java
│   ├── TurnRightCommand.java
│   └── CommandParser.java
├── domain/
│   ├── Direction.java             # enum N/E/S/W with dx/dy + turns
│   ├── Position.java              # record(x, y)
│   ├── Robot.java                 # record(Position, Direction)
│   ├── Grid.java                  # record(width, height, Set<Position>)
│   └── NavigationStatus.java      # enum SUCCESS / STOPPED_BY_*
└── service/
    └── NavigationService.java     # orchestration + semantic validation
```
