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
}
