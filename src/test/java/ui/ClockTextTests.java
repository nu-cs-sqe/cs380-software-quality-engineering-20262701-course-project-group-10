package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;


public class ClockTextTests {
    private static final long NO_TIME = 0;
    private static final long ONE_MILLI = 1;

    private void assertText(String expected, long millis) {
        assertEquals(expected, new ClockText().format(millis));
    }

    @Test
    public void CT01NoTimeLeftShowsZero() {
        assertText("0:00", NO_TIME);
    }

    @Test
    public void CT02OneMillisecondRoundsUpToOneSecond() {
        assertText("0:01", ONE_MILLI);
    }
}
