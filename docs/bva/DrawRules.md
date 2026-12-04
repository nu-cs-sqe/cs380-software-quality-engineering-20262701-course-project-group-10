# DrawRules

Source: issue #74 (threefold repetition and the fifty-move rule) and issue #73
(insufficient material).

`DrawRules` keeps no state. Historical rules inspect move/position lists; material
rules read the board. No rule changes its inputs. Game evaluates these rules after
each accepted move, preserving checkmate and stalemate precedence.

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

## Insufficient material (issue #73)

### Contract and catalog analysis

`isInsufficientMaterial(Board)` is read-only and returns true for exactly these
supported patterns, with one king per side: K vs K, K+B vs K, K+N vs K, and K+B vs
K+B with one bishop per side and both bishops on the same square color. Either
side may own the single minor. Other arrangements conservatively return false;
this is the ticket's finite rule set, not a general solver for all dead positions.
Missing/duplicate kings return false; null board throws NullPointerException.

`hasOnlyKing(Board, Color)` checks one side: exactly one own king and no other own
piece. Opponent material does not change that answer. Null arguments throw NPE;
empty sides or duplicate own kings return false. This narrowly named helper does
not claim that every non-lone-king side can checkmate.

Catalog clues: Cases (all six piece types, both owners), Counts (0/1/2/>2 material;
0/1/>1 kings), Boolean (same-square-color true/false), Pointers (null/real Board and
color), Intervals (file/rank 0 and 7), Collections (empty/small/full board), and
object equality (queries retain all references). Bishops use (file+rank) modulo 2;
piece color and square color are distinct. Board coordinates outside 0..7 are
CAN'T SET here because Position rejects them first.

### Clock integration

The clock task is not merged. Its Game.checkTime implementation can use
`drawRules.isInsufficientMaterial(board)` for the supported global patterns and
`drawRules.hasOnlyKing(board, potentialWinner)` for the ticket's lone-king timeout
draw. A side with a lone king cannot win on time merely because its opponent has
material. No clock, TIMEOUT status, or fake timer is added in this task. Real clock
integration tests remain with the clock task; predicate tests cover its inputs now.

| ID | Public methods / state | Expected output | Implemented? |
| --- | --- | --- | --- |
| IM01 | isInsufficientMaterial: white Ka1, black Kh8 | true; unchanged | yes |
| IM02 | isInsufficientMaterial: add exactly one bishop, either owner; corner/interior positions | true; unchanged | yes |
| IM03 | isInsufficientMaterial: add exactly one knight, either owner | true; unchanged | yes |
| IM04 | isInsufficientMaterial: one bishop per side, both on parity 0 squares | true; unchanged | yes |
| IM05 | isInsufficientMaterial: one bishop per side, both on parity 1 squares; swapped owners | true; unchanged | yes |
| IM06 | isInsufficientMaterial: bishops on opposite square colors, either owner order | false; unchanged | yes |
| IM07 | isInsufficientMaterial: same-color square bishops belonging to the same player | false; outside the four automatic patterns | yes |
| IM08 | isInsufficientMaterial: a rook or queen for either player | false | yes |
| IM09 | isInsufficientMaterial: a pawn for either player, including edge ranks | false | yes |
| IM10 | isInsufficientMaterial: two knights on one side, one knight per side, bishop+knight in both scan orders | false | yes |
| IM11 | isInsufficientMaterial: more than two non-king pieces; full board | false | yes |
| IM12 | isInsufficientMaterial: null Board | NullPointerException | yes |
| IM13 | isInsufficientMaterial: empty board, missing either king, duplicate king on either side | false; malformed boards are not declared draws | yes |
| IM14 | isInsufficientMaterial: same bishop color depends on both file and rank, both parity classes | true for matching parity; false otherwise | yes |
| IM15 | hasOnlyKing: either color has one king and no own non-king pieces; opponent has rook/queen/pawn | true for the lone-king side; false for the armed side | yes |
| IM16 | hasOnlyKing: selected player has bishop, knight, pawn, rook or queen | false | yes |
| IM17 | hasOnlyKing: empty side, two own kings, null board, null color | false for empty/duplicate king; NPE for null input | yes |
| IM18 | both predicates: repeated calls and square endpoints | same result; all 64 piece references unchanged | yes |
