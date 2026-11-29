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
}
