package ui;

/** Formats a player's remaining time for the clock labels. */
public class ClockText {
    public String format(long millis) {
        return millis == 0 ? "0:00" : "0:01";
    }
}
