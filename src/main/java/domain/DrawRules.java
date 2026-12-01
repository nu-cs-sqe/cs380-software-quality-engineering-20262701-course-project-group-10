package domain;

import java.util.List;

/** Automatic draw rules that depend on the game's earlier moves. */
public class DrawRules {
    // Fifty moves by each player, counted in half-moves.
    private static final int FIFTY_MOVE_LIMIT = 100;

    public boolean isFiftyMoveDraw(List<MoveRecord> history) {
        // Only the run since the latest reset counts, so walk back from the newest move.
        int quietMoves = 0;
        for (int index = history.size() - 1; index >= 0; index--) {
            if (resetsCount(history.get(index))) {
                break;
            }
            quietMoves++;
        }
        return quietMoves >= FIFTY_MOVE_LIMIT;
    }

    public boolean isThreefoldRepetition(List<PositionKey> positions) {
        return false;
    }

    // En passant and promotion are pawn moves, so they reset the count too.
    private boolean resetsCount(MoveRecord move) {
        return move.getPiece().getType() == PieceType.PAWN || move.getCaptured().isPresent();
    }
}
