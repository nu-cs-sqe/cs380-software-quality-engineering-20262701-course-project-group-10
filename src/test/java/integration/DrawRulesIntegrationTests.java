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
import domain.MoveError;
import domain.Piece;
import domain.PieceType;
import domain.Position;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import ui.Messages;

/** Integration tests for the automatic draw rules using real components. */
public class DrawRulesIntegrationTests {
    // 49 moves by each player leave 98 quiet half-moves; the 99th and 100th come after.
    private static final int QUIET_MOVE_PAIRS_BEFORE_LIMIT = 49;

    // A closed single-step tour of the 36 squares a1-f6. The rook never attacks the
    // Black king on h7 or h8, and it reaches each square at most twice in 50 moves,
    // so no position occurs three times.
    private static final String[] ROOK_TOUR = {
        "a1", "b1", "c1", "d1", "e1", "f1",
        "f2", "e2", "d2", "c2", "b2",
        "b3", "c3", "d3", "e3", "f3",
        "f4", "e4", "d4", "c4", "b4",
        "b5", "c5", "d5", "e5", "f5",
        "f6", "e6", "d6", "c6", "b6",
        "a6", "a5", "a4", "a3", "a2"
    };

    private final Messages english = new Messages(Locale.ENGLISH);

    private Position square(String name) {
        return new Position(name.charAt(0) - 'a', name.charAt(1) - '1');
    }

    private void move(Game game, String from, String to) {
        game.makeMove(square(from), square(to));
    }

    // Ng1-f3, Ng8-f6, Nf3-g1, Nf6-g8: back to the starting position.
    private void playKnightShuffle(Game game) {
        move(game, "g1", "f3");
        move(game, "g8", "f6");
        move(game, "f3", "g1");
        move(game, "f6", "g8");
    }

    @Test
    public void DRI01ThreefoldRepetitionEndsTheGameAsADraw() {
        Board board = new Board();
        Game game = new Game(board);
        game.startNewGame();

        // The starting position is the first occurrence; each shuffle brings it back once.
        playKnightShuffle(game);
        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        playKnightShuffle(game);

        assertSame(GameStatus.THREEFOLD_REPETITION, game.getStatus());
        assertTrue(game.getWinner().isEmpty());
        assertTrue(game.isGameOver());
        assertEquals("Draw by threefold repetition.",
                english.resultText(game.getStatus(), game.getWinner()));

        // No move is accepted after the draw, and the board is unchanged.
        IllegalMoveException rejected = assertThrows(IllegalMoveException.class,
                () -> move(game, "e2", "e4"));
        assertSame(MoveError.GAME_OVER, rejected.getError());
        assertSame(PieceType.PAWN, board.getPiece(square("e2")).getType());
    }

    @Test
    public void DRI02FiftyMoveRuleEndsTheGameAsADraw() {
        Board board = new Board();
        board.placePiece(new Piece(PieceType.KING, Color.WHITE), square("h1"));
        board.placePiece(new Piece(PieceType.ROOK, Color.WHITE), square(ROOK_TOUR[0]));
        board.placePiece(new Piece(PieceType.KING, Color.BLACK), square("h8"));
        Game game = new Game(board);

        int rookStep = 0;
        for (int pair = 0; pair < QUIET_MOVE_PAIRS_BEFORE_LIMIT; pair++) {
            moveRook(game, rookStep++);
            moveBlackKing(game, pair);
        }

        // Half-move 99: one short of the limit.
        moveRook(game, rookStep);
        assertSame(GameStatus.IN_PROGRESS, game.getStatus());

        // Half-move 100: fifty moves by each player with no capture and no pawn move.
        moveBlackKing(game, QUIET_MOVE_PAIRS_BEFORE_LIMIT);

        assertSame(GameStatus.FIFTY_MOVE_RULE, game.getStatus());
        assertTrue(game.getWinner().isEmpty());
        assertTrue(game.isGameOver());
        assertEquals("Draw by the fifty-move rule.",
                english.resultText(game.getStatus(), game.getWinner()));
    }

    @Test
    public void DRI03NewGameAfterADrawStartsFresh() {
        Board board = new Board();
        Game game = new Game(board);
        game.startNewGame();
        playKnightShuffle(game);
        playKnightShuffle(game);
        assertSame(GameStatus.THREEFOLD_REPETITION, game.getStatus());

        game.startNewGame();

        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        assertFalse(game.isGameOver());
        assertTrue(game.getMoveHistory().isEmpty());

        // The old game's positions are forgotten: one shuffle is only the second occurrence.
        playKnightShuffle(game);
        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        assertSame(Color.WHITE, game.getCurrentPlayer());
    }

    private void moveRook(Game game, int step) {
        move(game, ROOK_TOUR[step % ROOK_TOUR.length],
                ROOK_TOUR[(step + 1) % ROOK_TOUR.length]);
    }

    // The Black king steps h8-h7 on even pairs and back on odd ones.
    private void moveBlackKing(Game game, int pair) {
        if (pair % 2 == 0) {
            move(game, "h8", "h7");
        } else {
            move(game, "h7", "h8");
        }
    }
}
