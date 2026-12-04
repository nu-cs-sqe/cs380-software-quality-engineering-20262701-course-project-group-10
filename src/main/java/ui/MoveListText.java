package ui;

import domain.MoveRecord;
import domain.NotationFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Builds the numbered lines of the move history panel. */
public class MoveListText {
    private static final int MOVES_PER_LINE = 2;

    private final NotationFormatter formatter = new NotationFormatter();

    public List<String> lines(List<MoveRecord> history) {
        Objects.requireNonNull(history, "history");
        List<String> lines = new ArrayList<>();
        for (int white = 0; white < history.size(); white += MOVES_PER_LINE) {
            String line = (lines.size() + 1) + ". " + formatter.format(history.get(white));
            int black = white + 1;
            if (black < history.size()) {
                lines.add(line + " " + formatter.format(history.get(black)));
            } else {
                lines.add(line);
            }
        }
        return lines;
    }
}
