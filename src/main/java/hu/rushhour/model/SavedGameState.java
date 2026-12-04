package hu.rushhour.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class SavedGameState {

    private final String playerName;
    private final boolean humanTurn;
    private final int moveCount;
    private final BoardState boardState;

    @JsonCreator
    public SavedGameState(
            @JsonProperty("playerName") String playerName,
            @JsonProperty("humanTurn") boolean humanTurn,
            @JsonProperty("moveCount") int moveCount,
            @JsonProperty("boardState") BoardState boardState) {
        this.playerName = Objects.requireNonNull(playerName, "A jatekos neve nem lehet null.");
        this.humanTurn = humanTurn;
        this.moveCount = moveCount;
        this.boardState = Objects.requireNonNull(boardState, "A palya allapota nem lehet null.");
    }

    public String getPlayerName() {
        return playerName;
    }

    public boolean isHumanTurn() {
        return humanTurn;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public BoardState getBoardState() {
        return boardState;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SavedGameState that)) {
            return false;
        }
        return humanTurn == that.humanTurn
                && moveCount == that.moveCount
                && playerName.equals(that.playerName)
                && boardState.equals(that.boardState);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerName, humanTurn, moveCount, boardState);
    }

    @Override
    public String toString() {
        return "SavedGameState{playerName='" + playerName
                + "', humanTurn=" + humanTurn
                + ", moveCount=" + moveCount + "}";
    }
}