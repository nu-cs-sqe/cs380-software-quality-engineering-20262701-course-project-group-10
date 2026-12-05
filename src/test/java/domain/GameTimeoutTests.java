package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

public class GameTimeoutTests {
    private static final long FIVE_MINUTES = 300000;
    private static final long ONE_MILLI = 1;

    // The fake time source: tests move it forward by hand instead of waiting.
    private long now;
    private final ChessClock clock = new ChessClock(() -> now);
    private final Game game = new Game(new Board(), clock);

    private Position square(String name) {
        return new Position(name.charAt(0) - 'a', name.charAt(1) - '1');
    }

    private void move(String from, String to) {
        game.makeMove(square(from), square(to));
    }

    @Test
    public void TO02OneMillisecondLeftKeepsTheGameGoing() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");
        now += FIVE_MINUTES - ONE_MILLI;

        game.checkTime();

        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        assertFalse(game.isGameOver());
        assertEquals(ONE_MILLI, game.getRemainingMillis(Color.BLACK));
        assertSame(Color.BLACK, game.getCurrentPlayer());
        assertEquals(1, game.getMoveHistory().size());
    }

    @Test
    public void TO03ExactlyAtTheLimitEndsTheGameOnTime() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");
        now += FIVE_MINUTES;

        game.checkTime();

        assertSame(GameStatus.TIMEOUT, game.getStatus());
        assertEquals(Optional.of(Color.WHITE), game.getWinner());
        assertTrue(game.isGameOver());
    }
}
