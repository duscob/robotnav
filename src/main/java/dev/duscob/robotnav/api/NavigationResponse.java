package dev.duscob.robotnav.api;

import dev.duscob.robotnav.domain.Direction;
import dev.duscob.robotnav.domain.NavigationStatus;

public record NavigationResponse(
    int x,
    int y,
    Direction direction,
    NavigationStatus status
) {}
