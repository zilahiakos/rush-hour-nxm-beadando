package hu.rushhour.io;

import hu.rushhour.model.BoardState;
import hu.rushhour.service.BoardValidator;
import hu.rushhour.service.GameEngine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardRendererTest {

    @Test
    void shouldRenderBoardWithCoordinatesAndExits() {
        BoardRenderer renderer = new BoardRenderer();
        GameEngine engine = new GameEngine(new BoardValidator());
        BoardState board = engine.createDefaultBoard();

        String rendered = renderer.render(board);

        assertTrue(rendered.contains("a b c d e f g h i j k l"));
        assertTrue(rendered.contains("A>"));
        assertTrue(rendered.contains("<B"));
        assertTrue(rendered.contains("Kijarat A (Human): l3"));
        assertTrue(rendered.contains("Kijarat B (AI): a4"));
    }

    @Test
    void shouldGenerateExcelStyleColumnLabels() {
        BoardRenderer renderer = new BoardRenderer();
        assertEquals("a", renderer.columnLabel(0));
        assertEquals("z", renderer.columnLabel(25));
        assertEquals("aa", renderer.columnLabel(26));
    }
}