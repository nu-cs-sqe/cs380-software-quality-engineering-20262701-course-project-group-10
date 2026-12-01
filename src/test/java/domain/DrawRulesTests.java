package domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public class DrawRulesTests {
    private static final int FIFTY_MOVE_LIMIT = 100;
    private static final int ONE_SHORT_OF_LIMIT = FIFTY_MOVE_LIMIT - 1;
    private static final int FILE_F = 5;
    private static final int FILE_G = 6;
    private static final int RANK_1 = 0;
    private static final int RANK_3 = 2;
    private static final Position G1 = new Position(FILE_G, RANK_1);
    private static final Position F3 = new Position(FILE_F, RANK_3);
    private static final Piece WHITE_KNIGHT = new Piece(PieceType.KNIGHT, Color.WHITE);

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

    // Quiet moves are knight moves with no capture; the squares do not matter here.
    private void addQuietMoves(int count) {
        for (int move = 0; move < count; move++) {
            history.add(MoveRecord.builder(WHITE_KNIGHT, G1, F3).build());
        }
    }
}
