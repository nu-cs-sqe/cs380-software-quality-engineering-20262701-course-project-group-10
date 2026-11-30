package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import domain.Color;
import domain.Game;
import domain.GameStatus;
import java.util.Locale;
import java.util.Optional;
import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

public class GameStatusDisplayTests {
    private static final Locale SPANISH = Locale.forLanguageTag("es");

    @ParameterizedTest
    @EnumSource(value = GameStatus.class,
            names = {"CHECKMATE", "STALEMATE", "RESIGNED", "DRAW_AGREED"})
    public void GS01FinishedGameUsesLocalizedResult(GameStatus status) {
        Optional<Color> winner = status == GameStatus.CHECKMATE || status == GameStatus.RESIGNED
                ? Optional.of(Color.BLACK) : Optional.empty();
        Game game = EasyMock.createMock(Game.class);
        EasyMock.expect(game.isGameOver()).andReturn(true).times(2);
        EasyMock.expect(game.getStatus()).andReturn(status).times(2);
        EasyMock.expect(game.getWinner()).andReturn(winner).times(2);
        EasyMock.expect(game.getCurrentPlayer()).andStubReturn(Color.WHITE);
        EasyMock.expect(game.isCurrentPlayerInCheck()).andStubReturn(true);
        EasyMock.replay(game);
        GameStatusDisplay display = new GameStatusDisplay(game);
        Messages english = new Messages(Locale.ENGLISH);
        Messages spanish = new Messages(SPANISH);

        assertEquals(english.resultText(status, winner), display.labelText(english, true));
        assertEquals(spanish.resultText(status, winner), display.labelText(spanish, true));
        EasyMock.verify(game);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void GS02ActiveGameShowsTurnAndCheck(boolean inCheck) {
        Game game = EasyMock.createMock(Game.class);
        EasyMock.expect(game.isGameOver()).andStubReturn(false);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(Color.BLACK);
        EasyMock.expect(game.isCurrentPlayerInCheck()).andReturn(inCheck);
        EasyMock.replay(game);
        Messages messages = new Messages(Locale.ENGLISH);

        assertEquals(messages.turnText(Color.BLACK, inCheck),
                new GameStatusDisplay(game).labelText(messages, true));
        EasyMock.verify(game);
    }

    @Test
    public void GS03BeforeStartingDoesNotReadCheckStatus() {
        Game game = EasyMock.createMock(Game.class);
        EasyMock.expect(game.isGameOver()).andStubReturn(false);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(Color.WHITE);
        EasyMock.replay(game);
        Messages messages = new Messages(Locale.ENGLISH);

        assertEquals(messages.turnText(Color.WHITE, false),
                new GameStatusDisplay(game).labelText(messages, false));
        EasyMock.verify(game);
    }

    @Test
    public void GS04ResultIsShownOnlyWhenTheGameEnds() {
        Game game = EasyMock.createMock(Game.class);
        EasyMock.expect(game.isGameOver()).andReturn(false).once().andReturn(true).times(2);
        EasyMock.replay(game);
        GameStatusDisplay display = new GameStatusDisplay(game);

        assertFalse(display.gameJustEnded());
        assertTrue(display.gameJustEnded());
        assertFalse(display.gameJustEnded());
        EasyMock.verify(game);
    }

    @Test
    public void GS05NewGameCanShowItsOwnResult() {
        Game game = EasyMock.createMock(Game.class);
        EasyMock.expect(game.isGameOver()).andReturn(true).once()
                .andReturn(false).once().andReturn(true).once();
        EasyMock.replay(game);
        GameStatusDisplay display = new GameStatusDisplay(game);

        assertTrue(display.gameJustEnded());
        assertFalse(display.gameJustEnded());
        assertTrue(display.gameJustEnded());
        EasyMock.verify(game);
    }
}
