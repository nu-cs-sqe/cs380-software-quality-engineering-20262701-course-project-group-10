package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;


public class ClockTextTests {
    private static final long NO_TIME = 0;
    private static final long ONE_MILLI = 1;
    private static final long ONE_SECOND = 1000;
    private static final long NINE_SECONDS = 9000;
    private static final long TEN_SECONDS = 10000;
    private static final long ONE_MINUTE = 60000;
    private static final long TEN_MINUTES = 600000;
    private static final long FIFTEEN_MINUTES = 900000;
    private static final long ONE_HOUR = 3600000;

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

    @Test
    public void CT03JustBelowOneSecondRoundsUp() {
        assertText("0:01", ONE_SECOND - ONE_MILLI);
    }

    @Test
    public void CT04ExactlyOneSecondIsNotRounded() {
        assertText("0:01", ONE_SECOND);
    }

    @Test
    public void CT05JustPastOneSecondRoundsUpToTwo() {
        assertText("0:02", ONE_SECOND + ONE_MILLI);
    }

    @Test
    public void CT06NineSecondsHasALeadingZero() {
        assertText("0:09", NINE_SECONDS);
    }

    @Test
    public void CT07TenSecondsHasTwoDigits() {
        assertText("0:10", TEN_SECONDS);
    }

    @Test
    public void CT08LastWholeSecondBelowOneMinute() {
        assertText("0:59", ONE_MINUTE - ONE_SECOND);
    }

    @Test
    public void CT09RoundingUpCarriesIntoTheMinute() {
        assertText("1:00", ONE_MINUTE - ONE_SECOND + ONE_MILLI);
    }

    @Test
    public void CT10ExactlyOneMinute() {
        assertText("1:00", ONE_MINUTE);
    }

    @Test
    public void CT11JustPastOneMinuteRoundsUp() {
        assertText("1:01", ONE_MINUTE + ONE_MILLI);
    }

    @Test
    public void CT12LastWholeSecondBelowTenMinutes() {
        assertText("9:59", TEN_MINUTES - ONE_SECOND);
    }

    @Test
    public void CT13RoundingUpGivesTwoDigitMinutes() {
        assertText("10:00", TEN_MINUTES - ONE_SECOND + ONE_MILLI);
    }

    @Test
    public void CT14LongestTimeControl() {
        assertText("15:00", FIFTEEN_MINUTES);
    }

    @Test
    public void CT15OneHourHasNoHoursField() {
        assertText("60:00", ONE_HOUR);
    }

    @Test
    public void CT16JustBelowZeroShowsZero() {
        assertText("0:00", -ONE_MILLI);
    }

    @Test
    public void CT17SmallestValueShowsZero() {
        assertText("0:00", Long.MIN_VALUE);
    }

    @Test
    public void CT18LargestValueDoesNotOverflow() {
        assertText("153722867280912:56", Long.MAX_VALUE);
    }
}
