package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;

public class GameDrawRuleTests {
    private static final int FILE_D = 3;
    private static final int FILE_E = 4;
    private static final int FILE_F = 5;
    private static final int FILE_G = 6;
    private static final int FILE_H = 7;
    private static final int RANK_2 = 1;
    private static final int RANK_3 = 2;
    private static final int RANK_4 = 3;
    private static final int RANK_5 = 4;
    private static final int RANK_7 = 6;
    private static final int RANK_8 = 7;
    // Fool's Mate has three moves before the mating one.
    private static final int MOVES_BEFORE_MATE = 3;
    private static final Position E2 = new Position(FILE_E, RANK_2);
    private static final Position E4 = new Position(FILE_E, RANK_4);
    private static final Position E5 = new Position(FILE_E, RANK_5);
    private static final Position E7 = new Position(FILE_E, RANK_7);
    private static final Position F2 = new Position(FILE_F, RANK_2);
    private static final Position F3 = new Position(FILE_F, RANK_3);
    private static final Position G2 = new Position(FILE_G, RANK_2);
    private static final Position G4 = new Position(FILE_G, RANK_4);
    private static final Position D8 = new Position(FILE_D, RANK_8);
    private static final Position H4 = new Position(FILE_H, RANK_4);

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

    // DR03: when neither rule reports a draw, the game goes on.
    @Test
    public void DR03NoDrawRuleKeepsTheGameGoing() {
        Game game = gameWithRules(false, false);

        game.makeMove(E2, E4);

        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
    }

    // DR04: checkmate is decided before the draw rules, even if they would report a draw.
    @Test
    public void DR04CheckmateIsDecidedBeforeDrawRules() {
        DrawRules rules = EasyMock.createMock(DrawRules.class);
        // No draw for the first three moves, then a draw from every rule if asked.
        EasyMock.expect(rules.isThreefoldRepetition(EasyMock.anyObject()))
                .andReturn(false).times(MOVES_BEFORE_MATE).andReturn(true).anyTimes();
        EasyMock.expect(rules.isFiftyMoveDraw(EasyMock.anyObject()))
                .andReturn(false).times(MOVES_BEFORE_MATE).andReturn(true).anyTimes();
        EasyMock.replay(rules);
        Game game = new Game(new Board(), rules);
        game.startNewGame();

        game.makeMove(F2, F3);
        game.makeMove(E7, E5);
        game.makeMove(G2, G4);
        game.makeMove(D8, H4);

        assertSame(GameStatus.CHECKMATE, game.getStatus());
        assertEquals(Optional.of(Color.BLACK), game.getWinner());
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
