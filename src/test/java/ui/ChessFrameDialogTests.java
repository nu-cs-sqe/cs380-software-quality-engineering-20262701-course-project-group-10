package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import domain.Board;
import domain.ChessClock;
import domain.Color;
import domain.Game;
import domain.GameStatus;
import domain.MoveError;
import domain.Position;
import domain.TimeControl;
import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChessFrameDialogTests {
    private static final Messages TEXT = new Messages(Locale.ENGLISH);
    private static final String ILLEGAL = TEXT.errorText(MoveError.ILLEGAL_MOVE);
    private static final String OFFER = TEXT.get("draw.offer");
    private static final String DECLINED = TEXT.get("draw.declined");
    private static final String RESULT =
            TEXT.resultText(GameStatus.TIMEOUT, Optional.of(Color.WHITE));
    private static final TimeControl CONTROL = TimeControl.FIVE_MINUTES;

    @BeforeEach
    void requireDisplay() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Swing dialogs require a display");
    }

    @Test
    void DG01TimeoutWaitsForIllegalMoveWarning() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (TimedGame gui = new TimedGame(ILLEGAL)) {
                gui.tryIllegalMove();
                gui.finishTicks();

                assertEquals(GameStatus.TIMEOUT, gui.statusWhileNoticeOpen);
                assertFalse(gui.resultOverlappedNotice);
                assertEquals(List.of(ILLEGAL, RESULT), gui.messages);
            }
        });
    }

    @Test
    void DG02TimeoutWaitsForDeclineNotice() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (TimedGame gui = new TimedGame(DECLINED)) {
                gui.offerDraw();
                gui.finishTicks();

                assertEquals(GameStatus.TIMEOUT, gui.statusWhileNoticeOpen);
                assertFalse(gui.resultOverlappedNotice);
                assertEquals(List.of(OFFER, DECLINED, RESULT), gui.messages);
            }
        });
    }

    @Test
    void DG03DecliningAtZeroShowsOnlyTheResult() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (TimedGame gui = new TimedGame(OFFER)) {
                gui.offerDraw();
                gui.finishTicks();

                assertEquals(GameStatus.TIMEOUT, gui.game.getStatus());
                assertEquals(List.of(OFFER, RESULT), gui.messages);
            }
        });
    }

    @Test
    void DG04DecliningBeforeZeroKeepsTheGameRunning() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (TimedGame gui = new TimedGame(null)) {
                gui.offerDraw();
                gui.finishTicks();

                assertEquals(GameStatus.IN_PROGRESS, gui.game.getStatus());
                assertEquals(Optional.of(Color.BLACK), gui.clock.getRunning());
                assertEquals(List.of(OFFER, DECLINED), gui.messages);
            }
        });
    }

    private static final class TimedGame implements AutoCloseable {
        private long now;
        private final ChessClock clock = new ChessClock(() -> now);
        private final Game game = new Game(new Board(), clock);
        private final ChessFrame frame = new ChessFrame(game);
        private final List<String> messages = new ArrayList<>();
        private final AWTEventListener listener = this::answerDialog;
        private final String expireOn;
        private JDialog notice;
        private GameStatus statusWhileNoticeOpen;
        private boolean resultOverlappedNotice;

        TimedGame(String expireOn) {
            this.expireOn = expireOn;
            JComboBox<?> controls = find(frame, JComboBox.class,
                    box -> box.getItemAt(0) == TimeControl.UNTIMED);
            JButton start = find(frame, JButton.class,
                    button -> TEXT.get("start.button").equals(button.getText()));
            assertNotNull(controls);
            assertNotNull(start);
            controls.setSelectedItem(CONTROL);
            start.doClick(0);
            game.makeMove(new Position(4, 1), new Position(4, 3));
            now = CONTROL.getStartingMillis() - 1;
            Toolkit.getDefaultToolkit().addAWTEventListener(listener, AWTEvent.WINDOW_EVENT_MASK);
        }

        void tryIllegalMove() {
            BoardPanel board = find(frame, BoardPanel.class, panel -> true);
            assertNotNull(board);
            board.setSize(board.getPreferredSize());
            click(board, 4, 1);
            click(board, 4, 4);
        }

        private void click(BoardPanel board, int column, int row) {
            int square = board.getWidth() / 8;
            board.dispatchEvent(new MouseEvent(board, MouseEvent.MOUSE_PRESSED, now, 0,
                    column * square + 1, row * square + 1, 1, false, MouseEvent.BUTTON1));
        }

        void offerDraw() {
            frame.getJMenuBar().getMenu(0).getItem(2).doClick(0);
        }

        void finishTicks() {
            frame.tick();
            frame.tick();
        }

        private void answerDialog(AWTEvent event) {
            if (event.getID() != WindowEvent.WINDOW_OPENED) {
                return;
            }
            Window window = ((WindowEvent) event).getWindow();
            if (!(window instanceof JDialog) || window.getOwner() != frame) {
                return;
            }
            JDialog dialog = (JDialog) window;
            JOptionPane pane = (JOptionPane) dialog.getContentPane().getComponent(0);
            String message = pane.getMessage().toString();
            messages.add(message);
            if (RESULT.equals(message) && notice != null && notice.isShowing()) {
                resultOverlappedNotice = true;
            }
            try {
                if (message.equals(expireOn)) {
                    now = CONTROL.getStartingMillis();
                    if (!OFFER.equals(message)) {
                        notice = dialog;
                        frame.tick();
                        statusWhileNoticeOpen = game.getStatus();
                    }
                }
            } finally {
                pane.setValue(pane.getOptions()[OFFER.equals(message) ? 1 : 0]);
            }
        }

        @Override
        public void close() {
            Toolkit.getDefaultToolkit().removeAWTEventListener(listener);
            frame.dispose();
        }
    }

    private static <T extends Component> T find(Container parent, Class<T> type,
                                                Predicate<T> matches) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child) && matches.test(type.cast(child))) {
                return type.cast(child);
            }
            if (child instanceof Container) {
                T match = find((Container) child, type, matches);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }
}
