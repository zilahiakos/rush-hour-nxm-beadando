package hu.rushhour.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoveTest {

    @Test
    void givenZeroStepsWhenCreatingMoveThenThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Move('A', Direction.RIGHT, 0));
    }

    @Test
    void givenNegativeStepsWhenCreatingMoveThenThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Move('A', Direction.LEFT, -3));
    }

    @Test
    void givenPositiveStepsWhenCreatingMoveThenSucceeds() {
        Move move = new Move('a', Direction.RIGHT, 2);
        assertEquals('A', move.getVehicleId());
        assertEquals(Direction.RIGHT, move.getDirection());
        assertEquals(2, move.getSteps());
    }
}
