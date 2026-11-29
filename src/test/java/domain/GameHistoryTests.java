package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

public class GameHistoryTests {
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

    private void opening() {
        setUp();
        game.startNewGame();
    }

    private void play(String from, String to) {
        game.makeMove(square(from), square(to));
    }

    private MoveRecord last() {
        List<MoveRecord> records = game.getMoveHistory();
        return records.get(records.size() - 1);
    }

    private void assertNotation(String... expected) {
        NotationFormatter formatter = new NotationFormatter();
        assertEquals(List.of(expected), game.getMoveHistory().stream()
                .map(formatter::format).collect(Collectors.toList()));
    }

    @Test
    public void MH01NewHistoryIsEmptyAndReadOnly() {
        setUp();
        assertTrue(game.getMoveHistory().isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> game.getMoveHistory().clear());
    }
}
