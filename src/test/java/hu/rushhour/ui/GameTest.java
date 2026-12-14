package hu.rushhour.ui;

import hu.rushhour.db.HighScoreRepository;
import hu.rushhour.io.BoardRenderer;
import hu.rushhour.io.BoardTextRepository;
import hu.rushhour.io.GameStateJsonRepository;
import hu.rushhour.model.BoardState;
import hu.rushhour.model.Coordinate;
import hu.rushhour.model.Direction;
import hu.rushhour.model.HighScoreEntry;
import hu.rushhour.model.Move;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.SavedGameState;
import hu.rushhour.model.Vehicle;
import hu.rushhour.service.BoardValidator;
import hu.rushhour.service.GameEngine;
import hu.rushhour.service.RandomAiPlayer;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameTest {

    @Mock
    private RandomAiPlayer aiPlayer;

    @Mock
    private BoardTextRepository textRepository;

    @Mock
    private GameStateJsonRepository jsonRepository;

    @Mock
    private HighScoreRepository highScoreRepository;

    private GameEngine gameEngine;
    private BoardRenderer renderer;

    @BeforeEach
    void setUp() {
        gameEngine = new GameEngine(new BoardValidator());
        renderer = new BoardRenderer();
    }

    private BoardState createSimpleBoard() {
        return new BoardState(
                6,
                6,
                new Coordinate(2, 5),
                new Coordinate(3, 0),
                List.of(
                        new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 3, 4, 2, Orientation.HORIZONTAL)
                )
        );
    }

    private Game createGame(String scriptedInput, ByteArrayOutputStream outputBuffer) {
        Scanner scanner = new Scanner(
                new ByteArrayInputStream(scriptedInput.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8
        );
        PrintStream out = new PrintStream(outputBuffer, true, StandardCharsets.UTF_8);
        return new Game(
                gameEngine,
                aiPlayer,
                textRepository,
                jsonRepository,
                highScoreRepository,
                renderer,
                scanner,
                out
        );
    }

    @Test
    void givenWinningMoveForHumanWhenGameStartsThenRecordsHumanWinAndPrintsScores(@TempDir Path tempDir)
            throws IOException {
        Path boardFile = tempDir.resolve("board.txt");
        Files.writeString(boardFile, "stub", StandardCharsets.UTF_8);
        BoardState board = createSimpleBoard();

        when(textRepository.load(boardFile)).thenReturn(board);
        when(highScoreRepository.getHighScores()).thenReturn(List.of(new HighScoreEntry("Akos", 1)));

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Game game = createGame("Akos\nA R 4\n", output);

        game.start(new String[]{boardFile.toString()});

        verify(highScoreRepository).recordWin("Akos");
        String console = output.toString(StandardCharsets.UTF_8);
        assertTrue(console.contains("GRATULALOK, Akos!"));
        assertTrue(console.contains("HIGH SCORE RANGLISTA"));
    }

    @Test
    void givenAiWinningMoveWhenTurnSwitchesToAiThenRecordsAiWin(@TempDir Path tempDir) throws IOException {
        Path boardFile = tempDir.resolve("board.txt");
        Files.writeString(boardFile, "stub", StandardCharsets.UTF_8);
        BoardState board = createSimpleBoard();

        when(textRepository.load(boardFile)).thenReturn(board);
        when(aiPlayer.chooseMove(any())).thenReturn(Optional.of(new Move('B', Direction.LEFT, 4)));
        when(highScoreRepository.getHighScores()).thenReturn(List.of(new HighScoreEntry("AI", 1)));

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Game game = createGame("\nA R 1\n", output);

        game.start(new String[]{boardFile.toString()});

        verify(highScoreRepository).recordWin("AI");
        String console = output.toString(StandardCharsets.UTF_8);
        assertTrue(console.contains("A gepi jatekos (AI) nyert!"));
    }

    @Test
    void givenAiHasNoMovesWhenAiTurnRunsThenDeclaresStalemate(@TempDir Path tempDir) throws IOException {
        Path boardFile = tempDir.resolve("board.txt");
        Files.writeString(boardFile, "stub", StandardCharsets.UTF_8);
        BoardState board = createSimpleBoard();

        when(textRepository.load(boardFile)).thenReturn(board);
        when(aiPlayer.chooseMove(any())).thenReturn(Optional.empty());

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Game game = createGame("Akos\nA R 1\n", output);

        game.start(new String[]{boardFile.toString()});

        String console = output.toString(StandardCharsets.UTF_8);
        assertTrue(console.contains("patthelyzet"));
    }

    @Test
    void givenUtilityAndInvalidCommandsWhenGameRunsThenHandlesCommandsAndQuits(@TempDir Path tempDir)
            throws IOException {
        BoardState board = createSimpleBoard();
        Path missingFile = tempDir.resolve("missing.txt");
        SavedGameState savedState = new SavedGameState("Akos", true, 2, board);

        when(highScoreRepository.getHighScores()).thenReturn(List.of());
        when(textRepository.load(Path.of("in.txt"))).thenReturn(board);
        when(jsonRepository.load(Path.of("in.json"))).thenReturn(savedState);

        String commands = String.join("\n",
                "Akos",
                "",
                "help",
                "scores",
                "hibas",
                "A U 1",
                "save out.txt",
                "load in.txt",
                "savejson out.json",
                "loadjson in.json",
                "quit"
        ) + "\n";

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Game game = createGame(commands, output);

        game.start(new String[]{missingFile.toString()});

        verify(textRepository).save(any(), eq(Path.of("out.txt")));
        verify(jsonRepository).save(any(), eq(Path.of("out.json")));
        String console = output.toString(StandardCharsets.UTF_8);
        assertTrue(console.contains("Meg nincs rogzitett gyozelem."));
        assertTrue(console.contains("Hibas formatum!"));
        assertTrue(console.contains("Ervenytelen lepes!"));
        assertTrue(console.contains("Kilepes a jatekbol"));
    }

    @Test
    void givenRepositoryIoErrorsWhenCommandsExecuteThenHandlesGracefullyAndExits(@TempDir Path tempDir)
            throws IOException {
        Path brokenInit = tempDir.resolve("broken.txt");
        Files.writeString(brokenInit, "broken", StandardCharsets.UTF_8);

        when(textRepository.load(brokenInit)).thenThrow(new IOException("Hibas fajl"));
        doThrow(new IOException("Mentes hiba")).when(textRepository).save(any(), eq(Path.of("bad.txt")));
        when(textRepository.load(Path.of("bad.txt"))).thenThrow(new IOException("Betoltes hiba"));
        doThrow(new IOException("JSON mentes hiba")).when(jsonRepository).save(any(), eq(Path.of("bad.json")));
        when(jsonRepository.load(Path.of("bad.json"))).thenThrow(new IOException("JSON betoltes hiba"));

        String commands = String.join("\n",
                "Akos",
                "save bad.txt",
                "load bad.txt",
                "savejson bad.json",
                "loadjson bad.json",
                "exit"
        ) + "\n";

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Game game = createGame(commands, output);

        game.start(new String[]{brokenInit.toString()});

        String console = output.toString(StandardCharsets.UTF_8);
        assertTrue(console.contains("hibas bemeneti fajl"));
        assertTrue(console.contains("Hiba a palya mentesekor"));
        assertTrue(console.contains("Hiba a palya betoltesekor"));
        assertTrue(console.contains("Hiba a JSON mentesekor"));
        assertTrue(console.contains("Hiba a JSON visszatoltesekor"));
    }
}
