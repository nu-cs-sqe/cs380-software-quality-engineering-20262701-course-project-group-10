package domain;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Automatic draw rules that depend on the game's earlier moves. */
public class DrawRules {
    // Fifty moves by each player, counted in half-moves.
    private static final int FIFTY_MOVE_LIMIT = 100;
    private static final int REPETITION_LIMIT = 3;

    public boolean isFiftyMoveDraw(List<MoveRecord> history) {
        Objects.requireNonNull(history, "history");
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
        Objects.requireNonNull(positions, "positions");
        if (positions.isEmpty()) {
            return false;
        }
        // The game ends as soon as any position reaches three, which is always the newest.
        PositionKey newest = positions.get(positions.size() - 1);
        return Collections.frequency(positions, newest) >= REPETITION_LIMIT;
    }

    // En passant and promotion are pawn moves, so they reset the count too.
    private boolean resetsCount(MoveRecord move) {
        return move.getPiece().getType() == PieceType.PAWN || move.getCaptured().isPresent();
    }
}
