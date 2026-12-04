package hu.rushhour.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class BoardState {

    public static final char HUMAN_HERO_ID = 'A';
    public static final char AI_HERO_ID = 'B';
    public static final char EMPTY_CELL = '.';

    private final int rows;
    private final int cols;
    private final Coordinate exitA;
    private final Coordinate exitB;
    private final List<Vehicle> vehicles;

    @JsonCreator
    public BoardState(
            @JsonProperty("rows") int rows,
            @JsonProperty("cols") int cols,
            @JsonProperty("exitA") Coordinate exitA,
            @JsonProperty("exitB") Coordinate exitB,
            @JsonProperty("vehicles") List<Vehicle> vehicles) {
        this.rows = rows;
        this.cols = cols;
        this.exitA = Objects.requireNonNull(exitA, "A kijarat (A) nem lehet null.");
        this.exitB = Objects.requireNonNull(exitB, "A kijarat (B) nem lehet null.");
        this.vehicles = List.copyOf(Objects.requireNonNull(vehicles, "A jarmuvek listaja nem lehet null."));
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Coordinate getExitA() {
        return exitA;
    }

    public Coordinate getExitB() {
        return exitB;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public Optional<Vehicle> findVehicle(char id) {
        char normalized = Character.toUpperCase(id);
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getId() == normalized) {
                return Optional.of(vehicle);
            }
        }
        return Optional.empty();
    }

    public char[][] toGrid() {
        char[][] grid = new char[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = EMPTY_CELL;
            }
        }
        for (Vehicle vehicle : vehicles) {
            for (Coordinate cell : vehicle.occupiedCells()) {
                if (cell.getRow() >= 0 && cell.getRow() < rows
                        && cell.getCol() >= 0 && cell.getCol() < cols) {
                    grid[cell.getRow()][cell.getCol()] = vehicle.getId();
                }
            }
        }
        return grid;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof BoardState that)) {
            return false;
        }
        return rows == that.rows
                && cols == that.cols
                && exitA.equals(that.exitA)
                && exitB.equals(that.exitB)
                && vehicles.equals(that.vehicles);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, cols, exitA, exitB, vehicles);
    }

    @Override
    public String toString() {
        return "BoardState{rows=" + rows + ", cols=" + cols
                + ", exitA=" + exitA + ", exitB=" + exitB
                + ", vehicles=" + vehicles.size() + "}";
    }
}