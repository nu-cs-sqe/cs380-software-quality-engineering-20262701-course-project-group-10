package domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

public class DrawRulesTests {
    private static final int FIFTY_MOVE_LIMIT = 100;
    private static final int ONE_SHORT_OF_LIMIT = FIFTY_MOVE_LIMIT - 1;
    private static final int ONE_PAST_LIMIT = FIFTY_MOVE_LIMIT + 1;
    private static final int SHORT_RUN = 5;
    private static final int FILE_D = 3;
    private static final int FILE_E = 4;
    private static final int FILE_F = 5;
    private static final int FILE_G = 6;
    private static final int RANK_1 = 0;
    private static final int RANK_2 = 1;
    private static final int RANK_3 = 2;
    private static final int RANK_4 = 3;
    private static final int RANK_6 = 5;
    private static final Position G1 = new Position(FILE_G, RANK_1);
    private static final Position F3 = new Position(FILE_F, RANK_3);
    private static final Position E2 = new Position(FILE_E, RANK_2);
    private static final Position E4 = new Position(FILE_E, RANK_4);
    private static final Position D6 = new Position(FILE_D, RANK_6);
    private static final Piece WHITE_KNIGHT = new Piece(PieceType.KNIGHT, Color.WHITE);
    private static final Piece WHITE_PAWN = new Piece(PieceType.PAWN, Color.WHITE);
    private static final Piece BLACK_BISHOP = new Piece(PieceType.BISHOP, Color.BLACK);

    private final DrawRules rules = new DrawRules();
    private final List<MoveRecord> history = new ArrayList<>();
    private final List<PositionKey> positions = new ArrayList<>();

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

    // FM08: 100 quiet moves after a capture is a draw.
    @Test
    public void FM08HundredQuietMovesAfterCaptureIsADraw() {
        addKnightCapture();
        addQuietMoves(FIFTY_MOVE_LIMIT);

        assertTrue(rules.isFiftyMoveDraw(history));
    }

    // FM09: a pawn move as the 100th half-move resets the count instead of reaching it.
    @Test
    public void FM09PawnMoveAsHundredthIsNotADraw() {
        addQuietMoves(ONE_SHORT_OF_LIMIT);
        addPawnMove();

        assertFalse(rules.isFiftyMoveDraw(history));
    }

    // FM10: a capture as the 100th half-move resets the count instead of reaching it.
    @Test
    public void FM10CaptureAsHundredthIsNotADraw() {
        addQuietMoves(ONE_SHORT_OF_LIMIT);
        addKnightCapture();

        assertFalse(rules.isFiftyMoveDraw(history));
    }

    // FM11: an earlier run of 100 that was broken does not count; only the current run does.
    @Test
    public void FM11OnlyTheCurrentRunCounts() {
        addQuietMoves(FIFTY_MOVE_LIMIT);
        addPawnMove();
        addQuietMoves(SHORT_RUN);

        assertFalse(rules.isFiftyMoveDraw(history));
    }

    // FM12: null pointer boundary for the history.
    @Test
    public void FM12NullHistoryIsRejected() {
        assertThrows(NullPointerException.class, () -> rules.isFiftyMoveDraw(null));
    }

    // TR01: an empty list holds no position, so nothing can repeat.
    @Test
    public void TR01EmptyListIsNotARepetition() {
        assertFalse(rules.isThreefoldRepetition(positions));
    }

    // TR02: the starting position alone is its first occurrence only.
    @Test
    public void TR02StartingPositionAloneIsNotARepetition() {
        addPositions(positionA());

        assertFalse(rules.isThreefoldRepetition(positions));
    }

    // TR03: the newest position seen twice is one short.
    @Test
    public void TR03NewestSeenTwiceIsNotARepetition() {
        addPositions(positionA(), positionB(), positionA());

        assertFalse(rules.isThreefoldRepetition(positions));
    }

    // TR04: the newest position seen a third time is a draw.
    @Test
    public void TR04NewestSeenThreeTimesIsARepetition() {
        addPositions(positionA(), positionB(), positionA(), positionB(), positionA());

        assertTrue(rules.isThreefoldRepetition(positions));
    }

    // TR05: past the boundary is still a draw.
    @Test
    public void TR05NewestSeenFourTimesIsARepetition() {
        addPositions(positionA(), positionA(), positionA(), positionA());

        assertTrue(rules.isThreefoldRepetition(positions));
    }

    // TR06: only the newest position is checked.
    @Test
    public void TR06OlderPositionSeenThreeTimesDoesNotCount() {
        addPositions(positionA(), positionA(), positionA(), positionB());

        assertFalse(rules.isThreefoldRepetition(positions));
    }

    // TR07: the same pieces with a different castling right are a different position.
    @Test
    public void TR07DifferentCastlingRightIsNotARepetition() {
        PositionKey withRight = knightKeyBuilder(G1, Color.WHITE)
                .castlingRight(Color.WHITE, CastlingSide.KING_SIDE).build();
        addPositions(positionA(), positionB(), positionA(), positionB(), withRight);

        assertFalse(rules.isThreefoldRepetition(positions));
    }

    // TR08: the same pieces with an en passant target are a different position.
    @Test
    public void TR08DifferentEnPassantTargetIsNotARepetition() {
        PositionKey withTarget = knightKeyBuilder(G1, Color.WHITE).enPassantTarget(D6).build();
        addPositions(positionA(), positionB(), positionA(), positionB(), withTarget);

        assertFalse(rules.isThreefoldRepetition(positions));
    }

    // TR09: null pointer boundary for the list.
    @Test
    public void TR09NullListIsRejected() {
        assertThrows(NullPointerException.class, () -> rules.isThreefoldRepetition(null));
    }

    private void addPositions(PositionKey... keys) {
        positions.addAll(Arrays.asList(keys));
    }

    // "A": White knight on g1, White to move. A new key each call, equal by value.
    private PositionKey positionA() {
        return knightKey(G1, Color.WHITE);
    }

    // "B": the knight has moved to f3, Black to move.
    private PositionKey positionB() {
        return knightKey(F3, Color.BLACK);
    }

    private PositionKey knightKey(Position square, Color sideToMove) {
        return knightKeyBuilder(square, sideToMove).build();
    }

    private PositionKey.Builder knightKeyBuilder(Position square, Color sideToMove) {
        Board board = new Board();
        board.placePiece(WHITE_KNIGHT, square);
        return PositionKey.builder(board, sideToMove);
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
