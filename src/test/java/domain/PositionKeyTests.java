package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

public class PositionKeyTests {
    private static final int FILE_A = 0;
    private static final int FILE_E = 4;
    private static final int RANK_1 = 0;
    private static final int RANK_4 = 3;
    private static final Position A1 = new Position(FILE_A, RANK_1);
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

    // A fresh board each time, so equal keys cannot come from sharing one board.
    private Board boardWithKnightOnE4() {
        Board board = new Board();
        board.placePiece(new Piece(PieceType.KNIGHT, Color.WHITE), E4);
        return board;
    }
}
