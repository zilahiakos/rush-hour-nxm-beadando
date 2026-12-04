package hu.rushhour.db;

import hu.rushhour.model.HighScoreEntry;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HighScoreRepositoryTest {

    private HighScoreRepository createInMemoryRepository() {
        String dbName = "rushhour_test_" + UUID.randomUUID();
        return new HighScoreRepository("jdbc:h2:mem:" + dbName + ";DB_CLOSE_DELAY=-1", "sa", "");
    }

    @Test
    void shouldRecordIncrementAndSortHighScores() {
        HighScoreRepository repository = createInMemoryRepository();
        assertTrue(repository.getHighScores().isEmpty());

        repository.recordWin("Bela");
        repository.recordWin("Anna");
        repository.recordWin("Anna");
        repository.recordWin("AI");

        List<HighScoreEntry> scores = repository.getHighScores();
        assertEquals(3, scores.size());
        assertEquals(new HighScoreEntry("Anna", 2), scores.get(0));
        assertEquals(new HighScoreEntry("AI", 1), scores.get(1));
        assertEquals(new HighScoreEntry("Bela", 1), scores.get(2));
    }

    @Test
    void shouldRejectBlankPlayerName() {
        HighScoreRepository repository = createInMemoryRepository();
        assertThrows(IllegalArgumentException.class, () -> repository.recordWin("   "));
        assertThrows(IllegalArgumentException.class, () -> repository.recordWin(null));
    }
}