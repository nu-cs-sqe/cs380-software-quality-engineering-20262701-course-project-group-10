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

## 2. Threefold repetition: `isThreefoldRepetition(List<PositionKey> positions)`

### Contract

`positions` holds one `PositionKey` per position reached in the game, oldest
first, **starting with the position before any move** (the starting position
counts as its first occurrence). `Game` adds one key after each accepted move.

- It returns `true` when the **newest** position occurs 3 or more times in the
  list, otherwise `false`. Occurrences do not need to be next to each other.
- Only the newest position is checked: the game ends the moment any position
  reaches 3, and that is always the position just reached.
- "Same position" is `PositionKey.equals`: same pieces, side to move, castling
  rights, and en passant target (see `PositionKey.md`).
- A null list throws `NullPointerException`. An empty list returns `false`.
- The draw is automatic. New Game clears the list and adds the new starting
  position.

### Inputs and outputs

Inputs: how many times the newest position occurs (1, 2, 3, 4); whether the
repeats are next to each other; whether a near-repeat differs only in castling
rights or en passant. Output: `true` or `false`.

### Catalog clues

**Counts**: occurrences of the newest position on 1..2 (no draw) and 3 and up
(draw), so the boundary is 2 vs 3. **Collections**: empty, one key, many keys.
**Cases**: a near-repeat that differs only in castling rights or only in en passant.
**Pointers**: null list.

All cases build keys directly with `PositionKey.builder` on hand-placed boards.
"A" and "B" are two different positions.

### Test cases

| ID | State of the system | Expected output | Implemented? |
| --- | --- | --- | --- |
| TR01 | Empty list | `false` | :white_check_mark: |
| TR02 | [A] (the starting position only) | `false` | :white_check_mark: |
| TR03 | [A, B, A] (newest seen twice) | `false` (one short) | :white_check_mark: |
| TR04 | [A, B, A, B, A] (newest seen 3 times) | `true` (exact boundary) | :white_check_mark: |
| TR05 | [A, A, A, A] (newest seen 4 times) | `true` (past the boundary) | :white_check_mark: |
| TR06 | [A, A, A, B] (an older position seen 3 times, newest once) | `false` (only the newest counts) | :white_check_mark: |
| TR07 | [A, B, A, B, A'] where A' is A plus one castling right | `false` (A' is a different position; A' seen once) | :white_check_mark: |
| TR08 | [A, B, A, B, A''] where A'' is A with an en passant target | `false` (A'' is a different position) | :white_check_mark: |
| TR09 | `null` list | `NullPointerException` | :white_check_mark: |
