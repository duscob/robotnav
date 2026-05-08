# Autonomous Robot Grid Navigator

A Spring Boot REST service that executes a sequence of motion commands for a robot navigating a rectangular grid with obstacles. The grid is `W × H` with `(0, 0)` at the bottom-left and `(W − 1, H − 1)` at the top-right. The robot has a position `(x, y)` and a cardinal direction (`N`, `E`, `S`, `W`) and accepts three commands: `F` advances one cell forward, `L` turns 90° counter-clockwise, `R` turns 90° clockwise. Execution halts the moment a forward step would leave the grid or hit an obstacle. The service returns the robot's final pose and a status — `SUCCESS` if every command ran, `STOPPED_BY_OBSTACLE` if an obstacle blocked the next step, or `STOPPED_BY_BOUNDARY` if the next step would leave the grid.

## Build and run

```bash
./mvnw clean verify       # compile, run all tests
./mvnw spring-boot:run    # start on http://localhost:8080
```

## API

### `POST /navigate`

Request body:

| Field | Type | Constraints |
|---|---|---|
| `width` | int | 1 ≤ width ≤ 10,000 |
| `height` | int | 1 ≤ height ≤ 10,000 |
| `startX` | int | ≥ 0, must be in grid |
| `startY` | int | ≥ 0, must be in grid |
| `startDirection` | `"N"`\|`"E"`\|`"S"`\|`"W"` | required |
| `obstacles` | array of `{x, y}` | each cell must be in grid; up to 1,000,000 entries |
| `commands` | string | only `F`, `L`, `R`; up to 1,000,000 chars; empty allowed |

Response body:

```json
{ "x": 2, "y": 2, "direction": "E", "status": "SUCCESS" }
```

`status` is one of `SUCCESS`, `STOPPED_BY_OBSTACLE`, `STOPPED_BY_BOUNDARY`.

### Examples

**Success** — five-step path on an open 5×5 grid:

```bash
curl -X POST http://localhost:8080/navigate \
    -H 'Content-Type: application/json' \
    -d '{"width":5,"height":5,"startX":0,"startY":0,"startDirection":"N","obstacles":[],"commands":"FFRFF"}'
```
```json
{"x":2,"y":2,"direction":"E","status":"SUCCESS"}
```

**Stopped by obstacle** — obstacle at (0, 2), commands try to move through it:

```bash
curl -X POST http://localhost:8080/navigate \
    -H 'Content-Type: application/json' \
    -d '{"width":5,"height":5,"startX":0,"startY":0,"startDirection":"N","obstacles":[{"x":0,"y":2}],"commands":"FFF"}'
```
```json
{"x":0,"y":1,"direction":"N","status":"STOPPED_BY_OBSTACLE"}
```

**Stopped by boundary** — robot at the top edge facing north:

```bash
curl -X POST http://localhost:8080/navigate \
    -H 'Content-Type: application/json' \
    -d '{"width":3,"height":3,"startX":0,"startY":2,"startDirection":"N","obstacles":[],"commands":"F"}'
```
```json
{"x":0,"y":2,"direction":"N","status":"STOPPED_BY_BOUNDARY"}
```

**Bad input** returns HTTP 400 with an RFC 7807 ProblemDetail body. Bean Validation handles shape problems; the service handles semantic problems (start on obstacle, obstacle outside grid, etc.):

```bash
curl -X POST http://localhost:8080/navigate \
    -H 'Content-Type: application/json' \
    -d '{"width":5,"height":5,"startX":1,"startY":1,"startDirection":"N","obstacles":[{"x":1,"y":1}],"commands":""}'
```
```json
{"title":"Invalid request","status":400,"detail":"Starting position is on an obstacle: Position[x=1, y=1]","instance":"/navigate"}
```

A `demo.http` file at the project root packages these cases and a few more (mixed-obstacle paths, validation rejections, a placeholder request for ad-hoc edits) ready to send via VS Code's REST Client extension or IntelliJ's built-in HTTP Client.

## Design

### Command pattern

Each command (`F`, `L`, `R`) is a class implementing a one-method `Command` interface. `CommandParser` maps a character to the corresponding command implementation. Adding a new command — for example `B` for backward, diagonal moves, or `J` for jump-two-cells — requires a new class and a single `case` in the parser. No other layer needs to change.

### Validation at two layers

- **Bean Validation at the HTTP boundary** (`@Valid`, `@Min`, `@NotNull`, `@Pattern` on `NavigationRequest`) rejects shape problems — negative dimensions, missing fields, illegal command characters — with HTTP 400 before the service runs.
- **Semantic validation in `NavigationService`** rejects requests that pass shape checks but violate domain rules — start out of grid, start on an obstacle, obstacle outside grid — by throwing `IllegalArgumentException`. `GlobalExceptionHandler` maps it to HTTP 400 with a ProblemDetail body.

This split lets unit tests of the service construct deliberately broken requests with `new NavigationRequest(...)` directly, no Spring container needed, while the controller test still exercises the full edge-of-system flow.

## What I'd improve with more time

- **Deployment-level hardening.** The request-shape bounds in `NavigationRequest` cap the worst-case allocation per request, but a real deployment would also need explicit HTTP body size limits, request timeouts, connection and thread pool sizing, and rate limiting at the edge for DDoS mitigation.

## Project layout

```
src/main/java/dev/duscob/robotnav/
├── RobotNavApplication.java       # @SpringBootApplication entry point
├── api/
│   ├── NavigationController.java  # POST /navigate
│   ├── NavigationRequest.java     # request record + Bean Validation
│   ├── NavigationResponse.java    # response record
│   └── GlobalExceptionHandler.java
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
