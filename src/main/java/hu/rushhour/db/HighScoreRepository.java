package hu.rushhour.db;

import hu.rushhour.model.HighScoreEntry;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HighScoreRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(HighScoreRepository.class);

    private final String jdbcUrl;
    private final String username;
    private final String password;

    public HighScoreRepository(String jdbcUrl, String username, String password) {
        this.jdbcUrl = Objects.requireNonNull(jdbcUrl, "A JDBC URL nem lehet null.");
        this.username = Objects.requireNonNull(username, "A felhasznalonev nem lehet null.");
        this.password = Objects.requireNonNull(password, "A jelszo nem lehet null.");
        initSchema();
    }

    private void initSchema() {
        String sql = "CREATE TABLE IF NOT EXISTS high_scores ("
                + "player_name VARCHAR(100) PRIMARY KEY, "
                + "wins INT NOT NULL DEFAULT 0"
                + ")";
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Nem sikerult inicializalni az adatbazis semat.", e);
        }
    }

    public void recordWin(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("A jatekos neve nem lehet ures.");
        }
        String normalized = playerName.trim();
        String selectSql = "SELECT wins FROM high_scores WHERE player_name = ?";
        String insertSql = "INSERT INTO high_scores (player_name, wins) VALUES (?, 1)";
        String updateSql = "UPDATE high_scores SET wins = wins + 1 WHERE player_name = ?";

        try (Connection connection = getConnection();
             PreparedStatement selectStmt = connection.prepareStatement(selectSql)) {
            selectStmt.setString(1, normalized);
            try (ResultSet rs = selectStmt.executeQuery()) {
                if (rs.next()) {
                    try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                        updateStmt.setString(1, normalized);
                        updateStmt.executeUpdate();
                    }
                } else {
                    try (PreparedStatement insertStmt = connection.prepareStatement(insertSql)) {
                        insertStmt.setString(1, normalized);
                        insertStmt.executeUpdate();
                    }
                }
            }
            LOGGER.info("Gyozelem rogzitve az adatbazisban: {}", normalized);
        } catch (SQLException e) {
            throw new IllegalStateException("Adatbazis hiba a gyozelem mentese kozben.", e);
        }
    }

    public List<HighScoreEntry> getHighScores() {
        String sql = "SELECT player_name, wins FROM high_scores ORDER BY wins DESC, player_name ASC";
        List<HighScoreEntry> result = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(new HighScoreEntry(rs.getString("player_name"), rs.getInt("wins")));
            }
            return result;
        } catch (SQLException e) {
            throw new IllegalStateException("Adatbazis hiba a ranglista lekerdezese kozben.", e);
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, username, password);
    }
}