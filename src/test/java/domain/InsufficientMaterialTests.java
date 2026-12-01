package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class InsufficientMaterialTests {
    private final DrawRules rules = new DrawRules();

    private Board board(String... pieces) {
        Board board = new Board();
        for (String specification : pieces) {
            String[] parts = specification.split(" ");
            Position position = new Position(parts[2].charAt(0) - 'a', parts[2].charAt(1) - '1');
            board.placePiece(new Piece(PieceType.valueOf(parts[1]), Color.valueOf(parts[0])),
                    position);
        }
        return board;
    }

    private void assertMaterial(boolean expected, String... pieces) {
        Board board = board(pieces);
        Board before = board.copy();
        assertEquals(expected, rules.isInsufficientMaterial(board));
        assertEquals(expected, rules.isInsufficientMaterial(board));
        MoveRuleAssertions.assertSameSquares(before, board);
    }

    @Test
    public void IM01LoneKingsCannotCheckmate() {
        assertMaterial(true, "WHITE KING a1", "BLACK KING h8");
    }

    @Test
    public void IM12NullBoardIsRejected() {
        assertThrows(NullPointerException.class, () -> rules.isInsufficientMaterial(null));
    }

    @Test
    public void IM13MissingAndDuplicateKingsAreNotDeclaredDraws() {
        assertMaterial(false);
        assertMaterial(false, "WHITE KING a1");
        assertMaterial(false, "BLACK KING h8");
        assertMaterial(false, "WHITE KING a1", "WHITE KING b1", "BLACK KING h8");
        assertMaterial(false, "WHITE KING a1", "BLACK KING g8", "BLACK KING h8");
    }

    @Test
    public void IM02OneBishopForEitherPlayerIsInsufficient() {
        for (Color color : Color.values()) {
            assertMaterial(true, "WHITE KING a1", "BLACK KING h8", color + " BISHOP c1");
            assertMaterial(true, "WHITE KING a1", "BLACK KING h8", color + " BISHOP a8");
        }
    }

    @Test
    public void IM03OneKnightForEitherPlayerIsInsufficient() {
        for (Color color : Color.values()) {
            assertMaterial(true, "WHITE KING a1", "BLACK KING h8", color + " KNIGHT b1");
        }
    }

    @Test
    public void IM04OpposingBishopsOnDarkSquaresAreInsufficient() {
        assertMaterial(true, "WHITE KING a1", "BLACK KING h8",
                "WHITE BISHOP c1", "BLACK BISHOP f8");
    }

    @Test
    public void IM05OpposingBishopsOnLightSquaresIgnoreOwnerOrder() {
        assertMaterial(true, "WHITE KING a1", "BLACK KING h8",
                "WHITE BISHOP b1", "BLACK BISHOP c8");
        assertMaterial(true, "WHITE KING a1", "BLACK KING h8",
                "BLACK BISHOP b1", "WHITE BISHOP c8");
    }

    @Test
    public void IM06OppositeSquareColorsAreNotAnAutomaticDraw() {
        assertMaterial(false, "WHITE KING a1", "BLACK KING h8",
                "WHITE BISHOP c1", "BLACK BISHOP c8");
        assertMaterial(false, "WHITE KING a1", "BLACK KING h8",
                "BLACK BISHOP c1", "WHITE BISHOP c8");
    }

    @Test
    public void IM07TwoBishopsOnTheSameSideDoNotMatchTheTicketPattern() {
        for (Color color : Color.values()) {
            assertMaterial(false, "WHITE KING a1", "BLACK KING h8",
                    color + " BISHOP a2", color + " BISHOP c4");
        }
    }

    @Test
    public void IM14BothFileAndRankDetermineTheSquareColor() {
        assertMaterial(true, "WHITE KING a1", "BLACK KING h8",
                "WHITE BISHOP b2", "BLACK BISHOP d4");
        assertMaterial(false, "WHITE KING a1", "BLACK KING h8",
                "WHITE BISHOP b2", "BLACK BISHOP e4");
        assertMaterial(false, "WHITE KING a1", "BLACK KING h8",
                "WHITE BISHOP b2", "BLACK BISHOP d5");
        assertMaterial(true, "WHITE KING a1", "BLACK KING h8",
                "WHITE BISHOP b2", "BLACK BISHOP e5");
    }

    @Test
    public void IM08RooksAndQueensKeepBothSidesOutOfTheAutomaticDraw() {
        for (Color color : Color.values()) {
            assertMaterial(false, "WHITE KING a1", "BLACK KING h8", color + " ROOK d4");
            assertMaterial(false, "WHITE KING a1", "BLACK KING h8", color + " QUEEN d4");
        }
    }

    @Test
    public void IM09AnyPawnPreventsTheMaterialDrawEvenAtAnEdge() {
        for (Color color : Color.values()) {
            assertMaterial(false, "WHITE KING a1", "BLACK KING h8", color + " PAWN a8");
            assertMaterial(false, "WHITE KING a1", "BLACK KING h8", color + " PAWN h1");
        }
    }

    @Test
    public void IM10TwoKnightsOrMixedMinorsAreNotAutomaticDraws() {
        for (Color color : Color.values()) {
            assertMaterial(false, "WHITE KING a1", "BLACK KING h8",
                    color + " KNIGHT b1", color + " KNIGHT g1");
        }
        assertMaterial(false, "WHITE KING a1", "BLACK KING h8",
                "WHITE KNIGHT b1", "BLACK KNIGHT g8");
        assertMaterial(false, "WHITE KING a1", "BLACK KING h8",
                "WHITE BISHOP b1", "BLACK KNIGHT g8");
        assertMaterial(false, "WHITE KING a1", "BLACK KING h8",
                "WHITE KNIGHT b1", "BLACK BISHOP g8");
    }

    @Test
    public void IM11ManyPiecesAndAFullBoardAreNotAutomaticDraws() {
        assertMaterial(false, "WHITE KING a1", "BLACK KING h8",
                "WHITE KNIGHT b1", "BLACK KNIGHT g8", "WHITE BISHOP c1");
        Board crowded = new Board();
        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) {
                crowded.placePiece(new Piece(PieceType.PAWN, Color.WHITE),
                        new Position(file, rank));
            }
        }
        crowded.placePiece(new Piece(PieceType.KING, Color.WHITE), new Position(0, 0));
        crowded.placePiece(new Piece(PieceType.KING, Color.BLACK), new Position(7, 7));
        assertFalse(rules.isInsufficientMaterial(crowded));
    }

    @Test
    public void IM18RepeatedQueriesPreservePiecesAtEveryBoardBoundary() {
        assertMaterial(true, "WHITE KING a8", "BLACK KING h1");
        assertMaterial(true, "WHITE KING h1", "BLACK KING a8",
                "WHITE BISHOP a1", "BLACK BISHOP h8");
    }

    @Test
    public void IM15LoneKingIsIndependentOfTheOpponentsMaterial() {
        Board ending = board("WHITE KING a1", "BLACK KING h8", "BLACK ROOK h6");
        assertTrue(rules.hasOnlyKing(ending, Color.WHITE));
        assertFalse(rules.hasOnlyKing(ending, Color.BLACK));
        Board mirror = board("WHITE KING a1", "WHITE QUEEN c3", "BLACK KING h8");
        assertFalse(rules.hasOnlyKing(mirror, Color.WHITE));
        assertTrue(rules.hasOnlyKing(mirror, Color.BLACK));
    }

    @Test
    public void IM16EveryOwnNonKingPiecePreventsTheLoneKingResult() {
        for (PieceType type : PieceType.values()) {
            if (type != PieceType.KING) {
                for (Color color : Color.values()) {
                    Board ending = board("WHITE KING a1", "BLACK KING h8",
                            color + " " + type + " d4");
                    assertFalse(rules.hasOnlyKing(ending, color));
                }
            }
        }
    }

    @Test
    public void IM17MissingDuplicateAndNullLoneKingInputsAreHandled() {
        assertFalse(rules.hasOnlyKing(new Board(), Color.WHITE));
        assertFalse(rules.hasOnlyKing(board("WHITE KING a1", "WHITE KING b1"), Color.WHITE));
        assertThrows(NullPointerException.class, () -> rules.hasOnlyKing(null, Color.WHITE));
        assertThrows(NullPointerException.class, () -> rules.hasOnlyKing(new Board(), null));
    }

    @Test
    public void IM14MatchingLightSquaresCanHaveDifferentFileRankOrdering() {
        assertMaterial(true, "WHITE KING a1", "BLACK KING h8",
                "WHITE BISHOP a2", "BLACK BISHOP h7");
    }

    @Test
    public void IM18ClockQueriesRetainAllBoardReferences() {
        Board ending = board("WHITE KING a1", "BLACK KING h8", "BLACK QUEEN c5");
        final Board before = ending.copy();
        assertTrue(rules.hasOnlyKing(ending, Color.WHITE));
        assertFalse(rules.hasOnlyKing(ending, Color.BLACK));
        assertTrue(rules.hasOnlyKing(ending, Color.WHITE));
        MoveRuleAssertions.assertSameSquares(before, ending);
    }

    @Test
    public void IM15TheOpponentsPawnDoesNotGiveTheLoneKingMatingMaterial() {
        Board ending = board("WHITE KING a1", "BLACK KING h8", "BLACK PAWN d4");
        assertFalse(rules.isInsufficientMaterial(ending));
        assertTrue(rules.hasOnlyKing(ending, Color.WHITE));
        assertFalse(rules.hasOnlyKing(ending, Color.BLACK));
    }
}
