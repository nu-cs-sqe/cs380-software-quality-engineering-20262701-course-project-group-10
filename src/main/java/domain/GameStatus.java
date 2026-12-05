package domain;

/** The current result of a chess game. */
public enum GameStatus {
    IN_PROGRESS,
    CHECKMATE,
    STALEMATE,
    RESIGNED,
    DRAW_AGREED,
    THREEFOLD_REPETITION,
    FIFTY_MOVE_RULE,
    INSUFFICIENT_MATERIAL,
    TIMEOUT
}
