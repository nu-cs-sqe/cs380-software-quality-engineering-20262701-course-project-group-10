package domain;

import java.util.Objects;
import java.util.Optional;
import java.util.function.LongSupplier;

/** Each player's remaining time, read from a time source the caller supplies. */
public class ChessClock {
    private final LongSupplier nowMillis;
    private TimeControl control = TimeControl.UNTIMED;
    private Color running;
    private long runningSince;

    public ChessClock(LongSupplier nowMillis) {
        this.nowMillis = Objects.requireNonNull(nowMillis, "nowMillis");
    }

    public void reset(TimeControl control) {
        this.control = Objects.requireNonNull(control, "control");
    }

    public void start(Color player) {
        running = player;
        runningSince = nowMillis.getAsLong();
    }

    public TimeControl getTimeControl() {
        return control;
    }

    public Optional<Color> getRunning() {
        return Optional.ofNullable(running);
    }

    public long getRemainingMillis(Color player) {
        long total = control.isTimed() ? control.getStartingMillis() : 0;
        if (player == running) {
            return total - (nowMillis.getAsLong() - runningSince);
        }
        return total;
    }

    public boolean hasRunOut(Color player) {
        return false;
    }
}
