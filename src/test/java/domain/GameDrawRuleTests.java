package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;

public class GameDrawRuleTests {
    private static final int FILE_A = 0;
    private static final int FILE_B = 1;
    private static final int FILE_C = 2;
    private static final int FILE_D = 3;
    private static final int FILE_E = 4;
    private static final int FILE_F = 5;
    private static final int FILE_G = 6;
    private static final int FILE_H = 7;
    private static final int RANK_1 = 0;
    private static final int RANK_2 = 1;
    private static final int RANK_3 = 2;
    private static final int RANK_4 = 3;
    private static final int RANK_5 = 4;
    private static final int RANK_6 = 5;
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
    private static final Position G1 = new Position(FILE_G, RANK_1);
    private static final Position F6 = new Position(FILE_F, RANK_6);
    private static final Position G8 = new Position(FILE_G, RANK_8);
    private static final Position E1 = new Position(FILE_E, RANK_1);
    private static final Position H1 = new Position(FILE_H, RANK_1);
    private static final Position H2 = new Position(FILE_H, RANK_2);
    private static final Position E8 = new Position(FILE_E, RANK_8);
    private static final Position D4 = new Position(FILE_D, RANK_4);
    private static final Position A4 = new Position(FILE_A, RANK_4);
    private static final Position B8 = new Position(FILE_B, RANK_8);
    private static final Position C6 = new Position(FILE_C, RANK_6);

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
        EasyMock.expect(rules.isInsufficientMaterial(EasyMock.anyObject())).andStubReturn(false);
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

    // DR05: one knight shuffle brings the starting position back a second time only.
    @Test
    public void DR05StartingPositionSeenTwiceIsNotADraw() {
        Game game = startedGame();

        playKnightShuffle(game);

        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
    }

    // DR06: a second shuffle is the third time, counting the starting position as the first.
    @Test
    public void DR06StartingPositionSeenThreeTimesIsADraw() {
        Game game = startedGame();

        playKnightShuffle(game);
        playKnightShuffle(game);

        assertDraw(game, GameStatus.THREEFOLD_REPETITION);
    }

    // DR07: a rejected move adds no position. The position after g1-f3 is really seen twice;
    // counting the rejected attempt as well would make it three.
    @Test
    public void DR07RejectedMoveAddsNoPosition() {
        Game game = startedGame();
        game.makeMove(G1, F3);

        assertThrows(IllegalMoveException.class, () -> game.makeMove(E7, E4));
        game.makeMove(G8, F6);
        game.makeMove(F3, G1);
        game.makeMove(F6, G8);
        game.makeMove(G1, F3);

        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
    }

    // DR08: the pieces return to the start twice more, but the start still had castling
    // rights, so it is a different position and nothing has occurred three times.
    @Test
    public void DR08LostCastlingRightMakesADifferentPosition() {
        Game game = rookAndKingsGame();

        playRookCycle(game);
        playRookCycle(game);

        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
    }

    // DR09: the position after Ke8-e7 is reached a third time with the same rights each time.
    @Test
    public void DR09SameRightsRepeatedThreeTimesIsADraw() {
        Game game = rookAndKingsGame();
        playRookCycle(game);
        playRookCycle(game);

        game.makeMove(H1, H2);
        game.makeMove(E8, E7);

        assertDraw(game, GameStatus.THREEFOLD_REPETITION);
    }

    // DR10: right after e2-e4 the Black d4 pawn could capture en passant, so that position
    // differs from the later ones with the same pieces, which have seen it only twice.
    @Test
    public void DR10EnPassantChanceMakesADifferentPosition() {
        Game game = pawnsAndKnightsGame(D4);

        game.makeMove(E2, E4);
        playKnightCycle(game);
        playKnightCycle(game);

        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
    }

    // DR11: the position after Nb8-c6 never had an en passant chance and now occurs 3 times.
    @Test
    public void DR11RepeatAfterTheEnPassantChanceIsADraw() {
        Game game = pawnsAndKnightsGame(D4);
        game.makeMove(E2, E4);
        playKnightCycle(game);
        playKnightCycle(game);

        game.makeMove(B8, C6);

        assertDraw(game, GameStatus.THREEFOLD_REPETITION);
    }

    // DR12: with the Black pawn on a4 nothing can capture en passant, so no target is
    // recorded and the position after e2-e4 matches the two later ones.
    @Test
    public void DR12NoLegalEnPassantCaptureRecordsNoTarget() {
        Game game = pawnsAndKnightsGame(A4);

        game.makeMove(E2, E4);
        playKnightCycle(game);
        playKnightCycle(game);

        assertDraw(game, GameStatus.THREEFOLD_REPETITION);
    }

    // DR15: a Black knight can move to e3, but that is not an en passant capture, so no
    // target is recorded and the position after e2-e4 still repeats.
    @Test
    public void DR15OtherMoveToTheTargetSquareRecordsNoTarget() {
        Board board = pawnsAndKnightsBoard(A4);
        board.placePiece(new Piece(PieceType.KNIGHT, Color.BLACK), G4);
        Game game = new Game(board);

        game.makeMove(E2, E4);
        playKnightCycle(game);
        playKnightCycle(game);

        assertDraw(game, GameStatus.THREEFOLD_REPETITION);
    }

    // DR13: New Game forgets the positions of the game before it.
    @Test
    public void DR13NewGameClearsThePositions() {
        Game game = startedGame();
        playKnightShuffle(game);
        playKnightShuffle(game);

        game.startNewGame();
        playKnightShuffle(game);

        assertSame(GameStatus.IN_PROGRESS, game.getStatus());
    }

    // White Ke1 and Rh1 against Black Ke8, White to move, with the real draw rules.
    private Game rookAndKingsGame() {
        Board board = new Board();
        board.placePiece(new Piece(PieceType.KING, Color.WHITE), E1);
        board.placePiece(new Piece(PieceType.ROOK, Color.WHITE), H1);
        board.placePiece(new Piece(PieceType.KING, Color.BLACK), E8);
        return new Game(board);
    }

    // Four half-moves that return the pieces to their squares; the first one costs White
    // the king-side castling right and the second costs Black both rights.
    private void playRookCycle(Game game) {
        game.makeMove(H1, H2);
        game.makeMove(E8, E7);
        game.makeMove(H2, H1);
        game.makeMove(E7, E8);
    }

    // White Ke1, Pe2, Ng1 against Black Ke8, Nb8 and a pawn on the given square, White to move.
    private Game pawnsAndKnightsGame(Position blackPawn) {
        return new Game(pawnsAndKnightsBoard(blackPawn));
    }

    private Board pawnsAndKnightsBoard(Position blackPawn) {
        Board board = new Board();
        board.placePiece(new Piece(PieceType.KING, Color.WHITE), E1);
        board.placePiece(new Piece(PieceType.PAWN, Color.WHITE), E2);
        board.placePiece(new Piece(PieceType.KNIGHT, Color.WHITE), G1);
        board.placePiece(new Piece(PieceType.KING, Color.BLACK), E8);
        board.placePiece(new Piece(PieceType.KNIGHT, Color.BLACK), B8);
        board.placePiece(new Piece(PieceType.PAWN, Color.BLACK), blackPawn);
        return board;
    }

    // Four half-moves, Black first, that return both knights to their squares.
    private void playKnightCycle(Game game) {
        game.makeMove(B8, C6);
        game.makeMove(G1, F3);
        game.makeMove(C6, B8);
        game.makeMove(F3, G1);
    }

    // DR14: the rules see the move just made, and the starting position plus the new one.
    @Test
    public void DR14DrawRulesSeeTheMoveJustMade() {
        // Game passes its own lists, so copy them at the moment each rule is asked.
        List<MoveRecord> historySeen = new ArrayList<>();
        List<PositionKey> positionsSeen = new ArrayList<>();
        DrawRules rules = EasyMock.createMock(DrawRules.class);
        EasyMock.expect(rules.isInsufficientMaterial(EasyMock.anyObject())).andStubReturn(false);
        EasyMock.expect(rules.isThreefoldRepetition(EasyMock.anyObject())).andAnswer(() -> {
            positionsSeen.addAll(EasyMock.getCurrentArgument(0));
            return false;
        });
        EasyMock.expect(rules.isFiftyMoveDraw(EasyMock.anyObject())).andAnswer(() -> {
            historySeen.addAll(EasyMock.getCurrentArgument(0));
            return false;
        });
        EasyMock.replay(rules);
        Game game = new Game(new Board(), rules);
        game.startNewGame();

        game.makeMove(E2, E4);

        EasyMock.verify(rules);
        assertEquals(1, historySeen.size());
        assertEquals(E2, historySeen.get(0).getFrom());
        assertEquals(E4, historySeen.get(0).getTo());
        assertEquals(2, positionsSeen.size());
        assertNotEquals(positionsSeen.get(0), positionsSeen.get(1));
    }

    // A started game with the real draw rules.
    private Game startedGame() {
        Game game = new Game(new Board());
        game.startNewGame();
        return game;
    }

    // Four half-moves that return to the starting position.
    private void playKnightShuffle(Game game) {
        game.makeMove(G1, F3);
        game.makeMove(G8, F6);
        game.makeMove(F3, G1);
        game.makeMove(F6, G8);
    }

    // A started game whose DrawRules always give these answers.
    private Game gameWithRules(boolean threefold, boolean fiftyMove) {
        DrawRules rules = EasyMock.createMock(DrawRules.class);
        EasyMock.expect(rules.isInsufficientMaterial(EasyMock.anyObject())).andStubReturn(false);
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
