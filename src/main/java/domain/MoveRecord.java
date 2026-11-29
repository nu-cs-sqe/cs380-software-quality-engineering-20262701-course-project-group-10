package domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Immutable facts about one accepted move, independent of notation and the board. */
public final class MoveRecord {
    private final Piece piece;
    private final Position from;
    private final Position to;
    private final CastlingSide castling;
    private final PieceType promotion;
    private final Piece captured;

    private MoveRecord(Builder builder) {
        piece = builder.piece;
        from = builder.from;
        to = builder.to;
        castling = builder.castling;
        promotion = builder.promotion;
        captured = builder.captured;
    }

    public static Builder builder(Piece piece, Position from, Position to) {
        return new Builder(piece, from, to);
    }

    public Piece getPiece() {
        return piece;
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    public Optional<Piece> getCaptured() {
        return Optional.ofNullable(captured);
    }

    public Optional<PieceType> getPromotion() {
        return Optional.ofNullable(promotion);
    }

    public Optional<CastlingSide> getCastling() {
        return Optional.ofNullable(castling);
    }

    public boolean isEnPassant() {
        return false;
    }

    public boolean isCheck() {
        return false;
    }

    public boolean isCheckmate() {
        return false;
    }

    public List<Position> getOtherOrigins() {
        return List.of();
    }

    /** Collects a move's facts and builds independent immutable snapshots. */
    public static final class Builder {
        private final Piece piece;
        private final Position from;
        private final Position to;
        private CastlingSide castling;
        private PieceType promotion;
        private Piece captured;

        private Builder(Piece piece, Position from, Position to) {
            this.piece = Objects.requireNonNull(piece, "piece");
            this.from = Objects.requireNonNull(from, "from");
            this.to = Objects.requireNonNull(to, "to");
        }

        public Builder captured(Piece captured) {
            this.captured = Objects.requireNonNull(captured, "captured");
            return this;
        }

        public Builder promotion(PieceType promotion) {
            Objects.requireNonNull(promotion, "promotion");
            if (promotion == PieceType.KING || promotion == PieceType.PAWN) {
                throw new IllegalArgumentException("Promotion must be queen, rook, bishop or knight");
            }
            this.promotion = promotion;
            return this;
        }

        public Builder castling(CastlingSide castling) {
            this.castling = Objects.requireNonNull(castling, "castling");
            return this;
        }

        public MoveRecord build() {
            return new MoveRecord(this);
        }
    }
}
