package domain;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

public class TimeControlTests {
    @Test
    public void TC01UntimedIsNotTimed() {
        assertFalse(TimeControl.UNTIMED.isTimed());
    }
}
