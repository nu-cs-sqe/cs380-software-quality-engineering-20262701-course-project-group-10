package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class PositionKeyTests {
    private static final int FILE_A = 0;
    private static final int FILE_D = 3;
    private static final int FILE_E = 4;
    private static final int FILE_F = 5;
    private static final int FILE_H = 7;
    private static final int RANK_1 = 0;
    private static final int RANK_4 = 3;
    private static final int RANK_5 = 4;
    private static final int RANK_6 = 5;
    private static final int RANK_8 = 7;
    private static final Position A1 = new Position(FILE_A, RANK_1);
    private static final Position D6 = new Position(FILE_D, RANK_6);
    private static final Position E6 = new Position(FILE_E, RANK_6);
    private static final Position F5 = new Position(FILE_F, RANK_5);
    private static final Position H8 = new Position(FILE_H, RANK_8);
    private static final Position E4 = new Position(FILE_E, RANK_4);

    // PK01: two boards with the same pieces give equal keys with equal hash codes.
    @Test
    public void PK01SamePositionGivesEqualKeys() {
        PositionKey first = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE).build();
        PositionKey second = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE).build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    // PK02: the same pieces with a different side to move are a different position.
    @Test
    public void PK02DifferentSideToMoveGivesDifferentKeys() {
        PositionKey whiteToMove = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE).build();
        PositionKey blackToMove = PositionKey.builder(boardWithKnightOnE4(), Color.BLACK).build();

        assertNotEquals(whiteToMove, blackToMove);
    }

    // PK03: a piece on the first square (a1) in only one board makes the keys differ.
    @Test
    public void PK03DifferentPieceOnFirstSquareGivesDifferentKeys() {
        Board withRook = boardWithKnightOnE4();
        withRook.placePiece(new Piece(PieceType.ROOK, Color.WHITE), A1);

        PositionKey rookOnA1 = PositionKey.builder(withRook, Color.WHITE).build();
        PositionKey emptyA1 = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE).build();

        assertNotEquals(rookOnA1, emptyA1);
    }

    // PK04: a piece on the last square (h8) in only one board makes the keys differ.
    @Test
    public void PK04DifferentPieceOnLastSquareGivesDifferentKeys() {
        Board withRook = boardWithKnightOnE4();
        withRook.placePiece(new Piece(PieceType.ROOK, Color.BLACK), H8);

        PositionKey rookOnH8 = PositionKey.builder(withRook, Color.WHITE).build();
        PositionKey emptyH8 = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE).build();

        assertNotEquals(rookOnH8, emptyH8);
    }

    // PK05: the same square holding a knight of the other color is a different position.
    @Test
    public void PK05DifferentPieceColorGivesDifferentKeys() {
        Board blackKnight = new Board();
        blackKnight.placePiece(new Piece(PieceType.KNIGHT, Color.BLACK), E4);

        PositionKey white = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE).build();
        PositionKey black = PositionKey.builder(blackKnight, Color.WHITE).build();

        assertNotEquals(white, black);
    }

    // PK06: the same square holding another piece type of the same color is different.
    @Test
    public void PK06DifferentPieceTypeGivesDifferentKeys() {
        Board whiteBishop = new Board();
        whiteBishop.placePiece(new Piece(PieceType.BISHOP, Color.WHITE), E4);

        PositionKey knight = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE).build();
        PositionKey bishop = PositionKey.builder(whiteBishop, Color.WHITE).build();

        assertNotEquals(knight, bishop);
    }

    // PK07: a White king-side castling right in only one key makes them differ.
    @Test
    public void PK07WhiteKingSideRightGivesDifferentKeys() {
        PositionKey withRight = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE)
                .castlingRight(Color.WHITE, CastlingSide.KING_SIDE).build();
        PositionKey without = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE).build();

        assertNotEquals(withRight, without);
    }

    // PK08: a White queen-side castling right in only one key makes them differ.
    @Test
    public void PK08WhiteQueenSideRightGivesDifferentKeys() {
        assertNotEquals(keyWithRight(Color.WHITE, CastlingSide.QUEEN_SIDE), keyWithNoRights());
    }

    // PK09: a Black king-side castling right in only one key makes them differ.
    @Test
    public void PK09BlackKingSideRightGivesDifferentKeys() {
        assertNotEquals(keyWithRight(Color.BLACK, CastlingSide.KING_SIDE), keyWithNoRights());
    }

    // PK10: a Black queen-side castling right in only one key makes them differ.
    @Test
    public void PK10BlackQueenSideRightGivesDifferentKeys() {
        assertNotEquals(keyWithRight(Color.BLACK, CastlingSide.QUEEN_SIDE), keyWithNoRights());
    }

    // PK16: which right is held matters, not just whether one is held.
    @Test
    public void PK16DifferentRightsGiveDifferentKeys() {
        assertNotEquals(keyWithRight(Color.WHITE, CastlingSide.KING_SIDE),
                keyWithRight(Color.WHITE, CastlingSide.QUEEN_SIDE));
    }

    // PK11: an en passant target in only one key makes them differ.
    @Test
    public void PK11EnPassantTargetGivesDifferentKeys() {
        PositionKey withTarget = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE)
                .enPassantTarget(D6).build();

        assertNotEquals(withTarget, keyWithNoRights());
    }

    // PK12: two different en passant targets make the keys differ.
    @Test
    public void PK12DifferentEnPassantTargetsGiveDifferentKeys() {
        PositionKey onD6 = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE)
                .enPassantTarget(D6).build();
        PositionKey onE6 = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE)
                .enPassantTarget(E6).build();

        assertNotEquals(onD6, onE6);
    }

    // PK17: keys that differ only in the en passant target also differ in hash code,
    // so hash-based collections can tell them apart.
    @Test
    public void PK17DifferentKeysGiveDifferentHashCodes() {
        PositionKey onD6 = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE)
                .enPassantTarget(D6).build();
        PositionKey onE6 = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE)
                .enPassantTarget(E6).build();

        assertNotEquals(onD6.hashCode(), onE6.hashCode());
    }

    // PK13: the key is a snapshot; moving a piece afterwards does not change it.
    @Test
    public void PK13KeyIsNotChangedByLaterBoardMoves() {
        Board board = boardWithKnightOnE4();
        PositionKey key = PositionKey.builder(board, Color.WHITE).build();

        board.movePiece(E4, F5);

        assertEquals(keyWithNoRights(), key);
    }

    // PK14: equals rejects null and other types, and accepts the same key.
    @Test
    public void PK14EqualsHandlesNullOtherTypesAndItself() {
        PositionKey key = keyWithNoRights();

        assertFalse(key.equals(null));
        assertFalse(key.equals("e4"));
        assertTrue(key.equals(key));
    }

    // PK15: null pointer boundary for every input.
    @Test
    public void PK15NullInputsAreRejected() {
        Board board = boardWithKnightOnE4();
        PositionKey.Builder builder = PositionKey.builder(board, Color.WHITE);

        assertThrows(NullPointerException.class, () -> PositionKey.builder(null, Color.WHITE));
        assertThrows(NullPointerException.class, () -> PositionKey.builder(board, null));
        assertThrows(NullPointerException.class,
                () -> builder.castlingRight(null, CastlingSide.KING_SIDE));
        assertThrows(NullPointerException.class, () -> builder.castlingRight(Color.WHITE, null));
        assertThrows(NullPointerException.class, () -> builder.enPassantTarget(null));
    }

    private PositionKey keyWithRight(Color color, CastlingSide side) {
        return PositionKey.builder(boardWithKnightOnE4(), Color.WHITE)
                .castlingRight(color, side).build();
    }

    private PositionKey keyWithNoRights() {
        return PositionKey.builder(boardWithKnightOnE4(), Color.WHITE).build();
    }

    // A fresh board each time, so equal keys cannot come from sharing one board.
    private Board boardWithKnightOnE4() {
        Board board = new Board();
        board.placePiece(new Piece(PieceType.KNIGHT, Color.WHITE), E4);
        return board;
    }
}
