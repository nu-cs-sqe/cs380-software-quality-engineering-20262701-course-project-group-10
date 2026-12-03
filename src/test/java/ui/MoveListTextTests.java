package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import domain.CastlingSide;
import domain.Color;
import domain.MoveRecord;
import domain.Piece;
import domain.PieceType;
import domain.Position;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Unit tests for the numbered move lines. */
public class MoveListTextTests {
    private static final MoveRecord E4 = move(PieceType.PAWN, Color.WHITE, "e2", "e4").build();
    private static final MoveRecord E5 = move(PieceType.PAWN, Color.BLACK, "e7", "e5").build();
    private static final MoveRecord NF3 = move(PieceType.KNIGHT, Color.WHITE, "g1", "f3").build();
    private static final MoveRecord NC6 = move(PieceType.KNIGHT, Color.BLACK, "b8", "c6").build();
    private static final int LAST_ONE_DIGIT_LINE = 9;
    private static final int FIRST_TWO_DIGIT_LINE = 10;

    private static MoveRecord.Builder move(
            PieceType type, Color color, String from, String to) {
        return MoveRecord.builder(new Piece(type, color), square(from), square(to));
    }

    private static Position square(String name) {
        return new Position(name.charAt(0) - 'a', name.charAt(1) - '1');
    }

    // Each pair is one White move and one Black reply.
    private static List<MoveRecord> movePairs(int pairs) {
        List<MoveRecord> history = new ArrayList<>();
        for (int pair = 0; pair < pairs; pair++) {
            history.add(E4);
            history.add(E5);
        }
        return history;
    }

    @Test
    public void ML01EmptyHistoryHasNoLines() {
        assertEquals(List.of(), new MoveListText().lines(List.of()));
    }

    @Test
    public void ML02SingleMoveHasNoReplyAndNoTrailingSpace() {
        assertEquals(List.of("1. e4"), new MoveListText().lines(List.of(E4)));
    }

    @Test
    public void ML03ReplyJoinsTheSameLine() {
        assertEquals(List.of("1. e4 e5"), new MoveListText().lines(List.of(E4, E5)));
    }

    @Test
    public void ML04ThirdMoveStartsTheSecondLine() {
        assertEquals(List.of("1. e4 e5", "2. Nf3"),
                new MoveListText().lines(List.of(E4, E5, NF3)));
    }

    @Test
    public void ML05FourthMoveCompletesTheSecondLine() {
        assertEquals(List.of("1. e4 e5", "2. Nf3 Nc6"),
                new MoveListText().lines(List.of(E4, E5, NF3, NC6)));
    }

    @Test
    public void ML06EighteenMovesEndOnLineNine() {
        List<String> lines = new MoveListText().lines(movePairs(LAST_ONE_DIGIT_LINE));

        assertEquals(LAST_ONE_DIGIT_LINE, lines.size());
        assertEquals("9. e4 e5", lines.get(lines.size() - 1));
    }

    @Test
    public void ML07NineteenthMoveStartsLineTen() {
        List<MoveRecord> history = movePairs(LAST_ONE_DIGIT_LINE);
        history.add(E4);

        List<String> lines = new MoveListText().lines(history);

        assertEquals(FIRST_TWO_DIGIT_LINE, lines.size());
        assertEquals("10. e4", lines.get(lines.size() - 1));
    }

    @Test
    public void ML08CastlingAndCheckmateTextIsUnchanged() {
        MoveRecord castle = move(PieceType.KING, Color.WHITE, "e1", "g1")
                .castling(CastlingSide.KING_SIDE).build();
        MoveRecord mate = move(PieceType.QUEEN, Color.BLACK, "d8", "h4")
                .checkmate(true).build();

        assertEquals(List.of("1. O-O Qh4#"),
                new MoveListText().lines(List.of(castle, mate)));
    }

    @Test
    public void ML09NullHistoryIsRejected() {
        assertThrows(NullPointerException.class, () -> new MoveListText().lines(null));
    }

    @Test
    public void ML10NullRecordIsRejected() {
        List<MoveRecord> history = Collections.singletonList(null);

        assertThrows(NullPointerException.class, () -> new MoveListText().lines(history));
    }
}
