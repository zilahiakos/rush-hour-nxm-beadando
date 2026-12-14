package hu.rushhour.io;

import hu.rushhour.model.BoardState;
import hu.rushhour.model.SavedGameState;
import hu.rushhour.service.BoardValidator;
import hu.rushhour.service.GameEngine;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameStateJsonRepositoryTest {

    private GameStateJsonRepository repository;
    private GameEngine engine;

    @BeforeEach
    void setUp() {
        BoardValidator validator = new BoardValidator();
        repository = new GameStateJsonRepository(validator);
        engine = new GameEngine(validator);
    }

    @Test
    void givenValidSavedGameStateWhenSaveAndLoadAreCalledThenRestoresExactState(@TempDir Path tempDir)
            throws IOException {
        BoardState board = engine.createDefaultBoard();
        SavedGameState original = new SavedGameState("TesztJatekos", true, 5, board);
        Path jsonFile = tempDir.resolve("saves/game.json");

        repository.save(original, jsonFile);
        SavedGameState loaded = repository.load(jsonFile);

        assertEquals(original, loaded);
    }

    @Test
    void givenCorruptJsonFileWhenLoadIsCalledThenThrowsIoException(@TempDir Path tempDir) throws IOException {
        Path corrupt = tempDir.resolve("corrupt.json");
        Files.writeString(corrupt, "{not-valid-json", StandardCharsets.UTF_8);

        assertThrows(IOException.class, () -> repository.load(corrupt));
    }
}
