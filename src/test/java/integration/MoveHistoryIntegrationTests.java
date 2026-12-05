package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import domain.Board;
import domain.Color;
import domain.Game;
import domain.GameStatus;
import domain.IllegalMoveException;
import domain.Piece;
import domain.PieceType;
import domain.Position;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ui.MoveListText;

public class MoveHistoryIntegrationTests {
    private final Board board = new Board();
    private final Game game = new Game(board);
    private final MoveListText moveListText = new MoveListText();

    // MHI01: Fool's Mate is numbered in pairs and ends with a mate marker.
    @Test
    public void MHI01FoolsMateHasCompleteNumberedNotation() {
        game.startNewGame();
        move("f2", "f3");
        move("e7", "e5");
        move("g2", "g4");
        move("d8", "h4");

        assertSame(GameStatus.CHECKMATE, game.getStatus());
        assertEquals(List.of("1. f3 e5", "2. g4 Qh4#"), history());
    }

    // MHI02: king-side and queen-side castling each add one move.
    @Test
    public void MHI02BothCastlesAreRecordedOnce() {
        place(Color.WHITE, PieceType.KING, "e1");
        place(Color.WHITE, PieceType.ROOK, "h1");
        place(Color.BLACK, PieceType.KING, "e8");
        place(Color.BLACK, PieceType.ROOK, "a8");

        move("e1", "g1");
        move("e8", "c8");

        assertEquals(List.of("1. O-O O-O-O"), history());
        assertSame(PieceType.ROOK, board.getPiece(square("f1")).getType());
        assertSame(PieceType.ROOK, board.getPiece(square("d8")).getType());
    }

    // MHI03: en passant is recorded as a pawn capture on the arrival square.
    @Test
    public void MHI03EnPassantHasCaptureNotation() {
        game.startNewGame();
        move("e2", "e4");
        move("a7", "a6");
        move("e4", "e5");
        move("d7", "d5");
        move("e5", "d6");

        assertTrue(board.isEmpty(square("d5")));
        assertEquals(List.of("1. e4 a6", "2. e5 d5", "3. exd6"), history());
    }

    // MHI04: the chosen promotion piece determines the recorded suffix.
    @ParameterizedTest
    @CsvSource({"QUEEN,Q", "ROOK,R", "BISHOP,B", "KNIGHT,N"})
    public void MHI04PromotionUsesTheChosenPiece(PieceType choice, String letter) {
        place(Color.WHITE, PieceType.KING, "e1");
        place(Color.WHITE, PieceType.PAWN, "a7");
        place(Color.BLACK, PieceType.KING, "h6");
        place(Color.BLACK, PieceType.PAWN, "h5");

        game.makeMove(square("a7"), square("a8"), choice);

        assertSame(choice, board.getPiece(square("a8")).getType());
        assertEquals(List.of("1. a8=" + letter), history());
    }

    // MHI05: a check with legal replies is marked with a plus.
    @Test
    public void MHI05OrdinaryCheckHasPlusSuffix() {
        place(Color.WHITE, PieceType.KING, "e1");
        place(Color.WHITE, PieceType.ROOK, "a1");
        place(Color.BLACK, PieceType.KING, "e8");

        move("a1", "a8");

        assertTrue(game.isCurrentPlayerInCheck());
        assertFalse(game.isGameOver());
        assertEquals(List.of("1. Ra8+"), history());
    }

    // MHI06: knights on different files require the origin file.
    @Test
    public void MHI06KnightOriginsAreDistinguishedByFile() {
        place(Color.WHITE, PieceType.KING, "a1");
        place(Color.WHITE, PieceType.KNIGHT, "b1");
        place(Color.WHITE, PieceType.KNIGHT, "f1");
        place(Color.BLACK, PieceType.KING, "h8");

        move("b1", "d2");

        assertEquals(List.of("1. Nbd2"), history());
    }

    // MHI07: rooks on the same file require the origin rank.
    @Test
    public void MHI07RookOriginsAreDistinguishedByRank() {
        place(Color.WHITE, PieceType.KING, "h1");
        place(Color.WHITE, PieceType.ROOK, "a1");
        place(Color.WHITE, PieceType.ROOK, "a3");
        place(Color.BLACK, PieceType.KING, "h8");

        move("a1", "a2");

        assertEquals(List.of("1. R1a2"), history());
    }

    // MHI08: sharing both an origin file and an origin rank requires the whole square.
    @Test
    public void MHI08QueenOriginsNeedTheFullSquare() {
        place(Color.WHITE, PieceType.KING, "a1");
        place(Color.WHITE, PieceType.QUEEN, "h4");
        place(Color.WHITE, PieceType.QUEEN, "h1");
        place(Color.WHITE, PieceType.QUEEN, "e4");
        place(Color.BLACK, PieceType.KING, "b8");

        move("h4", "e1");

        assertEquals(List.of("1. Qh4e1"), history());
    }

    // MHI09: an illegal reply leaves the accepted history and numbering intact.
    @Test
    public void MHI09RejectedMoveAddsNothing() {
        game.startNewGame();
        move("e2", "e4");

        assertThrows(IllegalMoveException.class, () -> move("e7", "e4"));
        assertEquals(List.of("1. e4"), history());

        move("e7", "e5");

        assertEquals(List.of("1. e4 e5"), history());
    }

    // MHI10: New Game clears history and restarts numbering at one.
    @Test
    public void MHI10NewGameClearsNumberedHistory() {
        game.startNewGame();
        move("e2", "e4");
        move("e7", "e5");

        game.startNewGame();

        assertTrue(history().isEmpty());
        move("d2", "d4");
        assertEquals(List.of("1. d4"), history());
    }

    private void move(String from, String to) {
        game.makeMove(square(from), square(to));
    }

    private void place(Color color, PieceType type, String name) {
        board.placePiece(new Piece(type, color), square(name));
    }

    private Position square(String name) {
        return new Position(name.charAt(0) - 'a', name.charAt(1) - '1');
    }

    private List<String> history() {
        return moveListText.lines(game.getMoveHistory());
    }
}
