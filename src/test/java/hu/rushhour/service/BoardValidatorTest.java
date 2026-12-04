package hu.rushhour.service;

import hu.rushhour.model.BoardState;
import hu.rushhour.model.Coordinate;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Vehicle;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoardValidatorTest {

    private BoardValidator validator;

    @BeforeEach
    void setUp() {
        validator = new BoardValidator();
    }

    @Test
    void shouldValidateValidBoard() {
        BoardState state = new BoardState(
                6, 12,
                new Coordinate(2, 11),
                new Coordinate(3, 0),
                List.of(
                        new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 3, 10, 2, Orientation.HORIZONTAL)
                )
        );
        assertDoesNotThrow(() -> validator.validate(state));
    }

    @Test
    void shouldRejectNullBoard() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate(null));
    }

    @Test
    void shouldRejectNonPositiveDimensions() {
        BoardState state = new BoardState(
                0, 6, new Coordinate(0, 5), new Coordinate(0, 0), List.of());
        assertThrows(IllegalArgumentException.class, () -> validator.validate(state));
    }

    @Test
    void shouldRejectExitNotOnEdge() {
        BoardState state = new BoardState(
                6, 6,
                new Coordinate(2, 2),
                new Coordinate(3, 0),
                List.of(
                        new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 3, 4, 2, Orientation.HORIZONTAL)
                )
        );
        assertThrows(IllegalArgumentException.class, () -> validator.validate(state));
    }

    @Test
    void shouldRejectExitOutsideBounds() {
        BoardState state = new BoardState(
                6, 6,
                new Coordinate(2, 6),
                new Coordinate(3, 0),
                List.of(
                        new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 3, 4, 2, Orientation.HORIZONTAL)
                )
        );
        assertThrows(IllegalArgumentException.class, () -> validator.validate(state));
    }

    @Test
    void shouldRejectDuplicateVehicleIds() {
        BoardState state = new BoardState(
                6, 6,
                new Coordinate(2, 5),
                new Coordinate(3, 0),
                List.of(
                        new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL),
                        new Vehicle('A', 0, 0, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 3, 4, 2, Orientation.HORIZONTAL)
                )
        );
        assertThrows(IllegalArgumentException.class, () -> validator.validate(state));
    }

    @Test
    void shouldRejectOverlappingVehicles() {
        BoardState state = new BoardState(
                6, 6,
                new Coordinate(2, 5),
                new Coordinate(3, 0),
                List.of(
                        new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL),
                        new Vehicle('C', 1, 1, 3, Orientation.VERTICAL),
                        new Vehicle('B', 3, 4, 2, Orientation.HORIZONTAL)
                )
        );
        assertThrows(IllegalArgumentException.class, () -> validator.validate(state));
    }

    @Test
    void shouldRejectVehicleOutOfBounds() {
        BoardState state = new BoardState(
                6, 6,
                new Coordinate(2, 5),
                new Coordinate(3, 0),
                List.of(
                        new Vehicle('A', 2, 5, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 3, 4, 2, Orientation.HORIZONTAL)
                )
        );
        assertThrows(IllegalArgumentException.class, () -> validator.validate(state));
    }

    @Test
    void shouldRejectMissingHeroCar() {
        BoardState state = new BoardState(
                6, 6,
                new Coordinate(2, 5),
                new Coordinate(3, 0),
                List.of(new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL))
        );
        assertThrows(IllegalArgumentException.class, () -> validator.validate(state));
    }

    @Test
    void shouldRejectMisalignedHeroExit() {
        BoardState horizontalMisaligned = new BoardState(
                6, 6,
                new Coordinate(1, 5),
                new Coordinate(3, 0),
                List.of(
                        new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 3, 4, 2, Orientation.HORIZONTAL)
                )
        );
        assertThrows(IllegalArgumentException.class, () -> validator.validate(horizontalMisaligned));

        BoardState verticalMisaligned = new BoardState(
                6, 6,
                new Coordinate(5, 2),
                new Coordinate(3, 0),
                List.of(
                        new Vehicle('A', 0, 1, 2, Orientation.VERTICAL),
                        new Vehicle('B', 3, 4, 2, Orientation.HORIZONTAL)
                )
        );
        assertThrows(IllegalArgumentException.class, () -> validator.validate(verticalMisaligned));
    }
}