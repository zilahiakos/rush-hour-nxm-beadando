package hu.rushhour.model;

import java.util.Objects;

public final class HighScoreEntry {

    private final String playerName;
    private final int wins;

    public HighScoreEntry(String playerName, int wins) {
        this.playerName = Objects.requireNonNull(playerName, "A jatekos neve nem lehet null.");
        this.wins = wins;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getWins() {
        return wins;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof HighScoreEntry that)) {
            return false;
        }
        return wins == that.wins && playerName.equals(that.playerName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerName, wins);
    }

    @Override
    public String toString() {
        return "HighScoreEntry{playerName='" + playerName + "', wins=" + wins + "}";
    }
}