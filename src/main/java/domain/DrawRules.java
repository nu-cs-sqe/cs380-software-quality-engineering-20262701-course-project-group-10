package domain;

import java.util.List;

/** Automatic draw rules that depend on the game's earlier moves. */
public class DrawRules {
    // Fifty moves by each player, counted in half-moves.
    private static final int FIFTY_MOVE_LIMIT = 100;

    public boolean isFiftyMoveDraw(List<MoveRecord> history) {
        return history.size() >= FIFTY_MOVE_LIMIT;
    }
}
