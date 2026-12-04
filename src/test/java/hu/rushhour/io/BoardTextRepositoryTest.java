package hu.rushhour.io;

import hu.rushhour.model.BoardState;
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

class BoardTextRepositoryTest {

    private BoardTextRepository repository;
    private GameEngine engine;

    @BeforeEach
    void setUp() {
        BoardValidator validator = new BoardValidator();
        repository = new BoardTextRepository(validator);
        engine = new GameEngine(validator);
    }

    @Test
    void shouldSaveAndLoadBoardState(@TempDir Path tempDir) throws IOException {
        BoardState original = engine.createDefaultBoard();
        Path file = tempDir.resolve("sub/saved_board.txt");

        repository.save(original, file);
        BoardState loaded = repository.load(file);

        assertEquals(original, loaded);
    }

    @Test
    void shouldRejectInvalidFileContent(@TempDir Path tempDir) throws IOException {
        Path badFile = tempDir.resolve("bad.txt");
        Files.writeString(badFile, "6 12\nINVALID_LINE\n", StandardCharsets.UTF_8);

        assertThrows(IllegalArgumentException.class, () -> repository.load(badFile));
    }

    @Test
    void shouldRejectInvalidOrientation(@TempDir Path tempDir) throws IOException {
        Path badOrientation = tempDir.resolve("bad_orient.txt");
        String content = "6 6\nEXIT_A 2 5\nEXIT_B 3 0\nA 2 0 2 X\nB 3 4 2 H\n";
        Files.writeString(badOrientation, content, StandardCharsets.UTF_8);

        assertThrows(IllegalArgumentException.class, () -> repository.load(badOrientation));
    }

    @Test
    void shouldThrowOnMissingFile(@TempDir Path tempDir) {
        Path missing = tempDir.resolve("does_not_exist.txt");
        assertThrows(IOException.class, () -> repository.load(missing));
    }
}