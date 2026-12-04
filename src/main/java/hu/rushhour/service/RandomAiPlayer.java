package hu.rushhour.service;

import hu.rushhour.model.BoardState;
import hu.rushhour.model.Move;
import hu.rushhour.model.Vehicle;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RandomAiPlayer {

    private static final Logger LOGGER = LoggerFactory.getLogger(RandomAiPlayer.class);

    private final GameEngine gameEngine;
    private final Random random;

    public RandomAiPlayer(GameEngine gameEngine, Random random) {
        this.gameEngine = Objects.requireNonNull(gameEngine, "A GameEngine nem lehet null.");
        this.random = Objects.requireNonNull(random, "A Random peldany nem lehet null.");
    }

    public Optional<Move> chooseMove(BoardState state) {
        List<Vehicle> vehicles = state.getVehicles();
        if (vehicles.isEmpty() || gameEngine.getAllValidMoves(state).isEmpty()) {
            LOGGER.warn("Nincs elerheto lepes a gepi jatekos szamara.");
            return Optional.empty();
        }
        while (true) {
            Vehicle selected = vehicles.get(random.nextInt(vehicles.size()));
            List<Move> validMoves = gameEngine.getValidMovesForVehicle(state, selected.getId());
            if (!validMoves.isEmpty()) {
                Move chosen = validMoves.get(random.nextInt(validMoves.size()));
                LOGGER.info("Gepi jatekos valasztott lepese: {}", chosen);
                return Optional.of(chosen);
            }
        }
    }
}