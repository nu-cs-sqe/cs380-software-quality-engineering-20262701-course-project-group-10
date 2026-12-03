package ui;

import java.util.Locale;

/** Formats a player's remaining time for the clock labels. */
public class ClockText {
    private static final long MILLIS_PER_SECOND = 1000;
    private static final long SECONDS_PER_MINUTE = 60;

    public String format(long millis) {
        long left = Math.max(0, millis);
        long seconds = left / MILLIS_PER_SECOND;
        if (left % MILLIS_PER_SECOND != 0) {
            seconds++;
        }
        return String.format(Locale.ROOT, "%d:%02d",
                seconds / SECONDS_PER_MINUTE, seconds % SECONDS_PER_MINUTE);
    }
}
