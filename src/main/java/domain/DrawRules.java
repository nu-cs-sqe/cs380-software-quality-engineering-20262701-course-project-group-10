package domain;

import java.util.List;

/** Automatic draw rules that depend on the game's earlier moves. */
public class DrawRules {
    public boolean isFiftyMoveDraw(List<MoveRecord> history) {
        return false;
    }
}
