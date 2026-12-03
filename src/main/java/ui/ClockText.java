package ui;

/** Formats a player's remaining time for the clock labels. */
public class ClockText {
    private static final long MILLIS_PER_SECOND = 1000;

    public String format(long millis) {
        long seconds = (millis + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND;
        return "0:0" + seconds;
    }
}
