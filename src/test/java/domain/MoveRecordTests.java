package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

public class MoveRecordTests {
    private final Piece pawn = new Piece(PieceType.PAWN, Color.WHITE);
    private final Position from = new Position(4, 1);
    private final Position to = new Position(4, 3);

    @Test
    public void MR01RequiredFactsAndOptionalDefaultsAreRetained() {
        MoveRecord record = MoveRecord.builder(pawn, from, to).build();
        assertSame(pawn, record.getPiece());
        assertSame(from, record.getFrom());
        assertSame(to, record.getTo());
        assertTrue(record.getCaptured().isEmpty());
        assertTrue(record.getPromotion().isEmpty());
        assertTrue(record.getCastling().isEmpty());
        assertFalse(record.isEnPassant());
        assertFalse(record.isCheck());
        assertFalse(record.isCheckmate());
        assertEquals(List.of(), record.getOtherOrigins());
    }

    @Test
    public void MR02NullPieceIsRejected() {
        assertThrows(NullPointerException.class, () -> MoveRecord.builder(null, from, to));
    }

    @Test
    public void MR03NullSourceIsRejected() {
        assertThrows(NullPointerException.class, () -> MoveRecord.builder(pawn, null, to));
    }

    @Test
    public void MR04NullDestinationIsRejected() {
        assertThrows(NullPointerException.class, () -> MoveRecord.builder(pawn, from, null));
    }

    @Test
    public void MR05CapturedPieceIsRetainedAndSetterIsFluent() {
        Piece captured = new Piece(PieceType.PAWN, Color.BLACK);
        MoveRecord.Builder builder = MoveRecord.builder(pawn, from, to);
        assertSame(builder, builder.captured(captured));
        MoveRecord record = builder.build();
        assertSame(captured, record.getCaptured().orElseThrow());
        assertSame(captured, record.getCaptured().orElseThrow());
        assertSame(pawn, record.getPiece());
    }

    @Test
    public void MR06NullCaptureIsRejected() {
        assertThrows(NullPointerException.class,
                () -> MoveRecord.builder(pawn, from, to).captured(null));
    }

    @Test
    public void MR07EveryPromotionChoiceIsRetained() {
        for (PieceType type : List.of(
                PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
            MoveRecord.Builder builder = MoveRecord.builder(pawn, from, to);
            assertSame(builder, builder.promotion(type));
            assertSame(type, builder.build().getPromotion().orElseThrow());
        }
    }

    @Test
    public void MR08InvalidAndNullPromotionTypesAreRejected() {
        for (PieceType type : List.of(PieceType.KING, PieceType.PAWN)) {
            assertThrows(IllegalArgumentException.class,
                    () -> MoveRecord.builder(pawn, from, to).promotion(type));
        }
        assertThrows(NullPointerException.class,
                () -> MoveRecord.builder(pawn, from, to).promotion(null));
    }

    @Test
    public void MR09BothCastlingSidesAreRetainedAndNullIsRejected() {
        for (CastlingSide side : CastlingSide.values()) {
            MoveRecord.Builder builder = MoveRecord.builder(pawn, from, to);
            assertSame(builder, builder.castling(side));
            assertSame(side, builder.build().getCastling().orElseThrow());
        }
        assertThrows(NullPointerException.class,
                () -> MoveRecord.builder(pawn, from, to).castling(null));
    }

    @Test
    public void MR10EnPassantFlagRetainsBothValues() {
        for (boolean flag : new boolean[] {false, true}) {
            MoveRecord.Builder builder = MoveRecord.builder(pawn, from, to);
            assertSame(builder, builder.enPassant(flag));
            assertEquals(flag, builder.build().isEnPassant());
        }
    }

    @Test
    public void MR11CheckAndMateFactsAreIndependent() {
        for (boolean check : new boolean[] {false, true}) {
            for (boolean mate : new boolean[] {false, true}) {
                MoveRecord.Builder builder = MoveRecord.builder(pawn, from, to);
                assertSame(builder, builder.check(check));
                assertSame(builder, builder.checkmate(mate));
                assertEquals(check, builder.build().isCheck());
                assertEquals(mate, builder.build().isCheckmate());
            }
        }
    }

    @Test
    public void MR12OriginListsAreCopiedOrderedAndUnmodifiable() {
        for (List<Position> values : List.of(
                List.<Position>of(), List.of(from), List.of(from, to))) {
            List<Position> input = new ArrayList<>(values);
            MoveRecord.Builder builder = MoveRecord.builder(pawn, from, to);
            assertSame(builder, builder.otherOrigins(input));
            input.clear();
            MoveRecord record = builder.build();
            assertEquals(values, record.getOtherOrigins());
            assertThrows(UnsupportedOperationException.class,
                    () -> record.getOtherOrigins().add(from));
        }
    }

    @Test
    public void MR13NullOriginListsAndElementsAreRejected() {
        assertThrows(NullPointerException.class,
                () -> MoveRecord.builder(pawn, from, to).otherOrigins(null));
        assertThrows(NullPointerException.class,
                () -> MoveRecord.builder(pawn, from, to).otherOrigins(Arrays.asList(from, null)));
    }

    @Test
    public void MR14ReusingABuilderDoesNotChangePreviousRecords() {
        Piece captured = new Piece(PieceType.ROOK, Color.BLACK);
        MoveRecord.Builder builder = MoveRecord.builder(pawn, from, to);
        MoveRecord before = builder.build();
        final MoveRecord after = builder.captured(captured).promotion(PieceType.KNIGHT)
                .castling(CastlingSide.QUEEN_SIDE).enPassant(true).check(true).checkmate(true)
                .otherOrigins(List.of(from, to)).build();
        assertTrue(before.getCaptured().isEmpty());
        assertTrue(before.getPromotion().isEmpty());
        assertTrue(before.getCastling().isEmpty());
        assertFalse(before.isEnPassant());
        assertFalse(before.isCheck());
        assertFalse(before.isCheckmate());
        assertTrue(before.getOtherOrigins().isEmpty());
        assertSame(captured, after.getCaptured().orElseThrow());
        assertSame(PieceType.KNIGHT, after.getPromotion().orElseThrow());
        assertSame(CastlingSide.QUEEN_SIDE, after.getCastling().orElseThrow());
        assertTrue(after.isEnPassant());
        assertTrue(after.isCheck());
        assertTrue(after.isCheckmate());
        assertEquals(List.of(from, to), after.getOtherOrigins());
    }
}
