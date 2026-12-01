package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;

public class GameDrawRuleTests {
    private static final int FILE_E = 4;
    private static final int RANK_2 = 1;
    private static final int RANK_4 = 3;
    private static final Position E2 = new Position(FILE_E, RANK_2);
    private static final Position E4 = new Position(FILE_E, RANK_4);

    // DR01: when the rules report a fifty-move draw, the game ends as one.
    @Test
    public void DR01FiftyMoveRuleEndsTheGame() {
        Game game = gameWithRules(false, true);

        game.makeMove(E2, E4);

        assertDraw(game, GameStatus.FIFTY_MOVE_RULE);
    }

    // DR02: when the rules report a threefold repetition, the game ends as one.
    @Test
    public void DR02ThreefoldRepetitionEndsTheGame() {
        Game game = gameWithRules(true, false);

        game.makeMove(E2, E4);

        assertDraw(game, GameStatus.THREEFOLD_REPETITION);
    }

    // A started game whose DrawRules always give these answers.
    private Game gameWithRules(boolean threefold, boolean fiftyMove) {
        DrawRules rules = EasyMock.createMock(DrawRules.class);
        EasyMock.expect(rules.isThreefoldRepetition(EasyMock.anyObject()))
                .andReturn(threefold).anyTimes();
        EasyMock.expect(rules.isFiftyMoveDraw(EasyMock.anyObject()))
                .andReturn(fiftyMove).anyTimes();
        EasyMock.replay(rules);
        Game game = new Game(new Board(), rules);
        game.startNewGame();
        return game;
    }

    private void assertDraw(Game game, GameStatus expected) {
        assertSame(expected, game.getStatus());
        assertEquals(Optional.empty(), game.getWinner());
        assertTrue(game.isGameOver());
    }
}
