package dev.duscob.robotnav.api;

import dev.duscob.robotnav.command.CommandLimits;
import dev.duscob.robotnav.domain.Direction;
import dev.duscob.robotnav.domain.Position;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record NavigationRequest(
    @Min(1) @Max(10_000) int width,
    @Min(1) @Max(10_000) int height,
    @Min(0) int startX,
    @Min(0) int startY,
    @NotNull Direction startDirection,
    @Size(max = 1_000_000) List<Position> obstacles,
    @NotNull @Pattern(regexp = CommandLimits.COMMANDS_REGEX) @Size(max = 1_000_000) String commands
) {}
