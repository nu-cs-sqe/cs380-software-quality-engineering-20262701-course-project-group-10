package domain;

import java.util.Objects;

/** Formats accepted move facts as language-independent Standard Algebraic Notation. */
public class NotationFormatter {
    private static final char FIRST_FILE = 'a';

    public String format(MoveRecord move) {
        Objects.requireNonNull(move, "move");
        if (move.getCastling().isPresent()) {
            String castle = move.getCastling().orElseThrow() == CastlingSide.KING_SIDE
                    ? "O-O" : "O-O-O";
            return castle + suffix(move);
        }
        boolean capture = move.getCaptured().isPresent() || move.isEnPassant();
        String promotion = move.getPromotion().map(type -> "=" + pieceLetter(type)).orElse("");
        return normalMove(move, capture) + promotion + suffix(move);
    }

    private String file(Position position) {
        return String.valueOf((char) (FIRST_FILE + position.getFile()));
    }

    private String square(Position position) {
        return file(position) + (position.getRank() + 1);
    }

    private String pieceLetter(PieceType type) {
        switch (type) {
            case KING:
                return "K";
            case QUEEN:
                return "Q";
            case ROOK:
                return "R";
            case BISHOP:
                return "B";
            case KNIGHT:
                return "N";
            default:
                return "";
        }
    }

    private String normalMove(MoveRecord move, boolean capture) {
        PieceType type = move.getPiece().getType();
        String prefix = pieceLetter(type);
        if (type == PieceType.PAWN && capture) {
            prefix = file(move.getFrom());
        } else if (type != PieceType.PAWN && type != PieceType.KING) {
            prefix += disambiguation(move);
        }
        return prefix + (capture ? "x" : "") + square(move.getTo());
    }

    private String suffix(MoveRecord move) {
        if (move.isCheckmate()) {
            return "#";
        }
        return move.isCheck() ? "+" : "";
    }

    private String disambiguation(MoveRecord move) {
        if (move.getOtherOrigins().isEmpty()) {
            return "";
        }
        boolean sameFile = false;
        boolean sameRank = false;
        for (Position other : move.getOtherOrigins()) {
            sameFile |= other.getFile() == move.getFrom().getFile();
            sameRank |= other.getRank() == move.getFrom().getRank();
        }
        if (!sameFile) {
            return file(move.getFrom());
        }
        String rank = String.valueOf(move.getFrom().getRank() + 1);
        return sameRank ? file(move.getFrom()) + rank : rank;
    }
}
