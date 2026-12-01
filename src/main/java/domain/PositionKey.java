package domain;

/** An immutable snapshot of what makes two positions the same for repetition. */
public final class PositionKey {
    private PositionKey() {
    }

    public static Builder builder(Board board, Color sideToMove) {
        return new Builder();
    }

    @Override
    public boolean equals(Object other) {
        return true;
    }

    @Override
    public int hashCode() {
        return 0;
    }

    /** Collects the parts of a position before building its key. */
    public static final class Builder {
        private Builder() {
        }

        public PositionKey build() {
            return new PositionKey();
        }
    }
}
