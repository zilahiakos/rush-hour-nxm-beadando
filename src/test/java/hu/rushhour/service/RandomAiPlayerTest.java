package hu.rushhour.service;

import hu.rushhour.model.BoardState;
import hu.rushhour.model.Coordinate;
import hu.rushhour.model.Direction;
import hu.rushhour.model.Move;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Vehicle;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RandomAiPlayerTest {

    @Mock
    private GameEngine mockEngine;

    @Mock
    private Random mockRandom;

    @Test
    void shouldRetryUntilVehicleWithValidMovesIsSelected() {
        BoardState state = new BoardState(
                6, 6,
                new Coordinate(2, 5),
                new Coordinate(3, 0),
                List.of(
                        new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 3, 4, 2, Orientation.HORIZONTAL)
                )
        );
        Move expectedMove = new Move('B', Direction.LEFT, 2);

        when(mockEngine.getAllValidMoves(state)).thenReturn(List.of(expectedMove));
        when(mockRandom.nextInt(2)).thenReturn(0, 1);
        when(mockEngine.getValidMovesForVehicle(state, 'A')).thenReturn(List.of());
        when(mockEngine.getValidMovesForVehicle(state, 'B')).thenReturn(List.of(expectedMove));
        when(mockRandom.nextInt(1)).thenReturn(0);

        RandomAiPlayer aiPlayer = new RandomAiPlayer(mockEngine, mockRandom);
        Optional<Move> chosen = aiPlayer.chooseMove(state);

        assertEquals(Optional.of(expectedMove), chosen);
        verify(mockEngine).getValidMovesForVehicle(state, 'A');
        verify(mockEngine).getValidMovesForVehicle(state, 'B');
    }

    @Test
    void shouldReturnEmptyWhenNoValidMovesExist() {
        BoardState state = new BoardState(
                6, 6,
                new Coordinate(2, 5),
                new Coordinate(3, 0),
                List.of(
                        new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 3, 4, 2, Orientation.HORIZONTAL)
                )
        );
        when(mockEngine.getAllValidMoves(state)).thenReturn(List.of());

        RandomAiPlayer aiPlayer = new RandomAiPlayer(mockEngine, mockRandom);
        assertTrue(aiPlayer.chooseMove(state).isEmpty());
    }
}