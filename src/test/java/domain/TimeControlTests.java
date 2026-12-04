package domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class TimeControlTests {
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
}
