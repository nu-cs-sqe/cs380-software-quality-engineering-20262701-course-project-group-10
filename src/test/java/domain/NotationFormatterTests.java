package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

public class NotationFormatterTests {
    private MoveRecord.Builder move(PieceType type, String from, String to) {
        return MoveRecord.builder(new Piece(type, Color.WHITE), square(from), square(to));
    }

    private Position square(String name) {
        return new Position(name.charAt(0) - 'a', name.charAt(1) - '1');
    }

    private void assertNotation(String expected, MoveRecord.Builder builder) {
        assertEquals(expected, new NotationFormatter().format(builder.build()));
    }

    @Test
    public void NF01QuietPawnShowsOnlyItsDestination() {
        assertNotation("e4", move(PieceType.PAWN, "e2", "e4"));
    }

    @Test
    public void NF01FilesAndRanksReachBothEndpointsForEitherColor() {
        for (Color color : Color.values()) {
            assertEquals("a1", new NotationFormatter().format(MoveRecord.builder(
                    new Piece(PieceType.PAWN, color), square("a2"), square("a1")).build()));
            assertEquals("h8", new NotationFormatter().format(MoveRecord.builder(
                    new Piece(PieceType.PAWN, color), square("h7"), square("h8")).build()));
        }
    }

    @Test
    public void NF13NullRecordIsRejected() {
        assertThrows(NullPointerException.class, () -> new NotationFormatter().format(null));
    }

    @Test
    public void NF02KnightUsesNInsteadOfK() {
        assertNotation("Nf3", move(PieceType.KNIGHT, "g1", "f3"));
    }

    @Test
    public void NF03KingUsesTheSameLetterInBothColors() {
        for (Color color : Color.values()) {
            assertEquals("Ke2", new NotationFormatter().format(MoveRecord.builder(
                    new Piece(PieceType.KING, color), square("e1"), square("e2")).build()));
        }
    }

    @Test
    public void NF03QueenUsesTheSameLetterInBothColors() {
        for (Color color : Color.values()) {
            assertEquals("Qd4", new NotationFormatter().format(MoveRecord.builder(
                    new Piece(PieceType.QUEEN, color), square("d1"), square("d4")).build()));
        }
    }

    @Test
    public void NF03RookUsesTheSameLetterInBothColors() {
        for (Color color : Color.values()) {
            assertEquals("Ra4", new NotationFormatter().format(MoveRecord.builder(
                    new Piece(PieceType.ROOK, color), square("a1"), square("a4")).build()));
        }
    }

    @Test
    public void NF03BishopUsesTheSameLetterInBothColors() {
        for (Color color : Color.values()) {
            assertEquals("Bf4", new NotationFormatter().format(MoveRecord.builder(
                    new Piece(PieceType.BISHOP, color), square("c1"), square("f4")).build()));
        }
    }

    @Test
    public void NF03KnightUsesTheSameLetterInBothColors() {
        for (Color color : Color.values()) {
            assertEquals("Nf3", new NotationFormatter().format(MoveRecord.builder(
                    new Piece(PieceType.KNIGHT, color), square("g1"), square("f3")).build()));
        }
    }
}
