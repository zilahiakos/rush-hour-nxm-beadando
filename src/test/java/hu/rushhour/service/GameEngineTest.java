package hu.rushhour.service;

import hu.rushhour.model.BoardState;
import hu.rushhour.model.Coordinate;
import hu.rushhour.model.Direction;
import hu.rushhour.model.Move;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Vehicle;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEngineTest {

    private GameEngine engine;

    @BeforeEach
    void setUp() {
        engine = new GameEngine(new BoardValidator());
    }

    @Test
    void shouldCreateValidDefaultBoard() {
        BoardState board = engine.createDefaultBoard();
        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
        assertTrue(engine.getWinner(board).isEmpty());
        assertFalse(engine.getAllValidMoves(board).isEmpty());
    }

    @Test
    void shouldAllowValidLongSlideAndBlockInvalidMoves() {
        BoardState board = new BoardState(
                6, 6,
                new Coordinate(2, 5),
                new Coordinate(3, 0),
                List.of(
                        new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 3, 4, 2, Orientation.HORIZONTAL),
                        new Vehicle('C', 0, 3, 2, Orientation.VERTICAL)
                )
        );

        assertTrue(engine.isValidMove(board, new Move('A', Direction.RIGHT, 4)));
        assertTrue(engine.isValidMove(board, new Move('C', Direction.DOWN, 4)));
        assertFalse(engine.isValidMove(board, new Move('A', Direction.UP, 1)));
        assertFalse(engine.isValidMove(board, new Move('A', Direction.LEFT, 1)));
        assertFalse(engine.isValidMove(board, new Move('A', Direction.RIGHT, 5)));
        assertFalse(engine.isValidMove(board, new Move('A', Direction.RIGHT, 0)));
        assertFalse(engine.isValidMove(board, new Move('Z', Direction.RIGHT, 1)));
        assertFalse(engine.isValidMove(null, new Move('A', Direction.RIGHT, 1)));
    }

    @Test
    void shouldRejectJumpingOverAnotherVehicle() {
        BoardState board = engine.createDefaultBoard();
        assertTrue(engine.isValidMove(board, new Move('A', Direction.RIGHT, 1)));
        assertFalse(engine.isValidMove(board, new Move('A', Direction.RIGHT, 2)));
        assertFalse(engine.isValidMove(board, new Move('A', Direction.RIGHT, 3)));
    }

    @Test
    void shouldApplyMoveImmutablyAndDetectHumanWin() {
        BoardState board = new BoardState(
                6, 6,
                new Coordinate(2, 5),
                new Coordinate(3, 0),
                List.of(
                        new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 3, 4, 2, Orientation.HORIZONTAL)
                )
        );

        BoardState next = engine.applyMove(board, new Move('A', Direction.RIGHT, 4));
        assertEquals(0, board.findVehicle('A').orElseThrow().getCol());
        assertEquals(4, next.findVehicle('A').orElseThrow().getCol());
        assertEquals(Optional.of(Winner.HUMAN), engine.getWinner(next));
    }

    @Test
    void shouldDetectAiWin() {
        BoardState board = new BoardState(
                6, 6,
                new Coordinate(2, 5),
                new Coordinate(3, 0),
                List.of(
                        new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 3, 4, 2, Orientation.HORIZONTAL)
                )
        );

        BoardState next = engine.applyMove(board, new Move('B', Direction.LEFT, 4));
        assertEquals(Optional.of(Winner.AI), engine.getWinner(next));
    }

    @Test
    void shouldThrowOnInvalidApplyMove() {
        BoardState board = engine.createDefaultBoard();
        assertThrows(IllegalArgumentException.class,
                () -> engine.applyMove(board, new Move('A', Direction.LEFT, 1)));
    }

    @Test
    void shouldReturnEmptyMovesForUnknownVehicle() {
        BoardState board = engine.createDefaultBoard();
        assertTrue(engine.getValidMovesForVehicle(board, 'Z').isEmpty());
    }
}