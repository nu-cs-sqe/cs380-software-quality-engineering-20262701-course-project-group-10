package domain;

import java.util.Objects;

/** Formats accepted move facts as language-independent Standard Algebraic Notation. */
public class NotationFormatter {
    private static final char FIRST_FILE = 'a';

    public String format(MoveRecord move) {
        Objects.requireNonNull(move, "move");
        return square(move.getTo());
    }

    private String file(Position position) {
        return String.valueOf((char) (FIRST_FILE + position.getFile()));
    }

    private String square(Position position) {
        return file(position) + (position.getRank() + 1);
    }
}
