# Autonomous Robot Grid Navigator

A Spring Boot REST service that simulates a robot executing motion commands on a rectangular grid with obstacles. Given a starting pose and a command string, the service returns the robot's final pose and a status describing whether execution completed or halted.

## Concepts

- **Grid**: rectangular `W × H` with `(0, 0)` at the bottom-left and `(W − 1, H − 1)` at the top-right.
- **Robot**: has a position `(x, y)` and a cardinal direction (`N`, `E`, `S`, `W`).
- **Obstacles**: arbitrary cells the robot cannot enter.
- **Commands**: `F` advances one cell forward, `B` steps one cell backward without changing orientation, `L` turns 90° counter-clockwise, `R` turns 90° clockwise. A positive integer prefix repeats the following command: `5F` is equivalent to `FFFFF`, `2F1L3F` mixes prefixed and bare commands. Prefixes are capped at 9999. Each expanded command is independently interruptible — a prefixed run that hits an obstacle halts at the cell before.
- **Halt semantics**: the robot stays in place when a forward step would leave the grid or hit an obstacle.
- **Response status**: `SUCCESS`, `STOPPED_BY_OBSTACLE`, or `STOPPED_BY_BOUNDARY`.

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
| `commands` | string | tokens drawn from `F`, `B`, `L`, `R`, each optionally preceded by a positive integer prefix (1–9999) that repeats it; up to 1,000,000 chars; empty allowed |

Example:

```json
{
  "width": 5,
  "height": 5,
  "startX": 0,
  "startY": 0,
  "startDirection": "N",
  "obstacles": [],
  "commands": "FFRFF"
}
```

Response body:

| Field | Type | Description |
|---|---|---|
| `x` | int | robot's final x coordinate |
| `y` | int | robot's final y coordinate |
| `direction` | `"N"`\|`"E"`\|`"S"`\|`"W"` | robot's final direction |
| `status` | `"SUCCESS"`\|`"STOPPED_BY_OBSTACLE"`\|`"STOPPED_BY_BOUNDARY"` | execution outcome |

Example:

```json
{
  "x": 2,
  "y": 2,
  "direction": "E",
  "status": "SUCCESS"
}
```

### Examples

Start the server with `./mvnw spring-boot:run` (see [Build and run](#build-and-run)), then:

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

**Bad input** returns HTTP 400 with an RFC 7807 ProblemDetail body. Shape problems are caught at the request boundary; semantic problems (start on obstacle, obstacle outside grid, etc.) are caught in the service:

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

### Algorithm

Each `POST /navigate` request flows through the system as follows:

1. **Validation** at the controller boundary rejects negative dimensions, missing fields, illegal command characters, and oversized inputs before the service runs.
2. **`NavigationService`** builds a `Grid` from the request — validating that obstacles fall inside the grid — and an initial `Robot` from the starting pose, validating that the start position is in bounds and not on an obstacle.
3. **`CommandParser`** scans the command string left-to-right. Each token is an optional positive integer prefix followed by a single command character; a bare character is a prefix of one. The parser maps the character to its corresponding `Command` singleton (`F` → `MoveForwardCommand`, `B` → `MoveBackwardCommand`, `L` → `TurnLeftCommand`, `R` → `TurnRightCommand`) and emits the singleton `n` times. Shared bounds in `CommandLimits` cap any single prefix at 9999, with a static initializer keeping the regex digit-count and numeric cap in lockstep.
4. **The service iterates** the parsed commands, threading the robot state through them. Each `Command.execute` returns a new `Robot` plus a status; the service halts on the first non-`SUCCESS` status.
5. **The service returns** a `NavigationResponse` with the final position, direction, and execution status.

Execution is O(*m*) in the number of commands, with one O(1) `HashSet` lookup per forward step.

### Command pattern

Each command (`F`, `B`, `L`, `R`) is a stateless class implementing a one-method `Command` interface:

```java
@FunctionalInterface
public interface Command {
    CommandResult execute(Robot robot, Grid grid);
}
```

`CommandResult` is a record of `(Robot, NavigationStatus)` — the (possibly new) robot state plus a status that signals either "continue" (`SUCCESS`) or "halt" (`STOPPED_BY_OBSTACLE` / `STOPPED_BY_BOUNDARY`). Each command class is exposed as a single shared instance (`MoveForwardCommand.INSTANCE`, etc.) since stateless commands need no identity; `CommandParser` maps each character in the request's command string to its corresponding instance.

The service knows nothing about the contents of any specific command — it only sees the `Command` interface. New commands plug into the parser without affecting validation, the service iteration loop, the controller, or the response shape.

### `HashSet<Position>` for obstacles

Obstacle counts can grow large in dense or production-scale grids. `HashSet<Position>` gives O(1) average-case membership lookup vs O(n) for a list. `Position` is a `record`, so the value-based `equals` and `hashCode` `HashSet` requires are auto-generated.

### `Direction` enum

Each enum constant carries its own `(dx, dy)` movement vector plus its `turnLeft()` and `turnRight()` neighbors. `MoveForwardCommand` adds the vector; `TurnLeftCommand` calls `turnLeft()`. Movement and rotation logic live in exactly one place. Switch expressions on the rotations give compile-time exhaustiveness — adding a new direction forces the compiler to flag every site.

### Immutability

`Position`, `Robot`, `Grid`, `NavigationRequest`, and `NavigationResponse` are records. `Robot` exposes `withPosition(...)` and `withDirection(...)` for copy-with-change. Every command returns a new `Robot` rather than mutating; the service iterates by reassignment. State transitions are mechanical to reason about, and no command can leave partial state behind for the next.

### Flat request/response shape

The API uses a flat request/response shape rather than nesting `grid`, `robot`, and `position` sub-objects. At this size the flat shape is simpler and the field names are unambiguous (`startX`/`startY`/`startDirection` clearly belong to a starting pose); the trade-off is that the API DTOs don't mirror the domain aggregates as faithfully as a larger API would. Nesting would put `obstacles` inside `grid` and a `Position` sub-object inside the robot's start, closer to the domain types, at the cost of more DTO records and slightly more verbose JSON.

### Two-layer validation

- **Bean Validation at the HTTP boundary** uses `@Valid`, `@Min`, `@Max`, `@NotNull`, `@Pattern`, and `@Size` on `NavigationRequest` to reject shape problems with HTTP 400 before the service runs.
- **Semantic validation in `NavigationService`** rejects domain-rule violations by throwing `IllegalArgumentException`; `GlobalExceptionHandler` maps it to HTTP 400 with a ProblemDetail body.

This split lets unit tests of the service construct deliberately broken requests with `new NavigationRequest(...)` directly, no Spring container needed, while the controller test still exercises the full edge-of-system flow.

## Assumptions

- **Empty command string is valid** and returns the start pose with `SUCCESS`. The more permissive contract is the safer default.
- **Robot stays in place when stopped.** A halted move changes neither position nor direction; the response reports the cell *before* the obstacle or boundary.
- **Obstacles outside the grid are rejected** at the boundary (HTTP 400) rather than silently ignored. Ambiguous input is rejected explicitly so the service never operates on it.
- **Duplicate obstacles are deduplicated silently.** Sending the same obstacle coordinate twice is treated the same as sending it once.

## Trade-offs

- **No path planning.** The service executes a fixed command sequence; routing from a start to a goal is out of scope.
- **One robot per request, no shared state.** Each request executes a single robot independently; the service is stateless across requests.
- **No persistence.** Each request is independent; nothing is stored between calls.
- **Bounded request sizes.** Width and height capped at 10,000, obstacle counts at 1,000,000, and command strings at 1,000,000 characters — comfortable headroom for realistic grids while keeping per-request memory bounded. The deployment-level controls listed under [Future improvements](#future-improvements) would complement these in production.

## Future improvements

### Features the system doesn't yet have

- **Multi-robot fleet coordination** on a shared grid, including collision detection between robots and time-stepped scheduling.
- **Path planning** — BFS or A\* given start, goal, and obstacles — paired with more space-efficient obstacle representations than `HashSet` if obstacle counts grow into the millions.
- **Persistence layer** (Postgres or Redis) for grid state, robot positions, and a command audit log.
- **Authentication and authorization** on the API.
- **WebSocket streaming** of per-step robot state, useful for live monitoring and fleet operations, instead of returning only the final pose.

### Production qualities

- **Deployment-level hardening.** The request-shape bounds in `NavigationRequest` cap the worst-case allocation per request, but a real deployment would also need explicit HTTP body size limits, request timeouts, connection and thread pool sizing, and rate limiting at the edge for DDoS mitigation.
- **Performance benchmarks at scale** — measure throughput and latency under load with 10 K+ obstacles, 100 K+ command sequences, and concurrent requests; profile to confirm the O(1) lookup characteristic holds.
- **Property-based testing** — random grids, obstacle sets, and command strings, asserting invariants like "`LLLL` is the identity transformation" and "no command can move the robot outside the grid."
- **Observability** — metrics for command throughput and rejection rates, distributed tracing across the controller and service boundary.

## Tech stack

- **Java 17** (records, switch expressions, text blocks)
- **Spring Boot 4.0.6** — `spring-boot-starter-webmvc`, `spring-boot-starter-validation`
- **Maven** via the Maven Wrapper (`./mvnw`)
- **JUnit 5**, **Mockito**, **MockMvc** for tests
- **SLF4J** for logging

## Build and run

```bash
./mvnw test               # run tests
./mvnw clean verify       # clean + compile + run all tests
./mvnw spring-boot:run    # start on http://localhost:8080
```

Requires Java 17 or newer. Built and tested on JDK 26.

## Project layout

```
src/main/java/dev/duscob/robotnav/
├── RobotNavApplication.java       # @SpringBootApplication entry point
├── api/
│   ├── NavigationController.java  # POST /navigate
│   ├── NavigationRequest.java     # request record + validation
│   ├── NavigationResponse.java    # response record
│   └── GlobalExceptionHandler.java
├── command/
│   ├── Command.java               # functional interface
│   ├── CommandResult.java         # record(Robot, NavigationStatus)
│   ├── MoveForwardCommand.java
│   ├── TurnLeftCommand.java
│   ├── TurnRightCommand.java
│   └── CommandParser.java         # 'F'/'L'/'R' → Command
├── domain/
│   ├── Direction.java             # enum N/E/S/W with dx/dy + turns
│   ├── Position.java              # record(x, y)
│   ├── Robot.java                 # record(Position, Direction)
│   ├── Grid.java                  # record(width, height, Set<Position>)
│   └── NavigationStatus.java      # enum SUCCESS / STOPPED_BY_OBSTACLE / STOPPED_BY_BOUNDARY
└── service/
    └── NavigationService.java     # orchestration + semantic validation
```

Tests mirror this structure under `src/test/java/dev/duscob/robotnav/`. 37 tests across 7 classes spanning unit (domain, command, parser, service), web slice (controller), and full-context smoke. Run with `./mvnw test`.
