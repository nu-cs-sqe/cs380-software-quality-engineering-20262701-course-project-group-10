package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class GameClockTests {
    private static final long FIVE_MINUTES = 300000;
    private static final long TEN_MINUTES = 600000;
    private static final long NO_TIME = 0;
    private static final long ONE_SECOND = 1000;
    private static final long TWO_SECONDS = 2000;

    // The fake time source: tests move it forward by hand instead of waiting.
    private long now;
    private final ChessClock clock = new ChessClock(() -> now);
    private Game game = new Game(new Board(), clock);

    private Position square(String name) {
        return new Position(name.charAt(0) - 'a', name.charAt(1) - '1');
    }

    private void move(String from, String to) {
        game.makeMove(square(from), square(to));
    }

    // Each piece is "COLOR TYPE square", e.g. "WHITE KING e1".
    private void setUpTimedBoard(String... pieces) {
        Board board = new Board();
        for (String piece : pieces) {
            String[] parts = piece.split(" ");
            board.placePiece(new Piece(PieceType.valueOf(parts[1]), Color.valueOf(parts[0])),
                    square(parts[2]));
        }
        clock.reset(TimeControl.FIVE_MINUTES);
        game = new Game(board, clock);
    }

    // After the game ends, time passing changes neither clock.
    private void assertClocksStopped() {
        long white = game.getRemainingMillis(Color.WHITE);
        long black = game.getRemainingMillis(Color.BLACK);
        now += ONE_SECOND;
        assertEquals(white, game.getRemainingMillis(Color.WHITE));
        assertEquals(black, game.getRemainingMillis(Color.BLACK));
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

    @Test
    public void GK04EachReplySwitchesTheClocks() {
        game.startNewGame(TimeControl.FIVE_MINUTES);

        move("e2", "e4");
        now += ONE_SECOND;
        move("e7", "e5");
        now += TWO_SECONDS;

        assertEquals(FIVE_MINUTES - TWO_SECONDS, game.getRemainingMillis(Color.WHITE));
        assertEquals(FIVE_MINUTES - ONE_SECOND, game.getRemainingMillis(Color.BLACK));
    }

    @Test
    public void GK05RejectedMoveDoesNotSwitchTheClocks() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");

        assertThrows(IllegalMoveException.class, () -> move("e7", "e4"));
        now += ONE_SECOND;

        assertEquals(FIVE_MINUTES, game.getRemainingMillis(Color.WHITE));
        assertEquals(FIVE_MINUTES - ONE_SECOND, game.getRemainingMillis(Color.BLACK));
    }

    @Test
    public void GK06MissingPromotionChoiceDoesNotSwitchTheClocks() {
        setUpTimedBoard("WHITE KING e1", "WHITE PAWN a7", "BLACK KING e8");
        move("e1", "d1");
        move("e8", "f8");

        IllegalMoveException rejected = assertThrows(IllegalMoveException.class,
                () -> move("a7", "a8"));
        assertSame(MoveError.PROMOTION_REQUIRED, rejected.getError());
        game.requiresPromotion(square("a7"), square("a8"));
        now += ONE_SECOND;

        assertEquals(FIVE_MINUTES - ONE_SECOND, game.getRemainingMillis(Color.WHITE));
        assertEquals(FIVE_MINUTES, game.getRemainingMillis(Color.BLACK));
    }

    @Test
    public void GK07CheckmateStopsTheClocks() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("f2", "f3");
        move("e7", "e5");
        move("g2", "g4");
        move("d8", "h4");
        assertSame(GameStatus.CHECKMATE, game.getStatus());

        assertClocksStopped();
    }

    @Test
    public void GK08StalemateStopsTheClocks() {
        setUpTimedBoard("WHITE KING c6", "WHITE QUEEN b5", "BLACK KING a8");
        move("b5", "b6");
        assertSame(GameStatus.STALEMATE, game.getStatus());

        assertClocksStopped();
    }

    @Test
    public void GK09ResignationStopsTheClocks() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");

        game.resign(Color.BLACK);

        assertClocksStopped();
    }

    @Test
    public void GK10AgreedDrawStopsTheClocks() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");

        game.agreeDraw();

        assertClocksStopped();
    }

    @Test
    public void GK11ThreefoldRepetitionStopsTheClocks() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        for (int shuffle = 0; shuffle < 2; shuffle++) {
            move("g1", "f3");
            move("g8", "f6");
            move("f3", "g1");
            move("f6", "g8");
        }
        assertSame(GameStatus.THREEFOLD_REPETITION, game.getStatus());

        assertClocksStopped();
    }

    @Test
    public void GK12NewGameKeepsTheTimeControlAndRefillsTheClocks() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");
        now += ONE_SECOND;

        game.startNewGame();
        now += ONE_SECOND;

        assertSame(TimeControl.FIVE_MINUTES, game.getTimeControl());
        for (Color player : Color.values()) {
            assertEquals(FIVE_MINUTES, game.getRemainingMillis(player));
        }
    }

    @Test
    public void GK13NewGameWithAnotherControlUsesIt() {
        game.startNewGame(TimeControl.FIVE_MINUTES);

        game.startNewGame(TimeControl.TEN_MINUTES);

        assertSame(TimeControl.TEN_MINUTES, game.getTimeControl());
        for (Color player : Color.values()) {
            assertEquals(TEN_MINUTES, game.getRemainingMillis(player));
        }
    }

    @Test
    public void GK14GameWithoutAClockIsUntimed() {
        Game untimed = new Game(new Board());

        assertSame(TimeControl.UNTIMED, untimed.getTimeControl());
        for (Color player : Color.values()) {
            assertEquals(NO_TIME, untimed.getRemainingMillis(player));
        }
    }

    @Test
    public void GK15NullInputsAreRejected() {
        assertThrows(NullPointerException.class, () -> new Game(new Board(), (ChessClock) null));
        assertThrows(NullPointerException.class, () -> game.startNewGame(null));
        assertThrows(NullPointerException.class, () -> game.getRemainingMillis(null));
    }
}
