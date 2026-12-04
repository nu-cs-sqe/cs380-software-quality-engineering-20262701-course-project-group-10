package domain;

import java.util.Objects;
import java.util.Optional;
import java.util.function.LongSupplier;

/** Each player's remaining time, read from a time source the caller supplies. */
public class ChessClock {
    public ChessClock(LongSupplier nowMillis) {
        Objects.requireNonNull(nowMillis, "nowMillis");
    }

    public TimeControl getTimeControl() {
        return TimeControl.UNTIMED;
    }

    public Optional<Color> getRunning() {
        return Optional.empty();
    }

    public long getRemainingMillis(Color player) {
        return 0;
    }

    public boolean hasRunOut(Color player) {
        return false;
    }
}
