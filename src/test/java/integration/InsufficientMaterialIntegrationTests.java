package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import domain.Board;
import domain.Color;
import domain.Game;
import domain.GameStatus;
import domain.IllegalMoveException;
import domain.MoveError;
import domain.MoveRecord;
import domain.NotationFormatter;
import domain.Piece;
import domain.PieceType;
import domain.Position;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import ui.Messages;

/** Verifies material draws through real moves, move history and localized results. */
public class InsufficientMaterialIntegrationTests {
    @Test
    public void IG16CaptureCommitsHistoryAndEndsTheGameWithLocalizedDrawText() {
        Board board = new Board();
        board.placePiece(new Piece(PieceType.KING, Color.WHITE), new Position(0, 0));
        board.placePiece(new Piece(PieceType.KING, Color.BLACK), new Position(7, 7));
        board.placePiece(new Piece(PieceType.BISHOP, Color.WHITE), new Position(1, 1));
        Piece victim = new Piece(PieceType.ROOK, Color.BLACK);
        board.placePiece(victim, new Position(2, 2));
        Game game = new Game(board);

        game.makeMove(new Position(1, 1), new Position(2, 2));

        assertSame(GameStatus.INSUFFICIENT_MATERIAL, game.getStatus());
        assertTrue(game.getWinner().isEmpty());
        assertTrue(game.isGameOver());
        assertEquals(1, game.getMoveHistory().size());
        MoveRecord record = game.getMoveHistory().get(0);
        assertSame(victim, record.getCaptured().orElseThrow());
        assertEquals("Bxc3+", new NotationFormatter().format(record));
        assertEquals("Draw by insufficient material.",
                new Messages(Locale.ENGLISH).resultText(game.getStatus(), game.getWinner()));
        assertEquals("Tablas por material insuficiente.",
                new Messages(new Locale("es")).resultText(game.getStatus(), game.getWinner()));
        IllegalMoveException rejected = assertThrows(IllegalMoveException.class,
                () -> game.makeMove(new Position(7, 7), new Position(7, 6)));
        assertSame(MoveError.GAME_OVER, rejected.getError());
        assertSame(record, game.getMoveHistory().get(0));
    }
}
