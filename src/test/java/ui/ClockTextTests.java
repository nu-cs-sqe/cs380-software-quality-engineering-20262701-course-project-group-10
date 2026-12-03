package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;


public class ClockTextTests {
    private static final long NO_TIME = 0;

    private void assertText(String expected, long millis) {
        assertEquals(expected, new ClockText().format(millis));
    }

    @Test
    public void CT01NoTimeLeftShowsZero() {
        assertText("0:00", NO_TIME);
    }
}
