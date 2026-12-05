package domain;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.LongSupplier;

/** Each player's remaining time, read from a time source the caller supplies. */
public class ChessClock {
    private final LongSupplier nowMillis;
    private final Map<Color, Long> totals = new EnumMap<>(Color.class);
    private TimeControl control = TimeControl.UNTIMED;
    private Color running;
    private long runningSince;

    public ChessClock(LongSupplier nowMillis) {
        this.nowMillis = Objects.requireNonNull(nowMillis, "nowMillis");
        fillTotals();
    }

    public void reset(TimeControl control) {
        this.control = Objects.requireNonNull(control, "control");
        running = null;
        fillTotals();
    }

    public void start(Color player) {
        Objects.requireNonNull(player, "player");
        saveRunningTime();
        running = player;
        runningSince = nowMillis.getAsLong();
    }

    public void stop() {
        saveRunningTime();
        running = null;
    }

    public TimeControl getTimeControl() {
        return control;
    }

    public Optional<Color> getRunning() {
        return Optional.ofNullable(running);
    }

    public long getRemainingMillis(Color player) {
        long total = totals.get(Objects.requireNonNull(player, "player"));
        if (player == running) {
            // A clock set back by the computer counts as no time passing.
            long elapsed = Math.max(0, nowMillis.getAsLong() - runningSince);
            return Math.max(0, total - elapsed);
        }
        return total;
    }

    public boolean hasRunOut(Color player) {
        Objects.requireNonNull(player, "player");
        return control.isTimed() && getRemainingMillis(player) == 0;
    }

    // Takes the running player's time so far off their total, before the clock changes.
    private void saveRunningTime() {
        if (running != null) {
            totals.put(running, getRemainingMillis(running));
        }
    }

    private void fillTotals() {
        long starting = control.isTimed() ? control.getStartingMillis() : 0;
        for (Color player : Color.values()) {
            totals.put(player, starting);
        }
    }
}
