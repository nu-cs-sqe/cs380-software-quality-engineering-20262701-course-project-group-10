package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;

public class GameInsufficientMaterialTests {
    private Board board;
    private Game game;

    private Position square(String name) {
        return new Position(name.charAt(0) - 'a', name.charAt(1) - '1');
    }

    private void setUp(String... pieces) {
        board = new Board();
        for (String specification : pieces) {
            String[] parts = specification.split(" ");
            board.placePiece(new Piece(PieceType.valueOf(parts[1]), Color.valueOf(parts[0])),
                    square(parts[2]));
        }
        game = new Game(board);
    }

    private void play(String from, String to) {
        game.makeMove(square(from), square(to));
    }

    private void assertMaterialDraw() {
        assertSame(GameStatus.INSUFFICIENT_MATERIAL, game.getStatus());
        assertEquals(Optional.empty(), game.getWinner());
        assertTrue(game.isGameOver());
    }

    @Test
    public void IG02LoneKingsDrawAfterAnAcceptedWhiteMove() {
        setUp("WHITE KING a1", "BLACK KING h8");
        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        play("a1", "a2");
        assertMaterialDraw();
        assertSame(Color.BLACK, game.getCurrentPlayer());
        assertEquals(1, game.getMoveHistory().size());
        assertEquals("Ka2", new NotationFormatter().format(game.getMoveHistory().get(0)));
    }

    @Test
    public void IG02LoneKingsDrawAfterBlackCapturesTheLastRook() {
        setUp("WHITE KING a1", "WHITE ROOK g7", "BLACK KING h8");
        play("a1", "a2");
        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        play("h8", "g7");
        assertMaterialDraw();
        assertSame(Color.WHITE, game.getCurrentPlayer());
        assertEquals(2, game.getMoveHistory().size());
    }

    @Test
    public void IG03EitherPlayerMayOwnTheSingleBishop() {
        setUp("WHITE KING a1", "WHITE BISHOP c1", "BLACK KING h8");
        play("a1", "a2");
        assertMaterialDraw();
        setUp("WHITE KING a1", "BLACK KING h8", "BLACK BISHOP c8");
        play("a1", "a2");
        assertMaterialDraw();
    }

    @Test
    public void IG04EitherPlayerMayOwnTheSingleKnight() {
        setUp("WHITE KING a1", "WHITE KNIGHT b1", "BLACK KING h8");
        play("a1", "a2");
        assertMaterialDraw();
        setUp("WHITE KING a1", "BLACK KING h8", "BLACK KNIGHT b8");
        play("a1", "a2");
        assertMaterialDraw();
    }

    @Test
    public void IG05MatchingBishopSquareColorsDrawAfterTheMove() {
        setUp("WHITE KING a1", "WHITE BISHOP c1", "BLACK KING h8", "BLACK BISHOP f8");
        play("a1", "a2");
        assertMaterialDraw();
        setUp("WHITE KING a1", "WHITE BISHOP b1", "BLACK KING h8", "BLACK BISHOP c8");
        play("a1", "a2");
        assertMaterialDraw();
    }

    @Test
    public void IG06RooksQueensAndPawnsKeepTheGamePlayable() {
        for (String piece : List.of("WHITE ROOK d4", "BLACK ROOK h6", "WHITE QUEEN d3",
                "BLACK QUEEN f4", "WHITE PAWN h2", "BLACK PAWN h7")) {
            setUp("WHITE KING a1", "BLACK KING h8", piece);
            play("a1", "a2");
            assertSame(GameStatus.IN_PROGRESS, game.getStatus());
            assertFalse(game.isGameOver());
        }
    }

    @Test
    public void IG06TwoKnightsAndOppositeColorBishopsAreNotAutomaticDraws() {
        setUp("WHITE KING a1", "WHITE KNIGHT b1", "WHITE KNIGHT g1", "BLACK KING h8");
        play("a1", "a2");
        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        setUp("WHITE KING a1", "WHITE BISHOP c1", "BLACK KING h8", "BLACK BISHOP c8");
        play("a1", "a2");
        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        setUp("WHITE KING a1", "WHITE BISHOP c1", "WHITE KNIGHT g1", "BLACK KING h8");
        play("a1", "a2");
        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
    }

    @Test
    public void IG07KingCaptureLeavesLoneKingsAndRetainsTheVictimInHistory() {
        setUp("WHITE KING a1", "BLACK ROOK b1", "BLACK KING h8");
        Piece victim = board.getPiece(square("b1"));
        play("a1", "b1");
        assertMaterialDraw();
        assertSame(victim, game.getMoveHistory().get(0).getCaptured().orElseThrow());
        assertEquals("Kxb1", new NotationFormatter().format(game.getMoveHistory().get(0)));
    }

    @Test
    public void IG07BishopCaptureCanDrawWhileStillGivingCheck() {
        setUp("WHITE KING a1", "WHITE BISHOP b2", "BLACK ROOK c3", "BLACK KING h8");
        final Piece victim = board.getPiece(square("c3"));
        play("b2", "c3");
        assertMaterialDraw();
        assertTrue(game.isCurrentPlayerInCheck());
        assertSame(victim, game.getMoveHistory().get(0).getCaptured().orElseThrow());
        assertEquals("Bxc3+", new NotationFormatter().format(game.getMoveHistory().get(0)));
    }

    @Test
    public void IG08MinorPromotionDrawsButRookAndQueenPromotionDoNot() {
        for (PieceType choice : List.of(PieceType.BISHOP, PieceType.KNIGHT,
                PieceType.ROOK, PieceType.QUEEN)) {
            setUp("WHITE KING a1", "WHITE PAWN e7", "BLACK KING h6");
            game.makeMove(square("e7"), square("e8"), choice);
            assertSame(choice, board.getPiece(square("e8")).getType());
            assertSame(choice, game.getMoveHistory().get(0).getPromotion().orElseThrow());
            if (choice == PieceType.BISHOP || choice == PieceType.KNIGHT) {
                assertMaterialDraw();
            } else {
                assertSame(GameStatus.IN_PROGRESS, game.getStatus());
            }
        }
    }

    @Test
    public void IG09ActionsAfterAMaterialDrawAreRejectedWithoutChangingState() {
        setUp("WHITE KING a1", "BLACK KING h8");
        play("a1", "a2");
        final Board before = board.copy();
        final List<MoveRecord> history = game.getMoveHistory();
        assertSame(MoveError.GAME_OVER, assertThrows(IllegalMoveException.class,
                () -> play("h8", "h7")).getError());
        assertSame(MoveError.GAME_OVER, assertThrows(IllegalMoveException.class,
                () -> game.resign(Color.BLACK)).getError());
        assertSame(MoveError.GAME_OVER, assertThrows(IllegalMoveException.class,
                game::agreeDraw).getError());
        assertMaterialDraw();
        MoveRuleAssertions.assertSameSquares(before, board);
        assertEquals(history, game.getMoveHistory());
        assertSame(Color.BLACK, game.getCurrentPlayer());
    }

    @Test
    public void IG10NewGameClearsTheMaterialDraw() {
        setUp("WHITE KING a1", "BLACK KING h8");
        play("a1", "a2");
        assertMaterialDraw();
        game.startNewGame();
        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        assertFalse(game.isGameOver());
        assertTrue(game.getWinner().isEmpty());
        assertTrue(game.getMoveHistory().isEmpty());
        play("e2", "e4");
        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
    }

    @Test
    public void IG11OnlyAnAcceptedMoveUpdatesTheMaterialResult() {
        setUp("WHITE KING a1", "BLACK KING h8");
        assertTrue(game.hasAnyLegalMove());
        assertTrue(game.hasAnyLegalMove());
        assertFalse(game.requiresPromotion(square("a1"), square("a2")));
        assertThrows(IllegalMoveException.class, () -> play("a1", "a3"));
        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
        assertTrue(game.getMoveHistory().isEmpty());
    }

    @Test
    public void IG12MaterialDrawDoesNotAskHistoricalRules() {
        board = new Board();
        DrawRules rules = EasyMock.createStrictMock(DrawRules.class);
        EasyMock.expect(rules.isInsufficientMaterial(board)).andReturn(true).once();
        EasyMock.replay(rules);
        game = new Game(board, rules);
        game.startNewGame();
        play("e2", "e4");
        assertMaterialDraw();
        EasyMock.verify(rules);
    }

    @Test
    public void IG13CheckmateAndStalemateDoNotAskAnyMaterialRule() {
        for (boolean mate : new boolean[] {false, true}) {
            setUp("WHITE KING c6", "BLACK KING a8", mate ? "WHITE QUEEN b6" : "WHITE QUEEN b5");
            DrawRules rules = EasyMock.createStrictMock(DrawRules.class);
            EasyMock.replay(rules);
            game = new Game(board, rules);
            play(mate ? "b6" : "b5", mate ? "b7" : "b6");
            assertSame(mate ? GameStatus.CHECKMATE : GameStatus.STALEMATE, game.getStatus());
            EasyMock.verify(rules);
        }
    }

    @Test
    public void IG14MaterialRuleSeesTheFinalBoardAndAcceptedHistory() {
        setUp("WHITE KING a1", "WHITE BISHOP b2", "BLACK ROOK c3", "BLACK KING h8");
        Piece moving = board.getPiece(square("b2"));
        final Piece victim = board.getPiece(square("c3"));
        DrawRules rules = EasyMock.createStrictMock(DrawRules.class);
        EasyMock.expect(rules.isInsufficientMaterial(board)).andAnswer(() -> {
            assertTrue(board.isEmpty(square("b2")));
            assertSame(moving, board.getPiece(square("c3")));
            assertEquals(1, game.getMoveHistory().size());
            assertSame(victim, game.getMoveHistory().get(0).getCaptured().orElseThrow());
            assertSame(Color.BLACK, game.getCurrentPlayer());
            return true;
        }).once();
        EasyMock.replay(rules);
        game = new Game(board, rules);
        play("b2", "c3");
        assertMaterialDraw();
        EasyMock.verify(rules);
    }

    @Test
    public void IG08BlackPromotionUsesTheSelectedPieceForTheMaterialResult() {
        for (PieceType choice : List.of(PieceType.BISHOP, PieceType.KNIGHT,
                PieceType.ROOK, PieceType.QUEEN)) {
            setUp("WHITE KING a1", "BLACK KING h8", "BLACK PAWN e2");
            play("a1", "a2");
            assertSame(GameStatus.IN_PROGRESS, game.getStatus());
            game.makeMove(square("e2"), square("e1"), choice);
            assertSame(choice, board.getPiece(square("e1")).getType());
            assertSame(Color.WHITE, game.getCurrentPlayer());
            if (choice == PieceType.BISHOP || choice == PieceType.KNIGHT) {
                assertMaterialDraw();
            } else {
                assertSame(GameStatus.IN_PROGRESS, game.getStatus());
            }
        }
    }
}
