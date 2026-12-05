# PositionKey

Source: issue #74 (threefold repetition).

## Contract

A `PositionKey` is an immutable snapshot of everything that makes two chess
positions "the same" for threefold repetition:
- the piece type and color on each of the 64 squares;
- the side to move;
- the four castling rights (each color, king side and queen side);
- the en passant target square, if an en passant capture is possible.

It is built the same way as `MoveRecord`:
`PositionKey.builder(board, sideToMove).castlingRight(color, side).enPassantTarget(square).build()`.
A new builder has no castling rights and no en passant target.

- **Snapshot:** the key copies the board's contents when it is built. Moving pieces
  on the board afterwards does not change the key.
- **Equality:** two keys are equal exactly when all four parts above are equal.
  `Piece` has no `equals`, so squares are compared by piece type and color.
  `hashCode` agrees with `equals`.
- **En passant (strict rule):** the key only records a target when an en passant
  capture is actually legal for the side to move. `Game` decides that when it
  builds the key (issue #74, later step). After a two-square pawn advance with no
  enemy pawn able to capture, the target is left empty, so the position still
  repeats an earlier one, as FIDE requires.
- Null board, side to move, color, castling side, or target square throws
  `NullPointerException`.

## Inputs and outputs

Inputs: the board contents, side to move, castling rights, and en passant target,
for two keys being compared; changes to the board after building. Outputs:
`equals` and `hashCode`.

## Catalog clues

**Cases**: side to move (`WHITE`, `BLACK`); each of the four castling rights; en
passant target absent, present, or a different square; a square that differs by
piece type, piece color, or empty vs occupied. **Intervals**: the first (a1) and
last (h8) squares of the board. **Pointers**: null inputs; `equals(null)` and
another type. **Aliasing**: changing the board after the key is built.

## Test cases

| ID | State of the system | Expected output | Implemented? |
| --- | --- | --- | --- |
| PK01 | Two keys from two boards with the same pieces, White to move, no rights, no target | Equal, same `hashCode` | :white_check_mark: |
| PK02 | Same pieces; one key White to move, the other Black | Not equal | :white_check_mark: |
| PK03 | Same, except a1 holds a White rook in one and is empty in the other | Not equal (first square) | :white_check_mark: |
| PK04 | Same, except h8 holds a Black rook in one and is empty in the other | Not equal (last square) | :white_check_mark: |
| PK05 | Same, except e4 holds a White knight in one and a Black knight in the other | Not equal (piece color) | :white_check_mark: |
| PK06 | Same, except e4 holds a White knight in one and a White bishop in the other | Not equal (piece type) | :white_check_mark: |
| PK07 | Same, except only one key has White king-side castling | Not equal | :white_check_mark: |
| PK08 | Same, except only one key has White queen-side castling | Not equal | :white_check_mark: |
| PK09 | Same, except only one key has Black king-side castling | Not equal | :white_check_mark: |
| PK10 | Same, except only one key has Black queen-side castling | Not equal | :white_check_mark: |
| PK11 | Same, except only one key has en passant target d6 | Not equal | :white_check_mark: |
| PK12 | Same, except targets d6 and e6 | Not equal | :white_check_mark: |
| PK13 | Build a key, then move a piece on the board | Key still equals one built from the original contents | :white_check_mark: |
| PK14 | `equals(null)`, `equals` a non-key object, `equals` itself | `false`, `false`, `true` | :white_check_mark: |
| PK15 | Null board; null side to move; `castlingRight(null, KING_SIDE)`; `castlingRight(WHITE, null)`; `enPassantTarget(null)` | `NullPointerException` for each | :white_check_mark: |
| PK16 | Same, except one key has White king-side castling and the other White queen-side | Not equal (which right, not just whether there is one) | :white_check_mark: |
| PK17 | The two keys from PK12 (targets d6 and e6) | Different `hashCode` values (a constant hash would be legal but useless in hash-based collections) | :white_check_mark: |
