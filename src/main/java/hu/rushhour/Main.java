package hu.rushhour;

import hu.rushhour.db.HighScoreRepository;
import hu.rushhour.io.BoardRenderer;
import hu.rushhour.io.BoardTextRepository;
import hu.rushhour.io.GameStateJsonRepository;
import hu.rushhour.service.BoardValidator;
import hu.rushhour.service.GameEngine;
import hu.rushhour.service.RandomAiPlayer;
import hu.rushhour.ui.Game;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Scanner;

public final class Main {

    private static final String JDBC_URL = "jdbc:h2:./data/rushhour";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    private Main() {
    }

    public static void main(String[] args) {
        BoardValidator validator = new BoardValidator();
        GameEngine gameEngine = new GameEngine(validator);
        RandomAiPlayer aiPlayer = new RandomAiPlayer(gameEngine, new Random());
        BoardTextRepository textRepository = new BoardTextRepository(validator);
        GameStateJsonRepository jsonRepository = new GameStateJsonRepository(validator);
        HighScoreRepository highScoreRepository = new HighScoreRepository(JDBC_URL, DB_USER, DB_PASSWORD);
        BoardRenderer renderer = new BoardRenderer();

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            Game game = new Game(
                    gameEngine,
                    aiPlayer,
                    textRepository,
                    jsonRepository,
                    highScoreRepository,
                    renderer,
                    scanner,
                    System.out
            );
            game.start(args);
        }
    }
}
