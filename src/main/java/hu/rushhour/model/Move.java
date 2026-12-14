package hu.rushhour.model;

import java.util.Objects;

public final class Move {

    private final char vehicleId;
    private final Direction direction;
    private final int steps;

    public Move(char vehicleId, Direction direction, int steps) {
        if (steps <= 0) {
            throw new IllegalArgumentException("A lepesszamnak pozitiv egesz szamnak kell lennie.");
        }
        this.vehicleId = Character.toUpperCase(vehicleId);
        this.direction = Objects.requireNonNull(direction, "Az irany nem lehet null.");
        this.steps = steps;
    }

    public char getVehicleId() {
        return vehicleId;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getSteps() {
        return steps;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Move that)) {
            return false;
        }
        return vehicleId == that.vehicleId
                && steps == that.steps
                && direction == that.direction;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, direction, steps);
    }

    @Override
    public String toString() {
        return vehicleId + " " + direction + " " + steps;
    }
}
