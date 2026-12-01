# DrawRules

Source: issue #74 (threefold repetition and the fifty-move rule).

`DrawRules` holds the automatic draw rules that depend on what happened earlier in
the game. It keeps no state and never reads or changes the board, so each rule is
tested on its own with hand-built inputs. `Game` calls it after each accepted move
(wired in later in #74).

## 1. Fifty-move rule: `isFiftyMoveDraw(List<MoveRecord> history)`

### Contract

The game is drawn once **100 half-moves in a row** (50 by each player) have had no
capture and no pawn move. A half-move is one `MoveRecord`.

- The count is the number of records **after the most recent reset**. A record
  resets the count when its piece is a pawn, or when `getCaptured()` holds a piece.
- It returns `true` when that count is 100 or more, otherwise `false`.
- Only the **current** run counts: an earlier run of 100 that was later broken by a
  reset does not make the game drawn.
- En passant and promotion are pawn moves, so both reset. Castling is a king move
  with no capture, so it counts like any other quiet move.
- A null history throws `NullPointerException`. An empty history is a new game and
  returns `false`.

The draw is automatic (no player claim), as the issue requires. New Game clears the
move history, which resets this rule with no extra code.

### Inputs and outputs

Inputs: the length of the trailing run of quiet half-moves; what the last reset
was (pawn move, capture, or none); where the reset sits (the newest record, or
earlier). Output: `true` or `false`.

### Catalog clues

**Counts / intervals**: the trailing run of quiet half-moves on 0..99 (no draw)
and 100 and up (draw), so the boundary is 99 vs 100. **Cases**: the reset is a
pawn move or a capture by another piece; no reset at all. **Collections**: empty
history, one record, many records. **Pointers**: null history.

All cases build `MoveRecord`s directly with `MoveRecord.builder`, so no board or
`Game` is needed. A "quiet move" is a knight move with no capture.

### Test cases

| ID | State of the system | Expected output | Implemented? |
| --- | --- | --- | --- |
| FM01 | Empty history | `false` | :white_check_mark: |
| FM02 | 99 quiet moves | `false` (one short) | :white_check_mark: |
| FM03 | 100 quiet moves | `true` (exact boundary) | :white_check_mark: |
| FM04 | 101 quiet moves | `true` (past the boundary) | :white_check_mark: |
| FM05 | One pawn move, then 99 quiet moves | `false` (the run restarts after the pawn move) | :white_check_mark: |
| FM06 | One pawn move, then 100 quiet moves | `true` | :white_check_mark: |
| FM07 | One capture by a knight, then 99 quiet moves | `false` (a capture resets the run) | :white_check_mark: |
| FM08 | One capture by a knight, then 100 quiet moves | `true` | :white_check_mark: |
| FM09 | 99 quiet moves, then a pawn move as the 100th | `false` (a reset on the newest record) | :white_check_mark: |
| FM10 | 99 quiet moves, then a capture by a knight as the 100th | `false` (a reset on the newest record) | :white_check_mark: |
| FM11 | 100 quiet moves, then a pawn move, then 5 quiet moves | `false` (only the current run counts) | :white_check_mark: |
| FM12 | `null` history | `NullPointerException` | :white_check_mark: |
