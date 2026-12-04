package domain;

import java.util.Objects;
import java.util.Optional;
import java.util.function.LongSupplier;

/** Each player's remaining time, read from a time source the caller supplies. */
public class ChessClock {
    private TimeControl control = TimeControl.UNTIMED;

    public ChessClock(LongSupplier nowMillis) {
        Objects.requireNonNull(nowMillis, "nowMillis");
    }

    public void reset(TimeControl control) {
        this.control = Objects.requireNonNull(control, "control");
    }

    public TimeControl getTimeControl() {
        return control;
    }

    public Optional<Color> getRunning() {
        return Optional.empty();
    }

    public long getRemainingMillis(Color player) {
        return control.isTimed() ? control.getStartingMillis() : 0;
    }

    public boolean hasRunOut(Color player) {
        return false;
    }
}
