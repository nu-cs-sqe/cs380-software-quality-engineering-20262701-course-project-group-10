package ui;

import domain.Color;
import domain.Game;
import domain.MoveError;
import domain.PieceType;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JScrollPane;
import javax.swing.Timer;

/** Displays language selection, the chessboard, and localized game controls. */
public class ChessFrame extends JFrame {
    private static final int LABEL_PADDING = 6;
    private static final int START_PADDING = 60;
    private static final int START_GAP = 12;
    private static final int START_ROWS = 5;
    private static final int HISTORY_WIDTH = 200;
    private static final int TICK_MILLIS = 200;
    private static final long FIVE_MINUTES_MILLIS = 300000;
    private static final long TEN_MINUTES_MILLIS = 600000;
    private static final long FIFTEEN_MINUTES_MILLIS = 900000;
    private static final PieceType[] PROMOTIONS = {
            PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT
    };

    private final Game game;
    private final BoardPanel boardPanel;
    private final Map<Locale, String> languages = Messages.languageOptions();
    private final List<Locale> locales = new ArrayList<>(languages.keySet());
    private final JPanel screens = new JPanel(new CardLayout());
    private final JLabel turnLabel = new JLabel();
    private final JLabel historyTitle = new JLabel();
    private final JList<String> historyList = new JList<>();
    private final MoveListText moveListText = new MoveListText();
    private final JLabel languagePrompt = new JLabel();
    private final JButton startButton = new JButton();
    private final JComboBox<String> languageChoice =
            new JComboBox<>(languages.values().toArray(new String[0]));
    private final JLabel timeControlPrompt = new JLabel();
    private final JComboBox<TimeControl> timeControlChoice =
            new JComboBox<>(TimeControl.values());
    private final DefaultListCellRenderer timeControlRenderer = new DefaultListCellRenderer();
    private final JLabel whiteClock = new JLabel();
    private final JLabel blackClock = new JLabel();
    private final ClockText clockText = new ClockText();
    private final StubClock clock = new StubClock();
    private final JMenu gameMenu = new JMenu();
    private final JMenu languageMenu = new JMenu();
    private final JMenuItem newGameItem = new JMenuItem();
    private final JMenuItem resignItem = new JMenuItem();
    private final JMenuItem offerDrawItem = new JMenuItem();
    private Messages messages = new Messages(Locale.ENGLISH);
    private List<String> historyLines = List.of();
    private boolean started;
    private boolean resultShown;

    public ChessFrame(Game game) {
        this.game = game;
        languageChoice.setSelectedItem(languages.get(Locale.ENGLISH));
        boardPanel = new BoardPanel(game, this::refreshGameState,
                this::showIllegalMove, this::choosePromotion);
        turnLabel.setBorder(BorderFactory.createEmptyBorder(
                LABEL_PADDING, LABEL_PADDING, LABEL_PADDING, LABEL_PADDING));
        JPanel boardScreen = new JPanel(new BorderLayout());
        boardScreen.add(turnLabel, BorderLayout.NORTH);
        boardScreen.add(createBoardColumn(), BorderLayout.CENTER);
        boardScreen.add(createHistoryPanel(), BorderLayout.EAST);
        screens.add(createStartPanel(), "start");
        screens.add(boardScreen, "board");
        setJMenuBar(createMenuBar());
        add(screens);
        refreshTexts();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        new Timer(TICK_MILLIS, event -> tick()).start();
    }

    private JPanel createStartPanel() {
        JPanel panel = new JPanel(new GridLayout(START_ROWS, 1, 0, START_GAP));
        panel.setBorder(BorderFactory.createEmptyBorder(
                START_PADDING, START_PADDING, START_PADDING, START_PADDING));
        panel.add(languagePrompt);
        panel.add(languageChoice);
        panel.add(timeControlPrompt);
        panel.add(timeControlChoice);
        panel.add(startButton);
        timeControlChoice.setRenderer((list, control, index, selected, focused) ->
                timeControlRenderer.getListCellRendererComponent(list,
                        messages.get("timeControl." + control.name()),
                        index, selected, focused));
        languageChoice.addActionListener(event -> changeLanguage());
        startButton.addActionListener(event -> startGame());
        return panel;
    }

    private JPanel createBoardColumn() {
        for (JLabel label : List.of(blackClock, whiteClock)) {
            label.setBorder(BorderFactory.createEmptyBorder(
                    LABEL_PADDING, LABEL_PADDING, LABEL_PADDING, LABEL_PADDING));
        }
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(blackClock, BorderLayout.NORTH);
        panel.add(boardPanel, BorderLayout.CENTER);
        panel.add(whiteClock, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createHistoryPanel() {
        historyTitle.setBorder(BorderFactory.createEmptyBorder(
                LABEL_PADDING, LABEL_PADDING, LABEL_PADDING, LABEL_PADDING));
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(HISTORY_WIDTH, 0));
        panel.add(historyTitle, BorderLayout.NORTH);
        panel.add(new JScrollPane(historyList), BorderLayout.CENTER);
        return panel;
    }

    private JMenuBar createMenuBar() {
        newGameItem.addActionListener(event -> confirmNewGame());
        gameMenu.add(newGameItem);
        resignItem.addActionListener(event -> confirmResign());
        gameMenu.add(resignItem);
        offerDrawItem.addActionListener(event -> offerDraw());
        gameMenu.add(offerDrawItem);
        ButtonGroup group = new ButtonGroup();
        for (int index = 0; index < locales.size(); index++) {
            final int choice = index;
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(
                    languages.get(locales.get(index)), index == languageChoice.getSelectedIndex());
            item.addActionListener(event -> languageChoice.setSelectedIndex(choice));
            group.add(item);
            languageMenu.add(item);
        }
        JMenuBar menuBar = new JMenuBar();
        menuBar.add(gameMenu);
        menuBar.add(languageMenu);
        return menuBar;
    }

    private void changeLanguage() {
        messages = new Messages(locales.get(languageChoice.getSelectedIndex()));
        refreshTexts();
    }

    private void refreshTexts() {
        setTitle(messages.get("app.title"));
        gameMenu.setText(messages.get("menu.game"));
        newGameItem.setText(messages.get("menu.newGame"));
        newGameItem.setEnabled(started);
        // Resign and Offer Draw only make sense while a game is being played.
        boolean playing = started && !game.isGameOver();
        resignItem.setText(messages.get("menu.resign"));
        resignItem.setEnabled(playing);
        offerDrawItem.setText(messages.get("menu.offerDraw"));
        offerDrawItem.setEnabled(playing);
        languageMenu.setText(messages.get("menu.language"));
        historyTitle.setText(messages.get("history.title"));
        languagePrompt.setText(messages.get("start.language"));
        timeControlPrompt.setText(messages.get("start.timeControl"));
        timeControlChoice.repaint();
        refreshClocks();
        startButton.setText(messages.get("start.button"));
        turnLabel.setText(messages.turnText(game.getCurrentPlayer(),
                started && game.isCurrentPlayerInCheck()));
        for (int index = 0; index < languageMenu.getItemCount(); index++) {
            languageMenu.getItem(index).setSelected(index == languageChoice.getSelectedIndex());
        }
    }

    private void startGame() {
        game.startNewGame();
        TimeControl control = (TimeControl) timeControlChoice.getSelectedItem();
        clock.reset(control);
        whiteClock.setVisible(control != TimeControl.UNTIMED);
        blackClock.setVisible(control != TimeControl.UNTIMED);
        started = true;
        resultShown = false;
        boardPanel.clearSelection();
        ((CardLayout) screens.getLayout()).show(screens, "board");
        refreshTexts();
        refreshHistory();
    }

    private void refreshGameState() {
        refreshTexts();
        refreshHistory();
        if (game.isGameOver()) {
            // Resign and draws end the game without a click, so drop any highlight now.
            boardPanel.clearSelection();
            resultShown = true;
            showMessage(messages.resultText(game.getStatus(), game.getWinner()),
                    messages.get("result.title"), JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Time passes without a click, so this keeps the clocks and the result up to date.
    private void tick() {
        if (!started) {
            return;
        }
        clock.update(runningPlayer());
        refreshClocks();
        if (game.isGameOver() && !resultShown) {
            refreshGameState();
        }
    }

    // No clock runs before White's first move or after the game ends.
    private Color runningPlayer() {
        boolean running = started && !game.isGameOver() && !game.getMoveHistory().isEmpty();
        return running ? game.getCurrentPlayer() : null;
    }

    private void refreshClocks() {
        refreshClock(whiteClock, Color.WHITE);
        refreshClock(blackClock, Color.BLACK);
    }

    private void refreshClock(JLabel label, Color player) {
        label.setText(messages.get("color." + player.name()) + "  "
                + clockText.format(clock.getRemainingMillis(player)));
        label.setFont(label.getFont().deriveFont(
                runningPlayer() == player ? Font.BOLD : Font.PLAIN));
    }

    // Clicks that make no move leave the list alone, so they never undo the player's scrolling.
    private void refreshHistory() {
        List<String> lines = moveListText.lines(game.getMoveHistory());
        if (!lines.equals(historyLines)) {
            historyLines = lines;
            historyList.setListData(lines.toArray(new String[0]));
            historyList.ensureIndexIsVisible(lines.size() - 1);
        }
    }

    private PieceType choosePromotion() {
        String[] choices = new String[PROMOTIONS.length];
        for (int index = 0; index < PROMOTIONS.length; index++) {
            choices[index] = messages.get("piece." + PROMOTIONS[index].name());
        }
        int choice = JOptionPane.showOptionDialog(this, messages.get("promotion.prompt"),
                messages.get("promotion.title"), JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]);
        return choice < 0 ? null : PROMOTIONS[choice];
    }

    private void showIllegalMove(MoveError error) {
        showMessage(messages.errorText(error), messages.get("error.title"),
                JOptionPane.ERROR_MESSAGE);
    }

    private void showMessage(String text, String title, int type) {
        JOptionPane.showOptionDialog(this, text, title, JOptionPane.DEFAULT_OPTION, type,
                null, new String[] {messages.get("button.ok")}, messages.get("button.ok"));
    }

    private void confirmNewGame() {
        if (askYesNo(messages.get("confirm.newGame"), messages.get("menu.newGame"))) {
            startGame();
        }
    }

    private void confirmResign() {
        if (askYesNo(messages.get("confirm.resign"), messages.get("menu.resign"))) {
            game.resign(game.getCurrentPlayer());
            refreshGameState();
        }
    }

    // One screen, so the opponent answers the offer on the same window.
    private void offerDraw() {
        if (askYesNo(messages.get("draw.offer"), messages.get("draw.title"))) {
            game.agreeDraw();
            refreshGameState();
        } else {
            showMessage(messages.get("draw.declined"), messages.get("draw.title"),
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // "No" is the default button, so pressing Enter never ends or abandons a game.
    private boolean askYesNo(String text, String title) {
        String[] choices = {messages.get("button.yes"), messages.get("button.no")};
        int choice = JOptionPane.showOptionDialog(this, text, title,
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, choices, choices[1]);
        return choice == 0;
    }

    // Temporary: replaced by domain.TimeControl when the chess clock (#66) merges.
    private enum TimeControl {
        UNTIMED(0),
        FIVE_MINUTES(FIVE_MINUTES_MILLIS),
        TEN_MINUTES(TEN_MINUTES_MILLIS),
        FIFTEEN_MINUTES(FIFTEEN_MINUTES_MILLIS);

        private final long startingMillis;

        TimeControl(long startingMillis) {
            this.startingMillis = startingMillis;
        }
    }

    /** Temporary countdown without time-out; replaced by Game's clock when #66 merges. */
    private static final class StubClock {
        private final Map<Color, Long> remaining = new EnumMap<>(Color.class);
        private long lastUpdate;

        private StubClock() {
            reset(TimeControl.UNTIMED);
        }

        private void reset(TimeControl control) {
            for (Color player : Color.values()) {
                remaining.put(player, control.startingMillis);
            }
            lastUpdate = System.currentTimeMillis();
        }

        private void update(Color running) {
            long now = System.currentTimeMillis();
            if (running != null) {
                remaining.put(running, Math.max(0, remaining.get(running) - (now - lastUpdate)));
            }
            lastUpdate = now;
        }

        private long getRemainingMillis(Color player) {
            return remaining.get(player);
        }
    }
}
