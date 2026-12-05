package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import domain.Piece;
import domain.PieceType;
import domain.Position;
import domain.TimeControl;
import java.util.Optional;
import org.junit.jupiter.api.Test;

public class ChessClockIntegrationTests {
    private static final TimeControl CONTROL = TimeControl.FIVE_MINUTES;
    private static final long STARTING_TIME = CONTROL.getStartingMillis();
    private static final long SECOND = 1000;

    private long now;
    private final Board board = new Board();
    private final ChessClock clock = new ChessClock(() -> now);
    private final Game game = new Game(board, clock);

    // CTI01: no clock runs before the first move, and each accepted move switches it.
    @Test
    public void CTI01AcceptedMovesStartAndSwitchClocks() {
        game.startNewGame(CONTROL);
        now += STARTING_TIME;
        game.checkTime();
        assertTrue(clock.getRunning().isEmpty());
        assertTime(STARTING_TIME, STARTING_TIME);
        assertFalse(game.isGameOver());

        move("e2", "e4");
        now += SECOND;
        assertEquals(Optional.of(Color.BLACK), clock.getRunning());
        assertTime(STARTING_TIME, STARTING_TIME - SECOND);

        move("e7", "e5");
        now += 2 * SECOND;
        assertEquals(Optional.of(Color.WHITE), clock.getRunning());
        assertTime(STARTING_TIME - 2 * SECOND, STARTING_TIME - SECOND);
    }

    // CTI02: rejecting a move leaves the same player's clock running.
    @Test
    public void CTI02RejectedMoveDoesNotSwitchClocks() {
        game.startNewGame(CONTROL);
        move("e2", "e4");
        now += SECOND;

        assertThrows(IllegalMoveException.class, () -> move("e7", "e4"));

        now += SECOND;
        assertSame(Color.BLACK, game.getCurrentPlayer());
        assertEquals(Optional.of(Color.BLACK), clock.getRunning());
        assertTime(STARTING_TIME, STARTING_TIME - 2 * SECOND);
    }

    // CTI03: checking for promotion without choosing a piece leaves the clock alone.
    @Test
    public void CTI03CancelledPromotionKeepsTheClockRunning() {
        startWithEmptyBoard();
        place(Color.WHITE, PieceType.KING, "e1");
        place(Color.WHITE, PieceType.PAWN, "a7");
        place(Color.BLACK, PieceType.KING, "e8");
        move("e1", "d1");
        move("e8", "f8");

        assertTrue(game.requiresPromotion(square("a7"), square("a8")));

        now += SECOND;
        assertSame(Color.WHITE, game.getCurrentPlayer());
        assertEquals(Optional.of(Color.WHITE), clock.getRunning());
        assertTime(STARTING_TIME - SECOND, STARTING_TIME);
    }

    // CTI04: one millisecond is playable; zero ends the game and rejects the next move.
    @Test
    public void CTI04TimeoutAtZeroEndsTheGame() {
        game.startNewGame(CONTROL);
        move("e2", "e4");
        now += STARTING_TIME - 1;
        game.checkTime();
        assertFalse(game.isGameOver());
        assertTime(STARTING_TIME, 1);

        now++;
        game.checkTime();

        assertSame(GameStatus.TIMEOUT, game.getStatus());
        assertEquals(Optional.of(Color.WHITE), game.getWinner());
        assertTrue(clock.getRunning().isEmpty());
        assertTime(STARTING_TIME, 0);
        IllegalMoveException rejected =
                assertThrows(IllegalMoveException.class, () -> move("e7", "e5"));
        assertSame(MoveError.GAME_OVER, rejected.getError());
    }

    // CTI05: a checkmating move stops the clock without starting the next turn.
    @Test
    public void CTI05CheckmateStopsClocks() {
        game.startNewGame(CONTROL);
        move("f2", "f3");
        move("e7", "e5");
        move("g2", "g4");
        now += SECOND;
        move("d8", "h4");

        assertTime(STARTING_TIME, STARTING_TIME - SECOND);
        assertClocksStopped(GameStatus.CHECKMATE);
    }

    // CTI06: a stalemating move stops the clock without starting the next turn.
    @Test
    public void CTI06StalemateStopsClocks() {
        startWithEmptyBoard();
        place(Color.WHITE, PieceType.KING, "c6");
        place(Color.WHITE, PieceType.QUEEN, "b4");
        place(Color.BLACK, PieceType.KING, "a7");
        move("b4", "b5");
        move("a7", "a8");
        now += SECOND;
        move("b5", "b6");

        assertTime(STARTING_TIME - SECOND, STARTING_TIME);
        assertClocksStopped(GameStatus.STALEMATE);
    }

    // CTI07: resigning freezes the clock after charging the elapsed time.
    @Test
    public void CTI07ResignationStopsClocks() {
        game.startNewGame(CONTROL);
        move("e2", "e4");
        now += SECOND;
        game.resign(Color.BLACK);

        assertTime(STARTING_TIME, STARTING_TIME - SECOND);
        assertClocksStopped(GameStatus.RESIGNED);
    }

    // CTI08: an agreed draw freezes the clock after charging the elapsed time.
    @Test
    public void CTI08AgreedDrawStopsClocks() {
        game.startNewGame(CONTROL);
        move("e2", "e4");
        now += SECOND;
        game.agreeDraw();

        assertTime(STARTING_TIME, STARTING_TIME - SECOND);
        assertClocksStopped(GameStatus.DRAW_AGREED);
    }

    // CTI09: starting over refills both clocks and leaves them paused.
    @Test
    public void CTI09NewGameRestoresFullPausedClocks() {
        game.startNewGame(CONTROL);
        move("e2", "e4");
        now += STARTING_TIME;
        game.checkTime();
        assertSame(GameStatus.TIMEOUT, game.getStatus());

        game.startNewGame();
        now += STARTING_TIME;
        game.checkTime();

        assertSame(CONTROL, game.getTimeControl());
        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        assertTrue(game.getWinner().isEmpty());
        assertTrue(clock.getRunning().isEmpty());
        assertTime(STARTING_TIME, STARTING_TIME);
    }

    // CTI10: elapsed time cannot end an untimed game.
    @Test
    public void CTI10UntimedGamesKeepPlaying() {
        game.startNewGame(TimeControl.UNTIMED);
        move("e2", "e4");
        now += STARTING_TIME;

        game.checkTime();
        move("e7", "e5");

        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        assertSame(Color.WHITE, game.getCurrentPlayer());
        assertTime(0, 0);
    }

    private void assertClocksStopped(GameStatus expected) {
        final long white = game.getRemainingMillis(Color.WHITE);
        final long black = game.getRemainingMillis(Color.BLACK);
        assertTrue(clock.getRunning().isEmpty());
        now += STARTING_TIME;
        game.checkTime();

        assertSame(expected, game.getStatus());
        assertTime(white, black);
    }

    private void assertTime(long white, long black) {
        assertEquals(white, game.getRemainingMillis(Color.WHITE));
        assertEquals(black, game.getRemainingMillis(Color.BLACK));
    }

    private void startWithEmptyBoard() {
        game.startNewGame(CONTROL);
        board.copyFrom(new Board());
    }

    private void move(String from, String to) {
        game.makeMove(square(from), square(to));
    }

    private void place(Color color, PieceType type, String name) {
        board.placePiece(new Piece(type, color), square(name));
    }

    private Position square(String name) {
        return new Position(name.charAt(0) - 'a', name.charAt(1) - '1');
    }
}
