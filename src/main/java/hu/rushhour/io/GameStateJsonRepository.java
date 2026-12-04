package hu.rushhour.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import hu.rushhour.model.SavedGameState;
import hu.rushhour.service.BoardValidator;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameStateJsonRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(GameStateJsonRepository.class);

    private final ObjectMapper objectMapper;
    private final BoardValidator validator;

    public GameStateJsonRepository(BoardValidator validator) {
        this.validator = Objects.requireNonNull(validator, "A validator nem lehet null.");
        this.objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void save(SavedGameState savedState, Path path) throws IOException {
        Objects.requireNonNull(savedState, "A mentendo allapot nem lehet null.");
        validator.validate(savedState.getBoardState());
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        objectMapper.writeValue(path.toFile(), savedState);
        LOGGER.info("Jatekallas JSON-ba mentve: {}", path);
    }

    public SavedGameState load(Path path) throws IOException {
        SavedGameState loaded = objectMapper.readValue(path.toFile(), SavedGameState.class);
        validator.validate(loaded.getBoardState());
        LOGGER.info("Jatekallas JSON-bol betoltve: {}", path);
        return loaded;
    }
}