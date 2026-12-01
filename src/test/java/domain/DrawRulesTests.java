package domain;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public class DrawRulesTests {
    private final DrawRules rules = new DrawRules();
    private final List<MoveRecord> history = new ArrayList<>();

    // FM01: a new game has no moves, so it cannot be a fifty-move draw.
    @Test
    public void FM01EmptyHistoryIsNotADraw() {
        assertFalse(rules.isFiftyMoveDraw(history));
    }
}
