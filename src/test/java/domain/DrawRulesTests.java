package domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public class DrawRulesTests {
    private static final int FIFTY_MOVE_LIMIT = 100;
    private static final int ONE_SHORT_OF_LIMIT = FIFTY_MOVE_LIMIT - 1;
    private static final int ONE_PAST_LIMIT = FIFTY_MOVE_LIMIT + 1;
    private static final int FILE_E = 4;
    private static final int FILE_F = 5;
    private static final int FILE_G = 6;
    private static final int RANK_1 = 0;
    private static final int RANK_2 = 1;
    private static final int RANK_3 = 2;
    private static final int RANK_4 = 3;
    private static final Position G1 = new Position(FILE_G, RANK_1);
    private static final Position F3 = new Position(FILE_F, RANK_3);
    private static final Position E2 = new Position(FILE_E, RANK_2);
    private static final Position E4 = new Position(FILE_E, RANK_4);
    private static final Piece WHITE_KNIGHT = new Piece(PieceType.KNIGHT, Color.WHITE);
    private static final Piece WHITE_PAWN = new Piece(PieceType.PAWN, Color.WHITE);
    private static final Piece BLACK_BISHOP = new Piece(PieceType.BISHOP, Color.BLACK);

    private final DrawRules rules = new DrawRules();
    private final List<MoveRecord> history = new ArrayList<>();

    // FM01: a new game has no moves, so it cannot be a fifty-move draw.
    @Test
    public void FM01EmptyHistoryIsNotADraw() {
        assertFalse(rules.isFiftyMoveDraw(history));
    }

    // FM02: one half-move short of the limit.
    @Test
    public void FM02NinetyNineQuietMovesIsNotADraw() {
        addQuietMoves(ONE_SHORT_OF_LIMIT);

        assertFalse(rules.isFiftyMoveDraw(history));
    }

    // FM03: exactly 50 moves by each player with no capture or pawn move.
    @Test
    public void FM03HundredQuietMovesIsADraw() {
        addQuietMoves(FIFTY_MOVE_LIMIT);

        assertTrue(rules.isFiftyMoveDraw(history));
    }

    // FM04: past the limit is still a draw.
    @Test
    public void FM04HundredAndOneQuietMovesIsADraw() {
        addQuietMoves(ONE_PAST_LIMIT);

        assertTrue(rules.isFiftyMoveDraw(history));
    }

    // FM05: a pawn move restarts the count, so 99 quiet moves after it are not enough.
    @Test
    public void FM05PawnMoveRestartsTheCount() {
        addPawnMove();
        addQuietMoves(ONE_SHORT_OF_LIMIT);

        assertFalse(rules.isFiftyMoveDraw(history));
    }

    // FM06: 100 quiet moves after a pawn move is a draw.
    @Test
    public void FM06HundredQuietMovesAfterPawnMoveIsADraw() {
        addPawnMove();
        addQuietMoves(FIFTY_MOVE_LIMIT);

        assertTrue(rules.isFiftyMoveDraw(history));
    }

    // FM07: a capture by a non-pawn also restarts the count.
    @Test
    public void FM07CaptureRestartsTheCount() {
        addKnightCapture();
        addQuietMoves(ONE_SHORT_OF_LIMIT);

        assertFalse(rules.isFiftyMoveDraw(history));
    }

    private void addKnightCapture() {
        history.add(MoveRecord.builder(WHITE_KNIGHT, G1, F3).captured(BLACK_BISHOP).build());
    }

    private void addPawnMove() {
        history.add(MoveRecord.builder(WHITE_PAWN, E2, E4).build());
    }

    // Quiet moves are knight moves with no capture; the squares do not matter here.
    private void addQuietMoves(int count) {
        for (int move = 0; move < count; move++) {
            history.add(MoveRecord.builder(WHITE_KNIGHT, G1, F3).build());
        }
    }
}
