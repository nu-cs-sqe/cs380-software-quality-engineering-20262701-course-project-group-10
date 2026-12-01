package domain;

/** An immutable snapshot of what makes two positions the same for repetition. */
public final class PositionKey {
    private final Color sideToMove;

    private PositionKey(Builder builder) {
        sideToMove = builder.sideToMove;
    }

    public static Builder builder(Board board, Color sideToMove) {
        return new Builder(sideToMove);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof PositionKey)) {
            return false;
        }
        return sideToMove == ((PositionKey) other).sideToMove;
    }

    @Override
    public int hashCode() {
        return sideToMove.hashCode();
    }

    /** Collects the parts of a position before building its key. */
    public static final class Builder {
        private final Color sideToMove;

        private Builder(Color sideToMove) {
            this.sideToMove = sideToMove;
        }

        public PositionKey build() {
            return new PositionKey(this);
        }
    }
}
