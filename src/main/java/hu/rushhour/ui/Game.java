package hu.rushhour.ui;

import hu.rushhour.db.HighScoreRepository;
import hu.rushhour.io.BoardRenderer;
import hu.rushhour.io.BoardTextRepository;
import hu.rushhour.io.GameStateJsonRepository;
import hu.rushhour.model.BoardState;
import hu.rushhour.model.Direction;
import hu.rushhour.model.HighScoreEntry;
import hu.rushhour.model.Move;
import hu.rushhour.model.SavedGameState;
import hu.rushhour.service.GameEngine;
import hu.rushhour.service.RandomAiPlayer;
import hu.rushhour.service.Winner;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Game {

    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);
    private static final String DEFAULT_INPUT_FILE = "board.txt";
    private static final String AI_PLAYER_NAME = "AI";

    private final GameEngine gameEngine;
    private final RandomAiPlayer aiPlayer;
    private final BoardTextRepository textRepository;
    private final GameStateJsonRepository jsonRepository;
    private final HighScoreRepository highScoreRepository;
    private final BoardRenderer renderer;
    private final Scanner scanner;
    private final PrintStream out;

    public Game(
            GameEngine gameEngine,
            RandomAiPlayer aiPlayer,
            BoardTextRepository textRepository,
            GameStateJsonRepository jsonRepository,
            HighScoreRepository highScoreRepository,
            BoardRenderer renderer,
            Scanner scanner,
            PrintStream out) {
        this.gameEngine = gameEngine;
        this.aiPlayer = aiPlayer;
        this.textRepository = textRepository;
        this.jsonRepository = jsonRepository;
        this.highScoreRepository = highScoreRepository;
        this.renderer = renderer;
        this.scanner = scanner;
        this.out = out;
    }

    public void start(String[] args) {
        out.println("=== RUSH HOUR NxM (2 jatekos) ===");
        out.print("Add meg a neved: ");
        String inputName = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        String playerName = inputName.isEmpty() ? "Jatekos" : inputName;

        Path initialPath = (args != null && args.length > 0)
                ? Path.of(args[0])
                : Path.of(DEFAULT_INPUT_FILE);
        BoardState state = loadInitialBoard(initialPath);

        boolean humanTurn = true;
        int moveCount = 0;

        printHelp();
        while (true) {
            out.println();
            out.println(renderer.render(state));

            Optional<Winner> winner = gameEngine.getWinner(state);
            if (winner.isPresent()) {
                handleWin(winner.get(), playerName, moveCount);
                return;
            }

            if (humanTurn) {
                out.printf("[%s kore | %d. lepes] Parancs (pl. 'A R 2', 'help'): ",
                        playerName, moveCount + 1);
                if (!scanner.hasNextLine()) {
                    return;
                }
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (line.equalsIgnoreCase("quit") || line.equalsIgnoreCase("exit")) {
                    out.println("Kilepes a jatekbol. Viszlat!");
                    return;
                }
                if (line.equalsIgnoreCase("help")) {
                    printHelp();
                    continue;
                }
                if (line.equalsIgnoreCase("scores")) {
                    printHighScores();
                    continue;
                }
                if (line.toLowerCase().startsWith("loadjson ")) {
                    Optional<SavedGameState> loaded = handleJsonLoad(line.substring(9).trim());
                    if (loaded.isPresent()) {
                        playerName = loaded.get().getPlayerName();
                        humanTurn = loaded.get().isHumanTurn();
                        moveCount = loaded.get().getMoveCount();
                        state = loaded.get().getBoardState();
                    }
                    continue;
                }
                if (line.toLowerCase().startsWith("savejson ")) {
                    handleJsonSave(new SavedGameState(playerName, true, moveCount, state),
                            line.substring(9).trim());
                    continue;
                }
                if (line.toLowerCase().startsWith("load ")) {
                    Optional<BoardState> loadedBoard = handleTextLoad(line.substring(5).trim());
                    if (loadedBoard.isPresent()) {
                        state = loadedBoard.get();
                        moveCount = 0;
                        humanTurn = true;
                    }
                    continue;
                }
                if (line.toLowerCase().startsWith("save ")) {
                    handleTextSave(state, line.substring(5).trim());
                    continue;
                }

                Optional<Move> parsedMove = parseMove(line);
                if (parsedMove.isEmpty()) {
                    out.println("Hibas formatum! Hasznalat: <JARMU> <U|D|L|R> <LEPESSZAM> (pl. A R 2)");
                    continue;
                }
                Move move = parsedMove.get();
                if (!gameEngine.isValidMove(state, move)) {
                    out.println("Ervenytelen lepes! Ellenorizd az iranyt, az akadalyokat es a tabla hatarait.");
                    continue;
                }
                state = gameEngine.applyMove(state, move);
                moveCount++;
                humanTurn = false;
            } else {
                Optional<Move> aiMove = aiPlayer.chooseMove(state);
                if (aiMove.isEmpty()) {
                    out.println("A gepi jatekos nem tud lepni! Dontetlen / patthelyzet.");
                    return;
                }
                Move move = aiMove.get();
                out.println("Gepi jatekos lepese: " + move);
                state = gameEngine.applyMove(state, move);
                moveCount++;
                humanTurn = true;
            }
        }
    }

    private BoardState loadInitialBoard(Path path) {
        if (Files.exists(path)) {
            try {
                BoardState loaded = textRepository.load(path);
                out.println("Kezdopalya betoltve fajlbol: " + path);
                return loaded;
            } catch (IOException | IllegalArgumentException e) {
                LOGGER.warn("Nem sikerult betolteni a bemeneti fajlt ({}), alapertelmezett palya indul.",
                        path, e);
                out.println("Figyelmeztetes: hibas bemeneti fajl (" + e.getMessage()
                        + "), alapertelmezett 6x12-es palya indul.");
            }
        } else {
            LOGGER.info("Bemeneti fajl nem talalhato ({}), alapertelmezett palya indul.", path);
            out.println("Bemeneti fajl nem talalhato (" + path
                    + "), alapertelmezett 6x12-es palya indul.");
        }
        return gameEngine.createDefaultBoard();
    }

    private Optional<Move> parseMove(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length != 3 || parts[0].length() != 1) {
            return Optional.empty();
        }
        try {
            char vehicleId = parts[0].charAt(0);
            Direction direction = Direction.fromToken(parts[1]);
            int steps = Integer.parseInt(parts[2]);
            return Optional.of(new Move(vehicleId, direction, steps));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private void handleWin(Winner winner, String playerName, int moveCount) {
        if (winner == Winner.HUMAN) {
            out.printf("GRATULALOK, %s! Kivezetted az A celjarmuvet %d lepes alatt!%n",
                    playerName, moveCount);
            highScoreRepository.recordWin(playerName);
        } else {
            out.printf("A gepi jatekos (AI) nyert! Kivezette a B celjarmuvet %d lepes alatt.%n",
                    moveCount);
            highScoreRepository.recordWin(AI_PLAYER_NAME);
        }
        printHighScores();
    }

    private Optional<BoardState> handleTextLoad(String filePath) {
        try {
            BoardState loaded = textRepository.load(Path.of(filePath));
            out.println("Palya sikeresen betoltve: " + filePath);
            return Optional.of(loaded);
        } catch (IOException | IllegalArgumentException e) {
            out.println("Hiba a palya betoltesekor: " + e.getMessage());
            return Optional.empty();
        }
    }

    private void handleTextSave(BoardState state, String filePath) {
        try {
            textRepository.save(state, Path.of(filePath));
            out.println("Aktualis palya elmentve: " + filePath);
        } catch (IOException | IllegalArgumentException e) {
            out.println("Hiba a palya mentesekor: " + e.getMessage());
        }
    }

    private void handleJsonSave(SavedGameState savedState, String filePath) {
        try {
            jsonRepository.save(savedState, Path.of(filePath));
            out.println("Jatekallas JSON-ba mentve: " + filePath);
        } catch (IOException | IllegalArgumentException e) {
            out.println("Hiba a JSON mentesekor: " + e.getMessage());
        }
    }

    private Optional<SavedGameState> handleJsonLoad(String filePath) {
        try {
            SavedGameState loaded = jsonRepository.load(Path.of(filePath));
            out.println("Jatekallas visszatoltve JSON-bol: " + filePath);
            return Optional.of(loaded);
        } catch (IOException | IllegalArgumentException e) {
            out.println("Hiba a JSON visszatoltesekor: " + e.getMessage());
            return Optional.empty();
        }
    }

    private void printHighScores() {
        List<HighScoreEntry> entries = highScoreRepository.getHighScores();
        out.println();
        out.println("=== HIGH SCORE RANGLISTA ===");
        if (entries.isEmpty()) {
            out.println("Meg nincs rogzitett gyozelem.");
            return;
        }
        out.printf("%-5s %-25s %s%n", "Hely", "Jatekos", "Gyozelmek");
        out.println("----------------------------------------");
        for (int i = 0; i < entries.size(); i++) {
            HighScoreEntry entry = entries.get(i);
            out.printf("%-5d %-25s %d%n", i + 1, entry.getPlayerName(), entry.getWins());
        }
    }

    private void printHelp() {
        out.println("Elerheto parancsok:");
        out.println("  <ID> <U|D|L|R> <LEPES>  - Jarmu csusztatasa (pl. A R 2 vagy C U 1)");
        out.println("  load <fajl.txt>         - Palya betoltese szovegfajlbol");
        out.println("  save <fajl.txt>         - Palyaallapot kiirasa szovegfajlba");
        out.println("  savejson <fajl.json>    - Folyamatban levo jatek mentese JSON-ba");
        out.println("  loadjson <fajl.json>    - Mentett jatek folytatasa JSON-bol");
        out.println("  scores                  - High score tablazat megjelenitese");
        out.println("  help                    - Parancsok listazasa");
        out.println("  quit                    - Kilepes");
    }
}