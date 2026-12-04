package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

public class GameClockTests {
    private static final long FIVE_MINUTES = 300000;
    private static final long ONE_SECOND = 1000;

    // The fake time source: tests move it forward by hand instead of waiting.
    private long now;
    private final Game game = new Game(new Board(), new ChessClock(() -> now));

    private Position square(String name) {
        return new Position(name.charAt(0) - 'a', name.charAt(1) - '1');
    }

    private void move(String from, String to) {
        game.makeMove(square(from), square(to));
    }

    @Test
    public void GK01NewTimedGameGivesBothPlayersFullTime() {
        game.startNewGame(TimeControl.FIVE_MINUTES);

        assertSame(TimeControl.FIVE_MINUTES, game.getTimeControl());
        for (Color player : Color.values()) {
            assertEquals(FIVE_MINUTES, game.getRemainingMillis(player));
        }
    }

    @Test
    public void GK02NoClockRunsBeforeTheFirstMove() {
        game.startNewGame(TimeControl.FIVE_MINUTES);

        now += ONE_SECOND;

        for (Color player : Color.values()) {
            assertEquals(FIVE_MINUTES, game.getRemainingMillis(player));
        }
    }

    @Test
    public void GK03WhitesFirstMoveStartsBlacksClock() {
        game.startNewGame(TimeControl.FIVE_MINUTES);

        move("e2", "e4");
        now += ONE_SECOND;

        assertEquals(FIVE_MINUTES, game.getRemainingMillis(Color.WHITE));
        assertEquals(FIVE_MINUTES - ONE_SECOND, game.getRemainingMillis(Color.BLACK));
    }
}
