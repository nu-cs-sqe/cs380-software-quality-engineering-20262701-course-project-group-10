package ui;

import java.util.Locale;

/** Formats a player's remaining time for the clock labels. */
public class ClockText {
    private static final long MILLIS_PER_SECOND = 1000;

    public String format(long millis) {
        long seconds = (millis + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND;
        return String.format(Locale.ROOT, "0:%02d", seconds);
    }
}
