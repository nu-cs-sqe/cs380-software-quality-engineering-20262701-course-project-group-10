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

    @Test
    public void NF04PawnCaptureUsesItsSourceFileAtEitherEdge() {
        Piece captured = new Piece(PieceType.ROOK, Color.BLACK);
        assertNotation("axb5", move(PieceType.PAWN, "a4", "b5").captured(captured));
        assertNotation("hxg5", move(PieceType.PAWN, "h4", "g5").captured(captured));
        MoveRecord black = MoveRecord.builder(new Piece(PieceType.PAWN, Color.BLACK),
                square("e5"), square("d4"))
                .captured(new Piece(PieceType.PAWN, Color.WHITE)).build();
        assertEquals("exd4", new NotationFormatter().format(black));
    }

    @Test
    public void NF05PieceCaptureIncludesTheLetterAndCaptureMarker() {
        assertNotation("Nxf3", move(PieceType.KNIGHT, "g1", "f3")
                .captured(new Piece(PieceType.PAWN, Color.BLACK)));
    }

    @Test
    public void NF06EnPassantIsANormalPawnCaptureWithNoExtraSuffix() {
        assertNotation("exd6", move(PieceType.PAWN, "e5", "d6").enPassant(true));
        assertNotation("exd6", move(PieceType.PAWN, "e5", "d6").enPassant(true)
                .captured(new Piece(PieceType.PAWN, Color.BLACK)));
    }

    @Test
    public void NF09MateTakesPriorityAndSuffixesNeverStack() {
        assertNotation("Qh4", move(PieceType.QUEEN, "d8", "h4"));
        assertNotation("Qh4+", move(PieceType.QUEEN, "d8", "h4").check(true));
        assertNotation("Qh4#", move(PieceType.QUEEN, "d8", "h4").checkmate(true));
        assertNotation("Qh4#", move(PieceType.QUEEN, "d8", "h4")
                .check(true).checkmate(true));
    }

    @Test
    public void NF08QueenPromotionSupportsQuietCaptureAndMate() {
        assertNotation("e8=Q", move(PieceType.PAWN, "e7", "e8")
                .promotion(PieceType.QUEEN));
        assertNotation("exd8=Q+", move(PieceType.PAWN, "e7", "d8")
                .captured(new Piece(PieceType.ROOK, Color.BLACK))
                .promotion(PieceType.QUEEN).check(true));
        assertNotation("e8=Q#", move(PieceType.PAWN, "e7", "e8")
                .promotion(PieceType.QUEEN).checkmate(true));
    }

    @Test
    public void NF08RookPromotionSupportsQuietCaptureAndMate() {
        assertNotation("e8=R", move(PieceType.PAWN, "e7", "e8")
                .promotion(PieceType.ROOK));
        assertNotation("exd8=R+", move(PieceType.PAWN, "e7", "d8")
                .captured(new Piece(PieceType.ROOK, Color.BLACK))
                .promotion(PieceType.ROOK).check(true));
        assertNotation("e8=R#", move(PieceType.PAWN, "e7", "e8")
                .promotion(PieceType.ROOK).checkmate(true));
    }

    @Test
    public void NF08BishopPromotionSupportsQuietCaptureAndMate() {
        assertNotation("e8=B", move(PieceType.PAWN, "e7", "e8")
                .promotion(PieceType.BISHOP));
        assertNotation("exd8=B+", move(PieceType.PAWN, "e7", "d8")
                .captured(new Piece(PieceType.ROOK, Color.BLACK))
                .promotion(PieceType.BISHOP).check(true));
        assertNotation("e8=B#", move(PieceType.PAWN, "e7", "e8")
                .promotion(PieceType.BISHOP).checkmate(true));
    }

    @Test
    public void NF08KnightPromotionSupportsQuietCaptureAndMate() {
        assertNotation("e8=N", move(PieceType.PAWN, "e7", "e8")
                .promotion(PieceType.KNIGHT));
        assertNotation("exd8=N+", move(PieceType.PAWN, "e7", "d8")
                .captured(new Piece(PieceType.ROOK, Color.BLACK))
                .promotion(PieceType.KNIGHT).check(true));
        assertNotation("e8=N#", move(PieceType.PAWN, "e7", "e8")
                .promotion(PieceType.KNIGHT).checkmate(true));
    }

    @Test
    public void NF07BothCastlingSidesKeepOnlyTheCorrectCheckSuffix() {
        assertNotation("O-O", move(PieceType.KING, "e1", "g1")
                .castling(CastlingSide.KING_SIDE));
        assertNotation("O-O-O", move(PieceType.KING, "e1", "c1")
                .castling(CastlingSide.QUEEN_SIDE));
        assertNotation("O-O+", move(PieceType.KING, "e1", "g1")
                .castling(CastlingSide.KING_SIDE).check(true));
        assertNotation("O-O-O+", move(PieceType.KING, "e1", "c1")
                .castling(CastlingSide.QUEEN_SIDE).check(true));
        assertNotation("O-O#", move(PieceType.KING, "e1", "g1")
                .castling(CastlingSide.KING_SIDE).checkmate(true));
        assertNotation("O-O-O#", move(PieceType.KING, "e1", "c1")
                .castling(CastlingSide.QUEEN_SIDE).check(true).checkmate(true));
    }

    @Test
    public void NF10DifferentFilesUseTheMovingPiecesFile() {
        assertNotation("Nbd2", move(PieceType.KNIGHT, "b1", "d2")
                .otherOrigins(List.of(square("f1"))));
        assertNotation("Nbd2", move(PieceType.KNIGHT, "b1", "d2")
                .otherOrigins(List.of(square("f1"), square("f3"))));
    }

    @Test
    public void NF11SharedFileUsesTheMovingPiecesRank() {
        assertNotation("R1a2", move(PieceType.ROOK, "a1", "a2")
                .otherOrigins(List.of(square("a3"))));
        assertNotation("R8a2", move(PieceType.ROOK, "a8", "a2")
                .otherOrigins(List.of(square("a3"))));
    }

    @Test
    public void NF12SharedFileAndRankRequireBothCoordinatesInEitherOrder() {
        assertNotation("Qh4e1", move(PieceType.QUEEN, "h4", "e1")
                .otherOrigins(List.of(square("h1"), square("e4"))));
        assertNotation("Qh4e1", move(PieceType.QUEEN, "h4", "e1")
                .otherOrigins(List.of(square("e4"), square("h1"))));
    }

    @Test
    public void NF14PawnsAndKingsNeverAddDisambiguation() {
        assertNotation("e4", move(PieceType.PAWN, "e2", "e4")
                .otherOrigins(List.of(square("e3"), square("h2"))));
        assertNotation("Ke2", move(PieceType.KING, "e1", "e2")
                .otherOrigins(List.of(square("e3"), square("h1"))));
    }

    @Test
    public void NF15AmbiguousCapturePlacesTheHintBeforeTheCaptureMarker() {
        assertNotation("Nbxd2", move(PieceType.KNIGHT, "b1", "d2")
                .otherOrigins(List.of(square("f1")))
                .captured(new Piece(PieceType.ROOK, Color.BLACK)));
    }
}
