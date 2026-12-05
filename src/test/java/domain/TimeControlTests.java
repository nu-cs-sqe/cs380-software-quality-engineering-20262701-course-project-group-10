package domain;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class TimeControlTests {
    private static final long FIVE_MINUTES_MILLIS = 300000;
    private static final long TEN_MINUTES_MILLIS = 600000;
    private static final long FIFTEEN_MINUTES_MILLIS = 900000;

    @Test
    public void TC01UntimedIsNotTimed() {
        assertFalse(TimeControl.UNTIMED.isTimed());
    }

    @Test
    public void TC02EveryOtherControlIsTimed() {
        assertTrue(TimeControl.FIVE_MINUTES.isTimed());
        assertTrue(TimeControl.TEN_MINUTES.isTimed());
        assertTrue(TimeControl.FIFTEEN_MINUTES.isTimed());
    }

    @Test
    public void TC03FiveMinutesStartsAtThreeHundredThousandMillis() {
        assertEquals(FIVE_MINUTES_MILLIS, TimeControl.FIVE_MINUTES.getStartingMillis());
    }

    @Test
    public void TC04TenMinutesStartsAtSixHundredThousandMillis() {
        assertEquals(TEN_MINUTES_MILLIS, TimeControl.TEN_MINUTES.getStartingMillis());
    }

    @Test
    public void TC05FifteenMinutesStartsAtNineHundredThousandMillis() {
        assertEquals(FIFTEEN_MINUTES_MILLIS, TimeControl.FIFTEEN_MINUTES.getStartingMillis());
    }

    @Test
    public void TC06UntimedHasNoStartingTime() {
        assertThrows(IllegalStateException.class, TimeControl.UNTIMED::getStartingMillis);
    }

    @Test
    public void TC07UntimedComesFirstThenShortestToLongest() {
        assertArrayEquals(new TimeControl[] {
                TimeControl.UNTIMED, TimeControl.FIVE_MINUTES,
                TimeControl.TEN_MINUTES, TimeControl.FIFTEEN_MINUTES
        }, TimeControl.values());
    }
}
