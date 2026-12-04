package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Stateless draw rules for move history and remaining material. */
public class DrawRules {
    private static final int BOARD_SIZE = 8;
    // Fifty moves by each player, counted in half-moves.
    private static final int FIFTY_MOVE_LIMIT = 100;
    private static final int REPETITION_LIMIT = 3;

    public boolean isFiftyMoveDraw(List<MoveRecord> history) {
        Objects.requireNonNull(history, "history");
        // Only the run since the latest reset counts, so walk back from the newest move.
        int quietMoves = 0;
        for (int index = history.size() - 1; index >= 0; index--) {
            if (resetsCount(history.get(index))) {
                break;
            }
            quietMoves++;
        }
        return quietMoves >= FIFTY_MOVE_LIMIT;
    }

    public boolean isThreefoldRepetition(List<PositionKey> positions) {
        Objects.requireNonNull(positions, "positions");
        if (positions.isEmpty()) {
            return false;
        }
        // The game ends as soon as any position reaches three, which is always the newest.
        PositionKey newest = positions.get(positions.size() - 1);
        return Collections.frequency(positions, newest) >= REPETITION_LIMIT;
    }

    // En passant and promotion are pawn moves, so they reset the count too.
    private boolean resetsCount(MoveRecord move) {
        return move.getPiece().getType() == PieceType.PAWN || move.getCaptured().isPresent();
    }

    public boolean isInsufficientMaterial(Board board) {
        Objects.requireNonNull(board, "board");
        List<Position> occupied = occupiedSquares(board);
        if (!hasOneKingPerSide(board, occupied)) {
            return false;
        }
        List<Position> material = new ArrayList<>();
        for (Position square : occupied) {
            if (board.getPiece(square).getType() != PieceType.KING) {
                material.add(square);
            }
        }
        if (material.size() == 1) {
            PieceType type = board.getPiece(material.get(0)).getType();
            return type == PieceType.BISHOP || type == PieceType.KNIGHT;
        }
        if (material.size() == 2) {
            return matchingBishops(board, material.get(0), material.get(1));
        }
        return material.isEmpty();
    }

    private List<Position> occupiedSquares(Board board) {
        List<Position> occupied = new ArrayList<>();
        for (int file = 0; file < BOARD_SIZE; file++) {
            for (int rank = 0; rank < BOARD_SIZE; rank++) {
                Position square = new Position(file, rank);
                if (board.getPiece(square) != null) {
                    occupied.add(square);
                }
            }
        }
        return occupied;
    }

    private boolean hasOneKingPerSide(Board board, List<Position> occupied) {
        List<Color> kings = new ArrayList<>();
        for (Position square : occupied) {
            Piece piece = board.getPiece(square);
            if (piece.getType() == PieceType.KING) {
                kings.add(piece.getColor());
            }
        }
        return Collections.frequency(kings, Color.WHITE) == 1
                && Collections.frequency(kings, Color.BLACK) == 1;
    }

    private boolean matchingBishops(Board board, Position first, Position second) {
        Piece left = board.getPiece(first);
        Piece right = board.getPiece(second);
        return left.getType() == PieceType.BISHOP && right.getType() == PieceType.BISHOP
                && left.getColor() != right.getColor()
                && (first.getFile() + first.getRank()) % 2
                == (second.getFile() + second.getRank()) % 2;
    }

    public boolean hasOnlyKing(Board board, Color color) {
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(color, "color");
        int kings = 0;
        for (Position square : occupiedSquares(board)) {
            Piece piece = board.getPiece(square);
            if (piece.getColor() == color) {
                if (piece.getType() != PieceType.KING) {
                    return false;
                }
                kings++;
            }
        }
        return kings == 1;
    }
}
