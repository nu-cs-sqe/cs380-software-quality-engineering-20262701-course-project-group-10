package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

public class GameClockTests {
    private static final long FIVE_MINUTES = 300000;

    // The fake time source: tests move it forward by hand instead of waiting.
    private long now;
    private final Game game = new Game(new Board(), new ChessClock(() -> now));

    @Test
    public void GK01NewTimedGameGivesBothPlayersFullTime() {
        game.startNewGame(TimeControl.FIVE_MINUTES);

        assertSame(TimeControl.FIVE_MINUTES, game.getTimeControl());
        for (Color player : Color.values()) {
            assertEquals(FIVE_MINUTES, game.getRemainingMillis(player));
        }
    }
}
