package hu.rushhour.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VehicleTest {

    @Test
    void givenLengthOneWhenCreatingVehicleThenThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle('A', 0, 0, 1, Orientation.HORIZONTAL));
    }

    @Test
    void givenZeroOrNegativeLengthWhenCreatingVehicleThenThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle('A', 0, 0, 0, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle('A', 0, 0, -2, Orientation.VERTICAL));
    }

    @Test
    void givenValidLengthWhenCreatingVehicleThenSucceeds() {
        Vehicle vehicle = new Vehicle('a', 2, 1, 2, Orientation.HORIZONTAL);
        assertEquals('A', vehicle.getId());
        assertEquals(2, vehicle.getLength());
    }
}
