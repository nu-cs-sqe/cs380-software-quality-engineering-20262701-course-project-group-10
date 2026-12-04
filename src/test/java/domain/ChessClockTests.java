package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ChessClockTests {
    private static final long NO_TIME = 0;

    // The fake time source: tests move it forward by hand instead of waiting.
    private long now;

    private ChessClock newClock() {
        return new ChessClock(() -> now);
    }

    @Test
    public void CK01NewClockIsUntimedAndStopped() {
        ChessClock clock = newClock();

        assertSame(TimeControl.UNTIMED, clock.getTimeControl());
        assertTrue(clock.getRunning().isEmpty());
        for (Color player : Color.values()) {
            assertEquals(NO_TIME, clock.getRemainingMillis(player));
            assertFalse(clock.hasRunOut(player));
        }
    }

    @Test
    public void CK02NullTimeSourceIsRejected() {
        assertThrows(NullPointerException.class, () -> new ChessClock(null));
    }
}
