package domain;

/** The time each player gets for the whole game, chosen before it starts. */
public enum TimeControl {
    UNTIMED;

    public boolean isTimed() {
        return false;
    }
}
