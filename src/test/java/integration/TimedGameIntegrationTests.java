package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import domain.Board;
import domain.ChessClock;
import domain.Color;
import domain.Game;
import domain.GameStatus;
import domain.IllegalMoveException;
import domain.MoveError;
import domain.PieceType;
import domain.Position;
import domain.TimeControl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import ui.MoveListText;

public class TimedGameIntegrationTests {
    private static final TimeControl CONTROL = TimeControl.FIVE_MINUTES;
    private static final long SECOND = 1000;

    private long now;
    private final Board board = new Board();
    private final ChessClock clock = new ChessClock(() -> now);
    private final Game game = new Game(board, clock);
    private final MoveListText moveListText = new MoveListText();

    // TGI01: a move attempted at zero is rejected without changing the board or history.
    @Test
    public void TGI01TimeoutKeepsOnlyAcceptedMoves() {
        game.startNewGame(CONTROL);
        move("e2", "e4");
        now += SECOND;
        move("e7", "e5");
        now += SECOND;
        move("g1", "f3");
        assertEquals(List.of("1. e4 e5", "2. Nf3"), moveListText.lines(game.getMoveHistory()));

        now += CONTROL.getStartingMillis() - SECOND;
        IllegalMoveException rejected =
                assertThrows(IllegalMoveException.class, () -> move("b8", "c6"));

        assertSame(MoveError.GAME_OVER, rejected.getError());
        assertSame(GameStatus.TIMEOUT, game.getStatus());
        assertEquals(Optional.of(Color.WHITE), game.getWinner());
        assertTrue(clock.getRunning().isEmpty());
        assertEquals(0, game.getRemainingMillis(Color.BLACK));
        assertSame(PieceType.KNIGHT, board.getPiece(square("b8")).getType());
        assertTrue(board.isEmpty(square("c6")));
        assertEquals(List.of("1. e4 e5", "2. Nf3"), moveListText.lines(game.getMoveHistory()));
    }

    private void move(String from, String to) {
        game.makeMove(square(from), square(to));
    }

    private Position square(String name) {
        return new Position(name.charAt(0) - 'a', name.charAt(1) - '1');
    }
}
