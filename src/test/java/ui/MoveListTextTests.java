package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import domain.Color;
import domain.MoveRecord;
import domain.Piece;
import domain.PieceType;
import domain.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Unit tests for the numbered move lines. */
public class MoveListTextTests {
    private static final MoveRecord E4 = move(PieceType.PAWN, Color.WHITE, "e2", "e4").build();
    private static final MoveRecord E5 = move(PieceType.PAWN, Color.BLACK, "e7", "e5").build();
    private static final MoveRecord NF3 = move(PieceType.KNIGHT, Color.WHITE, "g1", "f3").build();

    private static MoveRecord.Builder move(
            PieceType type, Color color, String from, String to) {
        return MoveRecord.builder(new Piece(type, color), square(from), square(to));
    }

    private static Position square(String name) {
        return new Position(name.charAt(0) - 'a', name.charAt(1) - '1');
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
}
