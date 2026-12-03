package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

public class MoveListTextTests {
    @Test
    public void ML01EmptyHistoryHasNoLines() {
        assertEquals(List.of(), new MoveListText().lines(List.of()));
    }
}
