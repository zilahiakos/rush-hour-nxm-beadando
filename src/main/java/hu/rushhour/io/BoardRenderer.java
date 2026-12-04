package hu.rushhour.io;

import hu.rushhour.model.BoardState;
import hu.rushhour.model.Coordinate;

public class BoardRenderer {

    public String render(BoardState state) {
        char[][] grid = state.toGrid();
        StringBuilder sb = new StringBuilder();

        sb.append("      ");
        for (int c = 0; c < state.getCols(); c++) {
            sb.append(String.format("%-2s", columnLabel(c)));
        }
        sb.append(System.lineSeparator());

        sb.append("    +-");
        for (int c = 0; c < state.getCols(); c++) {
            sb.append("--");
        }
        sb.append("+").append(System.lineSeparator());

        for (int r = 0; r < state.getRows(); r++) {
            String leftMarker = isLeftExit(state.getExitB(), r) ? "<B"
                    : (isLeftExit(state.getExitA(), r) ? "<A" : "  ");
            String rightMarker = isRightExit(state.getExitA(), r, state.getCols()) ? "A>"
                    : (isRightExit(state.getExitB(), r, state.getCols()) ? "B>" : "");

            sb.append(String.format("%2d%s| ", r + 1, leftMarker));
            for (int c = 0; c < state.getCols(); c++) {
                sb.append(grid[r][c]).append(' ');
            }
            sb.append("|").append(rightMarker).append(System.lineSeparator());
        }

        sb.append("    +-");
        for (int c = 0; c < state.getCols(); c++) {
            sb.append("--");
        }
        sb.append("+").append(System.lineSeparator());
        sb.append(String.format("Kijarat A (Human): %s%d | Kijarat B (AI): %s%d%n",
                columnLabel(state.getExitA().getCol()), state.getExitA().getRow() + 1,
                columnLabel(state.getExitB().getCol()), state.getExitB().getRow() + 1));

        return sb.toString();
    }

    public String columnLabel(int colIndex) {
        StringBuilder label = new StringBuilder();
        int index = colIndex;
        do {
            label.insert(0, (char) ('a' + (index % 26)));
            index = (index / 26) - 1;
        } while (index >= 0);
        return label.toString();
    }

    private boolean isLeftExit(Coordinate exit, int row) {
        return exit.getRow() == row && exit.getCol() == 0;
    }

    private boolean isRightExit(Coordinate exit, int row, int cols) {
        return exit.getRow() == row && exit.getCol() == cols - 1;
    }
}