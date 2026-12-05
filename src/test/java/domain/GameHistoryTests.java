package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

public class GameHistoryTests {
    private Board board;
    private Game game;

    private Position square(String name) {
        return new Position(name.charAt(0) - 'a', name.charAt(1) - '1');
    }

    private void setUp(String... pieces) {
        board = new Board();
        for (String specification : pieces) {
            String[] parts = specification.split(" ");
            board.placePiece(new Piece(PieceType.valueOf(parts[1]), Color.valueOf(parts[0])),
                    square(parts[2]));
        }
        game = new Game(board);
    }

    private void opening() {
        setUp();
        game.startNewGame();
    }

    private void play(String from, String to) {
        game.makeMove(square(from), square(to));
    }

    private MoveRecord last() {
        List<MoveRecord> records = game.getMoveHistory();
        return records.get(records.size() - 1);
    }

    private void assertNotation(String... expected) {
        NotationFormatter formatter = new NotationFormatter();
        assertEquals(List.of(expected), game.getMoveHistory().stream()
                .map(formatter::format).collect(Collectors.toList()));
    }

    @Test
    public void MH01NewHistoryIsEmptyAndReadOnly() {
        setUp();
        assertTrue(game.getMoveHistory().isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> game.getMoveHistory().clear());
    }

    @Test
    public void MH02EachAcceptedMoveAddsOneOrderedRecord() {
        opening();
        Piece white = board.getPiece(square("e2"));
        final Piece black = board.getPiece(square("e7"));
        play("e2", "e4");
        assertEquals(1, game.getMoveHistory().size());
        assertSame(white, last().getPiece());
        assertEquals(square("e2"), last().getFrom());
        assertEquals(square("e4"), last().getTo());
        play("e7", "e5");
        assertEquals(2, game.getMoveHistory().size());
        assertSame(white, game.getMoveHistory().get(0).getPiece());
        assertSame(black, last().getPiece());
        assertEquals(square("e7"), last().getFrom());
        assertEquals(square("e5"), last().getTo());
        assertNotation("e4", "e5");
    }

    @Test
    public void MH03OldSnapshotsStayStableAfterAnotherMove() {
        opening();
        play("e2", "e4");
        List<MoveRecord> snapshot = game.getMoveHistory();
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(snapshot.get(0)));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.remove(0));
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        assertThrows(UnsupportedOperationException.class, () -> snapshot.set(0, snapshot.get(0)));
        play("e7", "e5");
        assertEquals(1, snapshot.size());
        assertSame(snapshot.get(0), game.getMoveHistory().get(0));
        assertEquals(2, game.getMoveHistory().size());
    }

    @Test
    public void MH04RejectedMovesDoNotAddRecords() {
        opening();
        assertThrows(NullPointerException.class, () -> game.makeMove(null, square("e4")));
        assertThrows(NullPointerException.class, () -> game.makeMove(square("e2"), null));
        assertThrows(IllegalMoveException.class, () -> play("a3", "a4"));
        assertThrows(IllegalMoveException.class, () -> play("e1", "e2"));
        assertThrows(IllegalMoveException.class, () -> play("e2", "e5"));
        assertTrue(game.getMoveHistory().isEmpty());
        game.resign(Color.WHITE);
        assertThrows(IllegalMoveException.class, () -> play("e2", "e4"));
        assertTrue(game.getMoveHistory().isEmpty());
    }

    @Test
    public void MH05NewGameClearsHistoryWithoutChangingPriorSnapshots() {
        opening();
        play("e2", "e4");
        List<MoveRecord> snapshot = game.getMoveHistory();
        game.startNewGame();
        assertTrue(game.getMoveHistory().isEmpty());
        assertEquals(1, snapshot.size());
        assertEquals(square("e4"), snapshot.get(0).getTo());
    }

    @Test
    public void MH06CaptureRetainsTheOriginalTargetAndMovingPiece() {
        setUp("WHITE KING a1", "WHITE ROOK d4", "BLACK KING h8", "BLACK PAWN d6");
        Piece moving = board.getPiece(square("d4"));
        Piece captured = board.getPiece(square("d6"));
        play("d4", "d6");
        assertSame(moving, last().getPiece());
        assertSame(captured, last().getCaptured().orElseThrow());
        assertSame(moving, board.getPiece(square("d6")));
        assertFalse(last().isEnPassant());
        assertTrue(last().getPromotion().isEmpty());
        assertTrue(last().getCastling().isEmpty());
        assertNotation("Rxd6");
    }

    @Test
    public void MH07WhiteEnPassantRecordsTheRemovedAdjacentPawn() {
        opening();
        play("e2", "e4");
        play("a7", "a6");
        play("e4", "e5");
        final Piece victim = board.getPiece(square("d7"));
        play("d7", "d5");
        assertTrue(board.isEmpty(square("d6")));
        play("e5", "d6");
        assertTrue(last().isEnPassant());
        assertSame(victim, last().getCaptured().orElseThrow());
        assertTrue(board.isEmpty(square("d5")));
        assertEquals(5, game.getMoveHistory().size());
        assertNotation("e4", "a6", "e5", "d5", "exd6");
    }

    @Test
    public void MH07BlackEnPassantRecordsTheRemovedAdjacentPawn() {
        opening();
        play("a2", "a3");
        play("e7", "e5");
        play("a3", "a4");
        play("e5", "e4");
        final Piece victim = board.getPiece(square("d2"));
        play("d2", "d4");
        play("e4", "d3");
        assertTrue(last().isEnPassant());
        assertSame(victim, last().getCaptured().orElseThrow());
        assertTrue(board.isEmpty(square("d4")));
        assertEquals(6, game.getMoveHistory().size());
        assertEquals("exd3", new NotationFormatter().format(last()));
    }

    @Test
    public void MH08WhitePromotionToQueenRetainsTheOriginalPawn() {
        setUp("WHITE KING a1", "WHITE PAWN e7", "BLACK KING h6");
        Piece pawn = board.getPiece(square("e7"));
        game.makeMove(square("e7"), square("e8"), PieceType.QUEEN);
        assertSame(pawn, last().getPiece());
        assertSame(PieceType.QUEEN, last().getPromotion().orElseThrow());
        assertSame(PieceType.QUEEN, board.getPiece(square("e8")).getType());
        assertNotation("e8=Q");
    }

    @Test
    public void MH08BlackPromotionToQueenRetainsTheOriginalPawn() {
        setUp("WHITE KING a1", "BLACK KING h8", "BLACK PAWN e2");
        play("a1", "a2");
        Piece pawn = board.getPiece(square("e2"));
        game.makeMove(square("e2"), square("e1"), PieceType.QUEEN);
        assertSame(pawn, last().getPiece());
        assertSame(PieceType.QUEEN, last().getPromotion().orElseThrow());
        assertEquals("e1=Q", new NotationFormatter().format(last()));
    }

    @Test
    public void MH08WhitePromotionToRookRetainsTheOriginalPawn() {
        setUp("WHITE KING a1", "WHITE PAWN e7", "BLACK KING h6");
        Piece pawn = board.getPiece(square("e7"));
        game.makeMove(square("e7"), square("e8"), PieceType.ROOK);
        assertSame(pawn, last().getPiece());
        assertSame(PieceType.ROOK, last().getPromotion().orElseThrow());
        assertSame(PieceType.ROOK, board.getPiece(square("e8")).getType());
        assertNotation("e8=R");
    }

    @Test
    public void MH08BlackPromotionToRookRetainsTheOriginalPawn() {
        setUp("WHITE KING a1", "BLACK KING h8", "BLACK PAWN e2");
        play("a1", "a2");
        Piece pawn = board.getPiece(square("e2"));
        game.makeMove(square("e2"), square("e1"), PieceType.ROOK);
        assertSame(pawn, last().getPiece());
        assertSame(PieceType.ROOK, last().getPromotion().orElseThrow());
        assertEquals("e1=R", new NotationFormatter().format(last()));
    }

    @Test
    public void MH08WhitePromotionToBishopRetainsTheOriginalPawn() {
        setUp("WHITE KING a1", "WHITE PAWN e7", "BLACK KING h6");
        Piece pawn = board.getPiece(square("e7"));
        game.makeMove(square("e7"), square("e8"), PieceType.BISHOP);
        assertSame(pawn, last().getPiece());
        assertSame(PieceType.BISHOP, last().getPromotion().orElseThrow());
        assertSame(PieceType.BISHOP, board.getPiece(square("e8")).getType());
        assertNotation("e8=B");
    }

    @Test
    public void MH08BlackPromotionToBishopRetainsTheOriginalPawn() {
        setUp("WHITE KING a1", "BLACK KING h8", "BLACK PAWN e2");
        play("a1", "a2");
        Piece pawn = board.getPiece(square("e2"));
        game.makeMove(square("e2"), square("e1"), PieceType.BISHOP);
        assertSame(pawn, last().getPiece());
        assertSame(PieceType.BISHOP, last().getPromotion().orElseThrow());
        assertEquals("e1=B", new NotationFormatter().format(last()));
    }

    @Test
    public void MH08WhitePromotionToKnightRetainsTheOriginalPawn() {
        setUp("WHITE KING a1", "WHITE PAWN e7", "BLACK KING h6");
        Piece pawn = board.getPiece(square("e7"));
        game.makeMove(square("e7"), square("e8"), PieceType.KNIGHT);
        assertSame(pawn, last().getPiece());
        assertSame(PieceType.KNIGHT, last().getPromotion().orElseThrow());
        assertSame(PieceType.KNIGHT, board.getPiece(square("e8")).getType());
        assertNotation("e8=N");
    }

    @Test
    public void MH08BlackPromotionToKnightRetainsTheOriginalPawn() {
        setUp("WHITE KING a1", "BLACK KING h8", "BLACK PAWN e2");
        play("a1", "a2");
        Piece pawn = board.getPiece(square("e2"));
        game.makeMove(square("e2"), square("e1"), PieceType.KNIGHT);
        assertSame(pawn, last().getPiece());
        assertSame(PieceType.KNIGHT, last().getPromotion().orElseThrow());
        assertEquals("e1=N", new NotationFormatter().format(last()));
    }

    @Test
    public void MH08PromotionCaptureRetainsTheVictimAndChoice() {
        setUp("WHITE KING a1", "WHITE PAWN e7", "BLACK ROOK d8", "BLACK KING h6");
        final Piece victim = board.getPiece(square("d8"));
        game.makeMove(square("e7"), square("d8"), PieceType.KNIGHT);
        assertSame(victim, last().getCaptured().orElseThrow());
        assertSame(PieceType.PAWN, last().getPiece().getType());
        assertSame(PieceType.KNIGHT, last().getPromotion().orElseThrow());
        assertNotation("exd8=N");
    }

    @Test
    public void MH09WhiteKingSideCastleIsOneKingRecord() {
        setUp("WHITE KING e1", "WHITE ROOK a1", "WHITE ROOK h1",
                "BLACK KING e8", "BLACK ROOK a8", "BLACK ROOK h8");
        int before = game.getMoveHistory().size();
        play("e1", "g1");
        assertEquals(before + 1, game.getMoveHistory().size());
        assertSame(PieceType.KING, last().getPiece().getType());
        assertSame(CastlingSide.KING_SIDE, last().getCastling().orElseThrow());
        assertTrue(last().getCaptured().isEmpty());
        assertFalse(last().isEnPassant());
        assertEquals("O-O", new NotationFormatter().format(last()));
        assertSame(PieceType.ROOK, board.getPiece(square("f1")).getType());
    }

    @Test
    public void MH09WhiteQueenSideCastleIsOneKingRecord() {
        setUp("WHITE KING e1", "WHITE ROOK a1", "WHITE ROOK h1",
                "BLACK KING e8", "BLACK ROOK a8", "BLACK ROOK h8");
        int before = game.getMoveHistory().size();
        play("e1", "c1");
        assertEquals(before + 1, game.getMoveHistory().size());
        assertSame(PieceType.KING, last().getPiece().getType());
        assertSame(CastlingSide.QUEEN_SIDE, last().getCastling().orElseThrow());
        assertTrue(last().getCaptured().isEmpty());
        assertFalse(last().isEnPassant());
        assertEquals("O-O-O", new NotationFormatter().format(last()));
        assertSame(PieceType.ROOK, board.getPiece(square("d1")).getType());
    }

    @Test
    public void MH09BlackKingSideCastleIsOneKingRecord() {
        setUp("WHITE KING e1", "WHITE ROOK a1", "WHITE ROOK h1",
                "BLACK KING e8", "BLACK ROOK a8", "BLACK ROOK h8");
        play("a1", "a2");
        int before = game.getMoveHistory().size();
        play("e8", "g8");
        assertEquals(before + 1, game.getMoveHistory().size());
        assertSame(PieceType.KING, last().getPiece().getType());
        assertSame(CastlingSide.KING_SIDE, last().getCastling().orElseThrow());
        assertTrue(last().getCaptured().isEmpty());
        assertFalse(last().isEnPassant());
        assertEquals("O-O", new NotationFormatter().format(last()));
        assertSame(PieceType.ROOK, board.getPiece(square("f8")).getType());
    }

    @Test
    public void MH09BlackQueenSideCastleIsOneKingRecord() {
        setUp("WHITE KING e1", "WHITE ROOK a1", "WHITE ROOK h1",
                "BLACK KING e8", "BLACK ROOK a8", "BLACK ROOK h8");
        play("h1", "h2");
        int before = game.getMoveHistory().size();
        play("e8", "c8");
        assertEquals(before + 1, game.getMoveHistory().size());
        assertSame(PieceType.KING, last().getPiece().getType());
        assertSame(CastlingSide.QUEEN_SIDE, last().getCastling().orElseThrow());
        assertTrue(last().getCaptured().isEmpty());
        assertFalse(last().isEnPassant());
        assertEquals("O-O-O", new NotationFormatter().format(last()));
        assertSame(PieceType.ROOK, board.getPiece(square("d8")).getType());
    }

    @Test
    public void MH10OrdinaryCheckIsRecordedAfterPassingTheTurn() {
        setUp("WHITE KING e1", "WHITE ROOK a1", "BLACK KING e8");
        play("a1", "a8");
        assertTrue(last().isCheck());
        assertFalse(last().isCheckmate());
        assertSame(Color.BLACK, game.getCurrentPlayer());
        assertNotation("Ra8+");
    }

    @Test
    public void MH10FoolsMateProducesTheCompleteNotationHistory() {
        opening();
        play("f2", "f3");
        play("e7", "e5");
        play("g2", "g4");
        play("d8", "h4");
        assertTrue(last().isCheck());
        assertTrue(last().isCheckmate());
        assertSame(GameStatus.CHECKMATE, game.getStatus());
        assertSame(Color.WHITE, game.getCurrentPlayer());
        assertNotation("f3", "e5", "g4", "Qh4#");
    }

    @Test
    public void MH11OtherLegalKnightsRequireFileDisambiguation() {
        setUp("WHITE KING a1", "WHITE KNIGHT b1", "WHITE KNIGHT f1", "BLACK KING h8");
        play("b1", "d2");
        assertEquals(List.of(square("f1")), last().getOtherOrigins());
        assertNotation("Nbd2");
    }

    @Test
    public void MH12RooksOnTheSameFileRequireRankDisambiguation() {
        setUp("WHITE KING h1", "WHITE ROOK a1", "WHITE ROOK a3", "BLACK KING h8");
        play("a1", "a2");
        assertEquals(List.of(square("a3")), last().getOtherOrigins());
        assertNotation("R1a2");
    }

    @Test
    public void MH13QueensSharingFileAndRankRequireFullDisambiguation() {
        setUp("WHITE KING a1", "WHITE QUEEN h4", "WHITE QUEEN h1",
                "WHITE QUEEN e4", "BLACK KING b8");
        play("h4", "e1");
        assertEquals(List.of(square("e4"), square("h1")), last().getOtherOrigins());
        assertNotation("Qh4e1");
    }

    @Test
    public void MH14PinnedKnightDoesNotCauseDisambiguation() {
        setUp("WHITE KING e1", "WHITE KNIGHT c2", "WHITE KNIGHT e2",
                "BLACK ROOK e8", "BLACK KING h8");
        play("c2", "d4");
        assertTrue(last().getOtherOrigins().isEmpty());
        assertNotation("Nd4");
    }

    @Test
    public void MH15OtherColorsTypesAndUnreachablePiecesDoNotCauseDisambiguation() {
        setUp("WHITE KING a1", "WHITE KNIGHT b1", "WHITE KNIGHT h1",
                "WHITE BISHOP f1", "BLACK KNIGHT f3", "BLACK KING h8");
        play("b1", "d2");
        assertTrue(last().getOtherOrigins().isEmpty());
        assertNotation("Nd2");
    }

    @Test
    public void MH16ReadingAndFormattingHistoryDoesNotChangeGameState() {
        opening();
        play("e2", "e4");
        final Board before = board.copy();
        assertNotation("e4");
        assertNotation("e4");
        MoveRuleAssertions.assertSameSquares(before, board);
        assertSame(Color.BLACK, game.getCurrentPlayer());
        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        for (Color color : Color.values()) {
            assertTrue(game.canCastleKingSide(color));
            assertTrue(game.canCastleQueenSide(color));
        }
    }

    @Test
    public void MH17RejectedPromotionAddsNothing() {
        setUp("WHITE KING a1", "WHITE PAWN e7", "BLACK KING h6");
        assertThrows(IllegalMoveException.class,
                () -> game.makeMove(square("e7"), square("e8"), PieceType.KING));
        assertTrue(game.getMoveHistory().isEmpty());
    }

    @Test
    public void MH18PromotionQueryWithoutAChosenMoveAddsNothing() {
        setUp("WHITE KING a1", "WHITE PAWN e7", "BLACK KING h6");
        assertTrue(game.requiresPromotion(square("e7"), square("e8")));
        assertTrue(game.getMoveHistory().isEmpty());
        assertSame(PieceType.PAWN, board.getPiece(square("e7")).getType());
    }

    @Test
    public void MH19RepeatedLegalMoveSearchesAddNothing() {
        opening();
        assertTrue(game.hasAnyLegalMove());
        assertTrue(game.hasAnyLegalMove());
        assertTrue(game.getMoveHistory().isEmpty());
        play("e2", "e4");
        List<MoveRecord> snapshot = game.getMoveHistory();
        assertTrue(game.hasAnyLegalMove());
        assertEquals(snapshot, game.getMoveHistory());
    }

    @Test
    public void MH20ResignationAndDrawAgreementAddNoMoveRecords() {
        opening();
        game.resign(Color.WHITE);
        assertTrue(game.getMoveHistory().isEmpty());
        opening();
        play("e2", "e4");
        List<MoveRecord> snapshot = game.getMoveHistory();
        game.agreeDraw();
        assertEquals(snapshot, game.getMoveHistory());
    }

    @Test
    public void MH04RejectedMoveKeepsAllPreviouslyAcceptedRecords() {
        opening();
        play("e2", "e4");
        List<MoveRecord> before = game.getMoveHistory();
        final Board boardBefore = board.copy();
        assertThrows(IllegalMoveException.class, () -> play("e7", "e4"));
        assertEquals(before, game.getMoveHistory());
        assertSame(before.get(0), game.getMoveHistory().get(0));
        MoveRuleAssertions.assertSameSquares(boardBefore, board);
        assertSame(Color.BLACK, game.getCurrentPlayer());
    }

    @Test
    public void MH16HistoryAndNotationQueriesPreserveEnPassantEligibility() {
        opening();
        play("e2", "e4");
        play("a7", "a6");
        play("e4", "e5");
        play("d7", "d5");
        List<MoveRecord> before = game.getMoveHistory();
        assertNotation("e4", "a6", "e5", "d5");
        assertTrue(game.hasAnyLegalMove());
        assertEquals(before, game.getMoveHistory());
        play("e5", "d6");
        assertTrue(last().isEnPassant());
        assertEquals("exd6", new NotationFormatter().format(last()));
    }
}
