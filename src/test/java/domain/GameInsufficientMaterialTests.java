package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;

public class GameInsufficientMaterialTests {
    private Board board;
    private Game game;

    private Position square(String name) {
        return new Position(name.charAt(0) - 'a', name.charAt(1) - '1');
    }

    private void setUp(String... pieces) {
        board = new Board();
        for (String specification : pieces) {
            String[] parts = specification.split(" ");
            board.placePiece(new Piece(PieceType.valueOf(parts[1]), Color.valueOf(parts[0])),
                    square(parts[2]));
        }
        game = new Game(board);
    }

    private void play(String from, String to) {
        game.makeMove(square(from), square(to));
    }

    private void assertMaterialDraw() {
        assertSame(GameStatus.INSUFFICIENT_MATERIAL, game.getStatus());
        assertEquals(Optional.empty(), game.getWinner());
        assertTrue(game.isGameOver());
    }

    @Test
    public void IG02LoneKingsDrawAfterAnAcceptedWhiteMove() {
        setUp("WHITE KING a1", "BLACK KING h8");
        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        play("a1", "a2");
        assertMaterialDraw();
        assertSame(Color.BLACK, game.getCurrentPlayer());
        assertEquals(1, game.getMoveHistory().size());
        assertEquals("Ka2", new NotationFormatter().format(game.getMoveHistory().get(0)));
    }
}
