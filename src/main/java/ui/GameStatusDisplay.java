package ui;

import domain.Game;

/** Chooses the text shown above the chessboard. */
class GameStatusDisplay {
    private final Game game;

    GameStatusDisplay(Game game) {
        this.game = game;
    }

    String labelText(Messages messages, boolean started) {
        if (game.isGameOver()) {
            return messages.resultText(game.getStatus(), game.getWinner());
        }
        return messages.turnText(game.getCurrentPlayer(),
                started && game.isCurrentPlayerInCheck());
    }

    boolean gameJustEnded() {
        return game.isGameOver();
    }
}
