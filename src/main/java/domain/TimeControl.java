package domain;

/** The time each player gets for the whole game, chosen before it starts. */
public enum TimeControl {
    UNTIMED,
    FIVE_MINUTES,
    TEN_MINUTES,
    FIFTEEN_MINUTES;

    private static final long FIVE_MINUTES_MILLIS = 300000;
    private static final long TEN_MINUTES_MILLIS = 600000;

    public boolean isTimed() {
        return this != UNTIMED;
    }

    public long getStartingMillis() {
        return this == TEN_MINUTES ? TEN_MINUTES_MILLIS : FIVE_MINUTES_MILLIS;
    }
}
