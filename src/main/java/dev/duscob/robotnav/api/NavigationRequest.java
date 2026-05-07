package dev.duscob.robotnav.api;

import dev.duscob.robotnav.domain.Direction;
import dev.duscob.robotnav.domain.Position;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record NavigationRequest(
    @Min(1) int width,
    @Min(1) int height,
    @Min(0) int startX,
    @Min(0) int startY,
    @NotNull Direction startDirection,
    List<Position> obstacles,
    @NotNull @Pattern(regexp = "[FLR]*") String commands
) {}
