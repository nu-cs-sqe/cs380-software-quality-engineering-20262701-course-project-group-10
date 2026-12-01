package domain;

import java.util.List;

/** Automatic draw rules that depend on the game's earlier moves. */
public class DrawRules {
    // Fifty moves by each player, counted in half-moves.
    private static final int FIFTY_MOVE_LIMIT = 100;

    public boolean isFiftyMoveDraw(List<MoveRecord> history) {
        // Only the run since the latest pawn move counts, so walk back from the newest move.
        int quietMoves = 0;
        for (int index = history.size() - 1; index >= 0; index--) {
            if (history.get(index).getPiece().getType() == PieceType.PAWN) {
                break;
            }
            quietMoves++;
        }
        return quietMoves >= FIFTY_MOVE_LIMIT;
    }
}
