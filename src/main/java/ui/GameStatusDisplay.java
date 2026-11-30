package ui;

import domain.Game;

/** Chooses the status label and when to show the game result. */
class GameStatusDisplay {
    private final Game game;
    private boolean wasGameOver;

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
        boolean gameOver = game.isGameOver();
        boolean justEnded = gameOver && !wasGameOver;
        wasGameOver = gameOver;
        return justEnded;
    }
}
