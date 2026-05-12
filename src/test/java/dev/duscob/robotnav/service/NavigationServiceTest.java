package dev.duscob.robotnav.service;

import dev.duscob.robotnav.api.NavigationRequest;
import dev.duscob.robotnav.api.NavigationResponse;
import dev.duscob.robotnav.domain.Direction;
import dev.duscob.robotnav.domain.NavigationStatus;
import dev.duscob.robotnav.domain.Position;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NavigationServiceTest {

    private final NavigationService service = new NavigationService();

    @Test
    void mixedPathReachesExpectedPose() {
        NavigationRequest req = new NavigationRequest(
            5, 5, 0, 0, Direction.N, List.of(), "FFRFF");
        NavigationResponse res = service.execute(req);
        assertEquals(2, res.x());
        assertEquals(2, res.y());
        assertEquals(Direction.E, res.direction());
        assertEquals(NavigationStatus.SUCCESS, res.status());
    }

    @Test
    void backwardCommandReversesPosition() {
        NavigationRequest req = new NavigationRequest(
                5, 5, 0, 0, Direction.N, List.of(), "FFBB");
        NavigationResponse res = service.execute(req);
        assertEquals(0, res.x());
        assertEquals(0, res.y());
        assertEquals(Direction.N, res.direction());
        assertEquals(NavigationStatus.SUCCESS, res.status());
    }

    @Test
    void backwardAtBoundaryStopsByBoundary() {
        NavigationRequest req = new NavigationRequest(
                5, 5, 0, 0, Direction.N, List.of(), "B");
        NavigationResponse res = service.execute(req);
        assertEquals(0, res.x());
        assertEquals(0, res.y());
        assertEquals(Direction.N, res.direction());
        assertEquals(NavigationStatus.STOPPED_BY_BOUNDARY, res.status());
    }

    @Test
    void prefixedForwardExpandsToMultipleSteps() {
        NavigationRequest req = new NavigationRequest(
                10, 10, 0, 0, Direction.N, List.of(), "5F");
        NavigationResponse res = service.execute(req);
        assertEquals(0, res.x());
        assertEquals(5, res.y());
        assertEquals(Direction.N, res.direction());
        assertEquals(NavigationStatus.SUCCESS, res.status());
    }

    @Test
    void prefixedForwardInterruptedByObstacleStopsAtCellBefore() {
        NavigationRequest req = new NavigationRequest(
                15, 15, 0, 0, Direction.N,
                List.of(new Position(0, 4)),
                "10F");
        NavigationResponse res = service.execute(req);
        assertEquals(0, res.x());
        assertEquals(3, res.y());
        assertEquals(Direction.N, res.direction());
        assertEquals(NavigationStatus.STOPPED_BY_OBSTACLE, res.status());
    }

    @Test
    void mixedPrefixedAndBareSequenceReachesExpectedPose() {
        NavigationRequest req = new NavigationRequest(
                10, 10, 0, 0, Direction.N, List.of(), "3F1R2F");
        NavigationResponse res = service.execute(req);
        assertEquals(2, res.x());
        assertEquals(3, res.y());
        assertEquals(Direction.E, res.direction());
        assertEquals(NavigationStatus.SUCCESS, res.status());
    }

    @Test
    void obstacleInPathStopsBeforeObstacle() {
        NavigationRequest req = new NavigationRequest(
            5, 5, 0, 0, Direction.N,
            List.of(new Position(0, 2)),
            "FFF");
        NavigationResponse res = service.execute(req);
        assertEquals(0, res.x());
        assertEquals(1, res.y());
        assertEquals(Direction.N, res.direction());
        assertEquals(NavigationStatus.STOPPED_BY_OBSTACLE, res.status());
    }

    @Test
    void boundaryStopsAtFirstStep() {
        NavigationRequest req = new NavigationRequest(
            3, 3, 0, 2, Direction.N, List.of(), "F");
        NavigationResponse res = service.execute(req);
        assertEquals(0, res.x());
        assertEquals(2, res.y());
        assertEquals(Direction.N, res.direction());
        assertEquals(NavigationStatus.STOPPED_BY_BOUNDARY, res.status());
    }

    @Test
    void emptyCommandsReturnsStartPoseSuccess() {
        NavigationRequest req = new NavigationRequest(
            5, 5, 2, 3, Direction.E, List.of(), "");
        NavigationResponse res = service.execute(req);
        assertEquals(2, res.x());
        assertEquals(3, res.y());
        assertEquals(Direction.E, res.direction());
        assertEquals(NavigationStatus.SUCCESS, res.status());
    }

    @Test
    void rejectsStartOutOfBounds() {
        assertRejectsWith(
            new NavigationRequest(5, 5, 5, 0, Direction.N, List.of(), ""),
            "starting position out of");
    }

    @Test
    void rejectsStartOnObstacle() {
        assertRejectsWith(
            new NavigationRequest(5, 5, 1, 1, Direction.N, List.of(new Position(1, 1)), ""),
            "on an obstacle");
    }

    @Test
    void rejectsZeroWidth() {
        assertRejectsWith(
            new NavigationRequest(0, 5, 0, 0, Direction.N, List.of(), ""),
            "dimensions");
    }

    @Test
    void rejectsZeroHeight() {
        assertRejectsWith(
            new NavigationRequest(5, 0, 0, 0, Direction.N, List.of(), ""),
            "dimensions");
    }

    @Test
    void rejectsObstacleOutOfBounds() {
        assertRejectsWith(
            new NavigationRequest(5, 5, 0, 0, Direction.N, List.of(new Position(7, 7)), ""),
            "obstacle out of");
    }

    private void assertRejectsWith(NavigationRequest req, String fragment) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> service.execute(req));
        assertTrue(ex.getMessage().toLowerCase().contains(fragment),
            "Expected message to contain '" + fragment + "', got: " + ex.getMessage());
    }
}
