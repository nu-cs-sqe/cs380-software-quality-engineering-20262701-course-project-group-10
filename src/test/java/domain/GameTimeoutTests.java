package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;

public class GameTimeoutTests {
    private static final long FIVE_MINUTES = 300000;
    private static final long ONE_MILLI = 1;
    private static final long FIFTEEN_MINUTES = 900000;
    private static final long NO_TIME = 0;
    private static final long ONE_SECOND = 1000;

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

    @Test
    public void TO04PastTheLimitEndsTheGameOnTime() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");
        now += FIVE_MINUTES + ONE_MILLI;

        game.checkTime();

        assertSame(GameStatus.TIMEOUT, game.getStatus());
        assertEquals(Optional.of(Color.WHITE), game.getWinner());
    }

    @Test
    public void TO05WhiteRunningOutMakesBlackTheWinner() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");
        move("e7", "e5");
        now += FIVE_MINUTES;

        game.checkTime();

        assertSame(GameStatus.TIMEOUT, game.getStatus());
        assertEquals(Optional.of(Color.BLACK), game.getWinner());
    }

    @Test
    public void TO06NoTimeOutBeforeTheFirstMove() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        now += FIVE_MINUTES;

        game.checkTime();

        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
    }

    @Test
    public void TO07UntimedGameNeverTimesOut() {
        game.startNewGame(TimeControl.UNTIMED);
        move("e2", "e4");
        now += FIFTEEN_MINUTES;

        game.checkTime();

        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
    }

    @Test
    public void TO08FinishedGameKeepsItsResult() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");
        game.resign(Color.BLACK);
        now += FIVE_MINUTES;

        game.checkTime();

        assertSame(GameStatus.RESIGNED, game.getStatus());
        assertEquals(Optional.of(Color.WHITE), game.getWinner());
    }

    @Test
    public void TO09TimeOutStopsTheClocks() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");
        now += FIVE_MINUTES;

        game.checkTime();

        assertTrue(clock.getRunning().isEmpty());
        assertEquals(NO_TIME, game.getRemainingMillis(Color.BLACK));
        assertEquals(FIVE_MINUTES, game.getRemainingMillis(Color.WHITE));
    }

    @Test
    public void TO10MoveWithOneMillisecondLeftCounts() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");
        now += FIVE_MINUTES - ONE_MILLI;

        move("e7", "e5");
        now += ONE_SECOND;

        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        assertEquals(ONE_MILLI, game.getRemainingMillis(Color.BLACK));
        assertEquals(FIVE_MINUTES - ONE_SECOND, game.getRemainingMillis(Color.WHITE));
    }

    @Test
    public void TO11MoveAfterRunningOutIsRejected() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");
        now += FIVE_MINUTES;

        IllegalMoveException rejected = assertThrows(IllegalMoveException.class,
                () -> move("e7", "e5"));

        assertSame(MoveError.GAME_OVER, rejected.getError());
        assertSame(GameStatus.TIMEOUT, game.getStatus());
        assertEquals(Optional.of(Color.WHITE), game.getWinner());
        assertSame(PieceType.PAWN, game.getBoard().getPiece(square("e7")).getType());
        assertEquals(1, game.getMoveHistory().size());
    }

    @Test
    public void TO12PromotionAfterRunningOutIsRejected() {
        setUpTimedBoard("WHITE KING e1", "WHITE PAWN a7", "BLACK KING e8", "BLACK ROOK h8");
        move("e1", "d1");
        move("e8", "f8");
        now += FIVE_MINUTES;

        IllegalMoveException rejected = assertThrows(IllegalMoveException.class,
                () -> game.makeMove(square("a7"), square("a8"), PieceType.QUEEN));

        assertSame(MoveError.GAME_OVER, rejected.getError());
        assertSame(GameStatus.TIMEOUT, game.getStatus());
        assertEquals(Optional.of(Color.BLACK), game.getWinner());
        assertSame(PieceType.PAWN, game.getBoard().getPiece(square("a7")).getType());
    }

    @Test
    public void TO13ResigningAfterRunningOutIsRejected() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");
        now += FIVE_MINUTES;

        IllegalMoveException rejected = assertThrows(IllegalMoveException.class,
                () -> game.resign(Color.BLACK));

        assertSame(MoveError.GAME_OVER, rejected.getError());
        assertSame(GameStatus.TIMEOUT, game.getStatus());
        assertEquals(Optional.of(Color.WHITE), game.getWinner());
    }

    @Test
    public void TO14AgreeingADrawAfterRunningOutIsRejected() {
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");
        now += FIVE_MINUTES;

        IllegalMoveException rejected = assertThrows(IllegalMoveException.class,
                game::agreeDraw);

        assertSame(MoveError.GAME_OVER, rejected.getError());
        assertSame(GameStatus.TIMEOUT, game.getStatus());
        assertEquals(Optional.of(Color.WHITE), game.getWinner());
    }

    @Test
    public void TO15WinnerWithOnlyAKingMakesTheTimeOutADraw() {
        setUpTimedBoard("WHITE KING e1", "WHITE QUEEN d1", "BLACK KING e8");
        move("d1", "d2");
        move("e8", "f8");
        now += FIVE_MINUTES;

        game.checkTime();

        assertSame(GameStatus.INSUFFICIENT_MATERIAL, game.getStatus());
        assertTrue(game.getWinner().isEmpty());
        assertTrue(game.isGameOver());
    }

    @Test
    public void TO16LosersLoneKingDoesNotMatter() {
        setUpTimedBoard("WHITE KING e1", "WHITE QUEEN d1", "BLACK KING e8");
        move("d1", "d2");
        now += FIVE_MINUTES;

        game.checkTime();

        assertSame(GameStatus.TIMEOUT, game.getStatus());
        assertEquals(Optional.of(Color.WHITE), game.getWinner());
    }

    @Test
    public void TO17InsufficientMaterialMakesTheTimeOutADraw() {
        DrawRules rules = EasyMock.createMock(DrawRules.class);
        // False after e2-e4, true when the time runs out.
        EasyMock.expect(rules.isInsufficientMaterial(EasyMock.anyObject()))
                .andReturn(false).andReturn(true);
        EasyMock.expect(rules.isThreefoldRepetition(EasyMock.anyObject())).andStubReturn(false);
        EasyMock.expect(rules.isFiftyMoveDraw(EasyMock.anyObject())).andStubReturn(false);
        EasyMock.expect(rules.hasOnlyKing(EasyMock.anyObject(), EasyMock.anyObject()))
                .andStubReturn(false);
        EasyMock.replay(rules);
        game = new Game(new Board(), clock, rules);
        game.startNewGame(TimeControl.FIVE_MINUTES);
        move("e2", "e4");
        now += FIVE_MINUTES;

        game.checkTime();

        assertSame(GameStatus.INSUFFICIENT_MATERIAL, game.getStatus());
        assertTrue(game.getWinner().isEmpty());
        EasyMock.verify(rules);
    }
}
