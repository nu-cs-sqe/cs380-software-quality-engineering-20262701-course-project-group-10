package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

public class ChessClockTests {
    private static final long NO_TIME = 0;
    private static final long FIVE_MINUTES = 300000;
    private static final long TEN_MINUTES = 600000;
    private static final long FIFTEEN_MINUTES = 900000;
    private static final long ONE_SECOND = 1000;
    private static final long TWO_SECONDS = 2000;
    private static final long FIVE_SECONDS = 5000;
    private static final long ONE_MILLI = 1;

    // The fake time source: tests move it forward by hand instead of waiting.
    private long now;

    private ChessClock newClock() {
        return new ChessClock(() -> now);
    }

    private ChessClock fiveMinuteClock() {
        ChessClock clock = newClock();
        clock.reset(TimeControl.FIVE_MINUTES);
        return clock;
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

    @Test
    public void CK03ResetGivesBothPlayersTheStartingTime() {
        ChessClock clock = newClock();

        clock.reset(TimeControl.FIVE_MINUTES);

        assertSame(TimeControl.FIVE_MINUTES, clock.getTimeControl());
        assertTrue(clock.getRunning().isEmpty());
        for (Color player : Color.values()) {
            assertEquals(FIVE_MINUTES, clock.getRemainingMillis(player));
            assertFalse(clock.hasRunOut(player));
        }
    }

    @Test
    public void CK04EachResetReplacesTheTimeControl() {
        ChessClock clock = newClock();

        clock.reset(TimeControl.TEN_MINUTES);
        assertSame(TimeControl.TEN_MINUTES, clock.getTimeControl());
        for (Color player : Color.values()) {
            assertEquals(TEN_MINUTES, clock.getRemainingMillis(player));
        }

        clock.reset(TimeControl.FIFTEEN_MINUTES);
        assertSame(TimeControl.FIFTEEN_MINUTES, clock.getTimeControl());
        for (Color player : Color.values()) {
            assertEquals(FIFTEEN_MINUTES, clock.getRemainingMillis(player));
        }
    }

    @Test
    public void CK05NullTimeControlIsRejected() {
        ChessClock clock = newClock();

        assertThrows(NullPointerException.class, () -> clock.reset(null));
    }

    @Test
    public void CK06RunningClockCountsDown() {
        ChessClock clock = fiveMinuteClock();

        clock.start(Color.WHITE);
        now += ONE_SECOND;

        assertEquals(FIVE_MINUTES - ONE_SECOND, clock.getRemainingMillis(Color.WHITE));
        assertEquals(FIVE_MINUTES, clock.getRemainingMillis(Color.BLACK));
        assertEquals(Optional.of(Color.WHITE), clock.getRunning());
    }

    @Test
    public void CK07SwitchingSidesKeepsTheTimeAlreadyUsed() {
        ChessClock clock = fiveMinuteClock();

        clock.start(Color.WHITE);
        now += ONE_SECOND;
        clock.start(Color.BLACK);
        now += TWO_SECONDS;

        assertEquals(FIVE_MINUTES - ONE_SECOND, clock.getRemainingMillis(Color.WHITE));
        assertEquals(FIVE_MINUTES - TWO_SECONDS, clock.getRemainingMillis(Color.BLACK));
        assertEquals(Optional.of(Color.BLACK), clock.getRunning());
    }

    @Test
    public void CK08StopFreezesTheTimeUsedSoFar() {
        ChessClock clock = fiveMinuteClock();

        clock.start(Color.WHITE);
        now += ONE_SECOND;
        clock.stop();
        now += FIVE_SECONDS;

        assertEquals(FIVE_MINUTES - ONE_SECOND, clock.getRemainingMillis(Color.WHITE));
        assertTrue(clock.getRunning().isEmpty());
    }

    @Test
    public void CK09StopWithNothingRunningChangesNothing() {
        ChessClock clock = fiveMinuteClock();

        clock.stop();
        now += ONE_SECOND;

        for (Color player : Color.values()) {
            assertEquals(FIVE_MINUTES, clock.getRemainingMillis(player));
        }
        assertTrue(clock.getRunning().isEmpty());
    }

    @Test
    public void CK10RestartingTheRunningSideLosesNoTime() {
        ChessClock clock = fiveMinuteClock();

        clock.start(Color.WHITE);
        now += ONE_SECOND;
        clock.start(Color.WHITE);
        now += ONE_SECOND;

        assertEquals(FIVE_MINUTES - TWO_SECONDS, clock.getRemainingMillis(Color.WHITE));
    }

    @Test
    public void CK11OneMillisecondLeftHasNotRunOut() {
        ChessClock clock = fiveMinuteClock();

        clock.start(Color.WHITE);
        now += FIVE_MINUTES - ONE_MILLI;

        assertEquals(ONE_MILLI, clock.getRemainingMillis(Color.WHITE));
        assertFalse(clock.hasRunOut(Color.WHITE));
    }

    @Test
    public void CK12ExactlyAtTheLimitHasRunOut() {
        ChessClock clock = fiveMinuteClock();

        clock.start(Color.WHITE);
        now += FIVE_MINUTES;

        assertEquals(NO_TIME, clock.getRemainingMillis(Color.WHITE));
        assertTrue(clock.hasRunOut(Color.WHITE));
        assertFalse(clock.hasRunOut(Color.BLACK));
    }

    @Test
    public void CK13PastTheLimitNeverGoesBelowZero() {
        ChessClock clock = fiveMinuteClock();

        clock.start(Color.WHITE);
        now += FIVE_MINUTES + ONE_MILLI;

        assertEquals(NO_TIME, clock.getRemainingMillis(Color.WHITE));
        assertTrue(clock.hasRunOut(Color.WHITE));
    }

    @Test
    public void CK14SwitchingAtTheLastMomentSavesTheMover() {
        ChessClock clock = fiveMinuteClock();

        clock.start(Color.WHITE);
        now += FIVE_MINUTES - ONE_MILLI;
        clock.start(Color.BLACK);
        now += FIVE_MINUTES;

        assertEquals(ONE_MILLI, clock.getRemainingMillis(Color.WHITE));
        assertFalse(clock.hasRunOut(Color.WHITE));
        assertTrue(clock.hasRunOut(Color.BLACK));
    }

    @Test
    public void CK15ResetWhileRunningStopsAndRefillsBothClocks() {
        ChessClock clock = fiveMinuteClock();

        clock.start(Color.WHITE);
        now += ONE_SECOND;
        clock.reset(TimeControl.TEN_MINUTES);

        for (Color player : Color.values()) {
            assertEquals(TEN_MINUTES, clock.getRemainingMillis(player));
        }
        assertTrue(clock.getRunning().isEmpty());
    }

    @Test
    public void CK16UntimedClockRunsButNeverRunsOut() {
        ChessClock clock = newClock();
        clock.reset(TimeControl.UNTIMED);

        clock.start(Color.WHITE);
        now += FIFTEEN_MINUTES;

        assertEquals(NO_TIME, clock.getRemainingMillis(Color.WHITE));
        assertEquals(Optional.of(Color.WHITE), clock.getRunning());
        for (Color player : Color.values()) {
            assertFalse(clock.hasRunOut(player));
        }
    }

    @Test
    public void CK17TimeSourceGoingBackwardsGivesNoExtraTime() {
        ChessClock clock = fiveMinuteClock();

        clock.start(Color.WHITE);
        now -= ONE_SECOND;

        assertEquals(FIVE_MINUTES, clock.getRemainingMillis(Color.WHITE));
    }

    @Test
    public void CK18NullPlayerIsRejected() {
        ChessClock clock = fiveMinuteClock();

        assertThrows(NullPointerException.class, () -> clock.start(null));
        assertThrows(NullPointerException.class, () -> clock.getRemainingMillis(null));
        assertThrows(NullPointerException.class, () -> clock.hasRunOut(null));
    }
}
