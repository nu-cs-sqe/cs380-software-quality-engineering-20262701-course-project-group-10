package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class PositionKeyTests {
    private static final int FILE_E = 4;
    private static final int RANK_4 = 3;
    private static final Position E4 = new Position(FILE_E, RANK_4);

    // PK01: two boards with the same pieces give equal keys with equal hash codes.
    @Test
    public void PK01SamePositionGivesEqualKeys() {
        PositionKey first = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE).build();
        PositionKey second = PositionKey.builder(boardWithKnightOnE4(), Color.WHITE).build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    // A fresh board each time, so equal keys cannot come from sharing one board.
    private Board boardWithKnightOnE4() {
        Board board = new Board();
        board.placePiece(new Piece(PieceType.KNIGHT, Color.WHITE), E4);
        return board;
    }
}
