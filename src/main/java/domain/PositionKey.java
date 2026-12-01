package domain;

import java.util.Arrays;

/** An immutable snapshot of what makes two positions the same for repetition. */
public final class PositionKey {
    private static final int BOARD_SIZE = 8;
    private static final String EMPTY = "";

    private final Color sideToMove;
    private final String[] squares;

    private PositionKey(Builder builder) {
        sideToMove = builder.sideToMove;
        squares = builder.squares.clone();
    }

    public static Builder builder(Board board, Color sideToMove) {
        return new Builder(board, sideToMove);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof PositionKey)) {
            return false;
        }
        PositionKey key = (PositionKey) other;
        return sideToMove == key.sideToMove && Arrays.equals(squares, key.squares);
    }

    @Override
    public int hashCode() {
        return sideToMove.hashCode() + Arrays.hashCode(squares);
    }

    /** Collects the parts of a position before building its key. */
    public static final class Builder {
        private final Color sideToMove;
        // Copied now, so moving pieces on the board later cannot change the key.
        private final String[] squares = new String[BOARD_SIZE * BOARD_SIZE];

        private Builder(Board board, Color sideToMove) {
            this.sideToMove = sideToMove;
            for (int file = 0; file < BOARD_SIZE; file++) {
                for (int rank = 0; rank < BOARD_SIZE; rank++) {
                    squares[file * BOARD_SIZE + rank] =
                            squareCode(board.getPiece(new Position(file, rank)));
                }
            }
        }

        // Piece has no equals, so each square is stored as its color and type names.
        private static String squareCode(Piece piece) {
            if (piece == null) {
                return EMPTY;
            }
            return piece.getColor().name() + piece.getType().name();
        }

        public PositionKey build() {
            return new PositionKey(this);
        }
    }
}
