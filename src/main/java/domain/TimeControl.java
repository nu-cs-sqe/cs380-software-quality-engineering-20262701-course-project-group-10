package domain;

/** The time each player gets for the whole game, chosen before it starts. */
public enum TimeControl {
    UNTIMED,
    FIVE_MINUTES,
    TEN_MINUTES,
    FIFTEEN_MINUTES;

    public boolean isTimed() {
        return this != UNTIMED;
    }
}
