# Feature: Chess Clock and Move History

This feature is complete when players can choose a time control, each
player's clock counts down only on their own turn, running out of time ends
the game, and every accepted move is listed in standard chess notation.
Builds on the [Game End Conditions requirements](game-end-conditions.md) and
the [chess game rules](game-rules.md).

## User Story 1: Chess Clock
As a chess player, I want each side to have a limited amount of time, so that
the game moves along and a player who runs out of time loses.

### Acceptance Criteria
1. The start screen offers these time controls: Untimed, 5 minutes,
   10 minutes, and 15 minutes per player. Untimed is the default.
2. Both clocks start at the chosen time. In an untimed game, no clock is shown
   and no one can lose on time.
3. No clock runs before White's first move. After each accepted move, the
   mover's clock stops and the opponent's clock starts.
4. A rejected move, a cancelled promotion, or a declined draw offer does not
   switch the clocks.
5. A clock never shows less than 0:00.
6. When the player to move reaches 0:00, the game ends and the other player
   wins on time. A move attempted after that moment is rejected.
7. The clocks stop when the game ends for any reason: checkmate, stalemate,
   resignation, agreed draw, or time-out.
8. The GUI shows both clocks as minutes and seconds, updates them at least
   once per second, and marks the clock that is running.
9. New Game resets both clocks to the chosen time control.

## User Story 2: Move History
As a chess player, I want to see the list of moves played so far, so that I
can follow and review the game.

### Acceptance Criteria
1. Every accepted move is added to the history once, in order. Rejected moves
   and cancelled promotions are not added.
2. Moves are written in Standard Algebraic Notation (SAN):
   - Pieces use K, Q, R, B, N. Pawn moves show only the destination, e.g. `e4`.
   - Captures use `x`. A pawn capture starts with the pawn's file, e.g. `exd5`.
   - Castling is `O-O` (king side) or `O-O-O` (queen side).
   - Promotion adds `=` and the piece letter, e.g. `e8=Q`.
   - En passant is written as a normal pawn capture, e.g. `exd6`.
   - A move that gives check ends with `+`. A move that gives checkmate ends
     with `#`.
   - When two pieces of the same type and color could legally move to the
     same square, the notation adds the starting file, e.g. `Nbd2`. If the
     file is shared, it adds the starting rank, e.g. `R1e2`. If neither alone
     is enough, it adds both, e.g. `Qh4e1`.
3. The GUI shows the history next to the board, numbered in pairs:
   `1. e4 e5`, `2. Nf3 Nc6`. A White move with no Black reply yet is shown as
   `3. Bb5`.
4. The history panel scrolls to show the newest move.
5. The history stays visible after the game ends.
6. New Game clears the history.
7. Notation uses the English letters in both languages. All other new text,
   such as titles, time-control names, and the time-out result, is translated.

## Use Case 6: Play a Timed Game
- **Actor**: Player
- **Preconditions**: The application is on the start screen.
- **Main Flow**:
  1. Player chooses a time control and a language, then clicks
     **Start Game**.
  2. System shows the board and both clocks at the chosen time. No clock runs.
  3. White makes the first move (Use Case 3). System starts Black's clock.
  4. Each accepted move stops the mover's clock and starts the opponent's.
  5. The game ends by checkmate, stalemate, resignation, or agreed draw
     (Use Case 4). System stops both clocks.
- **Alternate Flows**:
  - 1a. Player chooses Untimed. System hides the clocks. Steps 3–4 do not
    apply, and the game cannot end on time.
  - 4a. The player to move reaches 0:00.
    1. System ends the game and shows "<other color> wins on time".
    2. System stops both clocks and ignores further clicks on the board.
  - 4b. The move is rejected or the promotion is cancelled. The same clock
    keeps running.
- **Postconditions**:
  - Both clocks are stopped and show the time left at the end.

## Use Case 7: Review the Move History
- **Actor**: Player
- **Preconditions**: A game has started.
- **Main Flow**:
  1. Player makes a move.
  2. System adds the move to the history in SAN and scrolls to it.
  3. Player reads the history at any time, including after the game ends.
- **Alternate Flows**:
  - 1a. The move is rejected. The history is unchanged.
  - 3a. Player starts a new game. System clears the history.
- **Postconditions**:
  - The history lists every accepted move in order.

## Out of Scope
- Increment and delay time controls (for example 5+3).
- Pausing the clock during a game.
- Undoing moves, and saving or loading games.
- Localized piece letters in notation.
- Draws by insufficient material, threefold repetition, and the fifty-move
  rule. These are tracked as separate enhancement tasks.
