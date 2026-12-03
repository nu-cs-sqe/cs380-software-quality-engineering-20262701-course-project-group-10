package ui;

import domain.MoveRecord;
import domain.NotationFormatter;
import java.util.ArrayList;
import java.util.List;

/** Builds the numbered lines of the move history panel. */
public class MoveListText {
    private final NotationFormatter formatter = new NotationFormatter();

    public List<String> lines(List<MoveRecord> history) {
        List<String> lines = new ArrayList<>();
        for (MoveRecord move : history) {
            lines.add("1. " + formatter.format(move));
        }
        return lines;
    }
}
