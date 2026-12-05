package domain;

/** The time each player gets for the whole game, chosen before it starts. */
public enum TimeControl {
    UNTIMED,
    FIVE_MINUTES,
    TEN_MINUTES,
    FIFTEEN_MINUTES;

    private static final long FIVE_MINUTES_MILLIS = 300000;
    private static final long TEN_MINUTES_MILLIS = 600000;
    private static final long FIFTEEN_MINUTES_MILLIS = 900000;

    public boolean isTimed() {
        return this != UNTIMED;
    }

    public long getStartingMillis() {
        switch (this) {
            case FIVE_MINUTES:
                return FIVE_MINUTES_MILLIS;
            case TEN_MINUTES:
                return TEN_MINUTES_MILLIS;
            case FIFTEEN_MINUTES:
                return FIFTEEN_MINUTES_MILLIS;
            default:
                throw new IllegalStateException("An untimed game has no starting time");
        }
    }
}
