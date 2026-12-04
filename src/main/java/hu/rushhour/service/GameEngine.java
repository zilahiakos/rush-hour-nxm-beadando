package hu.rushhour.service;

import hu.rushhour.model.BoardState;
import hu.rushhour.model.Coordinate;
import hu.rushhour.model.Direction;
import hu.rushhour.model.Move;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Vehicle;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameEngine {

    private static final Logger LOGGER = LoggerFactory.getLogger(GameEngine.class);
    private final BoardValidator validator;

    public GameEngine(BoardValidator validator) {
        this.validator = Objects.requireNonNull(validator, "A validator nem lehet null.");
    }

    public BoardState createDefaultBoard() {
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL),
                new Vehicle('B', 3, 10, 2, Orientation.HORIZONTAL),
                new Vehicle('C', 1, 3, 3, Orientation.VERTICAL),
                new Vehicle('D', 0, 5, 3, Orientation.VERTICAL),
                new Vehicle('E', 3, 6, 3, Orientation.VERTICAL),
                new Vehicle('F', 1, 8, 3, Orientation.VERTICAL),
                new Vehicle('G', 0, 0, 3, Orientation.HORIZONTAL),
                new Vehicle('H', 5, 8, 3, Orientation.HORIZONTAL),
                new Vehicle('I', 4, 2, 2, Orientation.HORIZONTAL),
                new Vehicle('J', 0, 9, 2, Orientation.HORIZONTAL)
        );
        BoardState state = new BoardState(
                6,
                12,
                new Coordinate(2, 11),
                new Coordinate(3, 0),
                vehicles
        );
        validator.validate(state);
        return state;
    }

    public boolean isValidMove(BoardState state, Move move) {
        if (state == null || move == null || move.getSteps() <= 0) {
            return false;
        }
        Optional<Vehicle> optionalVehicle = state.findVehicle(move.getVehicleId());
        if (optionalVehicle.isEmpty()) {
            return false;
        }
        Vehicle vehicle = optionalVehicle.get();
        if (vehicle.getOrientation() != move.getDirection().getOrientation()) {
            return false;
        }

        char[][] grid = state.toGrid();
        Direction direction = move.getDirection();
        for (int step = 1; step <= move.getSteps(); step++) {
            Coordinate nextCell = leadingCellAfterStep(vehicle, direction, step);
            if (nextCell.getRow() < 0 || nextCell.getRow() >= state.getRows()
                    || nextCell.getCol() < 0 || nextCell.getCol() >= state.getCols()) {
                return false;
            }
            if (grid[nextCell.getRow()][nextCell.getCol()] != BoardState.EMPTY_CELL) {
                return false;
            }
        }
        return true;
    }

    public BoardState applyMove(BoardState state, Move move) {
        if (!isValidMove(state, move)) {
            throw new IllegalArgumentException("Ervenytelen lepes: " + move);
        }
        List<Vehicle> updatedVehicles = new ArrayList<>(state.getVehicles().size());
        for (Vehicle vehicle : state.getVehicles()) {
            if (vehicle.getId() == move.getVehicleId()) {
                updatedVehicles.add(vehicle.moved(move.getDirection(), move.getSteps()));
            } else {
                updatedVehicles.add(vehicle);
            }
        }
        LOGGER.info("Lepes vegrehajtva: {}", move);
        return new BoardState(
                state.getRows(),
                state.getCols(),
                state.getExitA(),
                state.getExitB(),
                updatedVehicles
        );
    }

    public List<Move> getValidMovesForVehicle(BoardState state, char vehicleId) {
        Optional<Vehicle> optionalVehicle = state.findVehicle(vehicleId);
        if (optionalVehicle.isEmpty()) {
            return List.of();
        }
        Vehicle vehicle = optionalVehicle.get();
        List<Direction> directions = vehicle.getOrientation() == Orientation.HORIZONTAL
                ? List.of(Direction.LEFT, Direction.RIGHT)
                : List.of(Direction.UP, Direction.DOWN);

        List<Move> moves = new ArrayList<>();
        for (Direction direction : directions) {
            int step = 1;
            while (true) {
                Move candidate = new Move(vehicle.getId(), direction, step);
                if (!isValidMove(state, candidate)) {
                    break;
                }
                moves.add(candidate);
                step++;
            }
        }
        return moves;
    }

    public List<Move> getAllValidMoves(BoardState state) {
        List<Move> allMoves = new ArrayList<>();
        for (Vehicle vehicle : state.getVehicles()) {
            allMoves.addAll(getValidMovesForVehicle(state, vehicle.getId()));
        }
        return allMoves;
    }

    public Optional<Winner> getWinner(BoardState state) {
        Optional<Vehicle> heroA = state.findVehicle(BoardState.HUMAN_HERO_ID);
        if (heroA.isPresent() && heroA.get().occupiedCells().contains(state.getExitA())) {
            return Optional.of(Winner.HUMAN);
        }
        Optional<Vehicle> heroB = state.findVehicle(BoardState.AI_HERO_ID);
        if (heroB.isPresent() && heroB.get().occupiedCells().contains(state.getExitB())) {
            return Optional.of(Winner.AI);
        }
        return Optional.empty();
    }

    private Coordinate leadingCellAfterStep(Vehicle vehicle, Direction direction, int step) {
        return switch (direction) {
            case RIGHT -> new Coordinate(vehicle.getRow(), vehicle.getCol() + vehicle.getLength() - 1 + step);
            case LEFT -> new Coordinate(vehicle.getRow(), vehicle.getCol() - step);
            case DOWN -> new Coordinate(vehicle.getRow() + vehicle.getLength() - 1 + step, vehicle.getCol());
            case UP -> new Coordinate(vehicle.getRow() - step, vehicle.getCol());
            default -> throw new IllegalStateException("Nem tamogatott irany: " + direction);
        };
    }
}