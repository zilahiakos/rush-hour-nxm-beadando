package hu.rushhour.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class Vehicle {

    private final char id;
    private final int row;
    private final int col;
    private final int length;
    private final Orientation orientation;

    @JsonCreator
    public Vehicle(
            @JsonProperty("id") char id,
            @JsonProperty("row") int row,
            @JsonProperty("col") int col,
            @JsonProperty("length") int length,
            @JsonProperty("orientation") Orientation orientation) {
    if (length < 2) {
            throw new IllegalArgumentException("A jarmu hosszanak legalabb 2-nek kell lennie.");
        }
        }
        this.id = Character.toUpperCase(id);
        this.row = row;
        this.col = col;
        this.length = length;
        this.orientation = Objects.requireNonNull(orientation, "Az orientacio nem lehet null.");
    }

    public char getId() {
        return id;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public List<Coordinate> occupiedCells() {
        List<Coordinate> cells = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            int r = orientation == Orientation.VERTICAL ? row + i : row;
            int c = orientation == Orientation.HORIZONTAL ? col + i : col;
            cells.add(new Coordinate(r, c));
        }
        return Collections.unmodifiableList(cells);
    }

    public Vehicle moved(Direction direction, int steps) {
        Objects.requireNonNull(direction, "Az irany nem lehet null.");
        if (direction.getOrientation() != orientation) {
            throw new IllegalArgumentException("A jarmu csak a sajat tengelye menten mozoghat.");
        }
        int newRow = row + direction.getRowDelta() * steps;
        int newCol = col + direction.getColDelta() * steps;
        return new Vehicle(id, newRow, newCol, length, orientation);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Vehicle that)) {
            return false;
        }
        return id == that.id
                && row == that.row
                && col == that.col
                && length == that.length
                && orientation == that.orientation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, row, col, length, orientation);
    }

    @Override
    public String toString() {
        return "Vehicle{id=" + id + ", row=" + row + ", col=" + col
                + ", length=" + length + ", orientation=" + orientation + "}";
    }
}
