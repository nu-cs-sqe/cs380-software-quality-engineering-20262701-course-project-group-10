# MoveListText

Source: issue #68 and [the timer and history design](../design/timer-and-history.md).

`MoveListText` turns the move history into the numbered lines shown in the history
panel. It contains no Swing code, keeps no state, and does not change its input.

## Method under test: `lines(List<MoveRecord> history)`

### Contract

- Every two records make one line: the line number, a dot, a space, White's move,
  a space, Black's move (`1. e4 e5`).
- If the last record has no reply yet, its line has only White's move (`3. Bb5`),
  with no trailing space.
- Records are paired by their place in the list. Records 1 and 2 make line 1,
  records 3 and 4 make line 2, and so on. `Game` always starts with White and
  records moves in turn order, so piece colors are not checked.
- Each move is written by `NotationFormatter`, which has its own BVA. Suffixes and
  castling text appear unchanged.
- An empty history returns an empty list. A null history or a null record throws
  `NullPointerException`.

### Inputs and outputs

Inputs: the number of records, whether it is even or odd, and what kind of moves
the records hold. Output: a list of text lines, oldest first.

### Catalog clues

**Collections**: empty, one record, two records, many records. **Counts**: the line
number goes from one digit to two between 18 records (line 9) and 19 records
(line 10). **Cases**: last line has one move or two. **Pointers**: null history,
null record. The implicit no-argument constructor has no parameters and is covered
by every test.

All cases build `MoveRecord`s directly, so no board or `Game` is needed.

### Test cases

| ID | State of the system | Expected output | Implemented? |
| --- | --- | --- | --- |
| ML01 | Empty history | empty list | :white_check_mark: |
| ML02 | 1 record: e4 | `1. e4` (no trailing space) | :white_check_mark: |
| ML03 | 2 records: e4, e5 | `1. e4 e5` | :white_check_mark: |
| ML04 | 3 records: e4, e5, Nf3 | `1. e4 e5`, `2. Nf3` | :white_check_mark: |
| ML05 | 4 records: e4, e5, Nf3, Nc6 | `1. e4 e5`, `2. Nf3 Nc6` | :white_check_mark: |
| ML06 | 18 records | 9 lines; the last starts with `9. ` and has two moves | :white_check_mark: |
| ML07 | 19 records | 10 lines; the last starts with `10. ` and has one move | :white_check_mark: |
| ML08 | 2 records: king-side castling, then a queen move to h4 with checkmate | `1. O-O Qh4#` | :white_check_mark: |
| ML09 | `null` history | `NullPointerException` | :white_check_mark: |
| ML10 | A list whose only record is `null` | `NullPointerException` | :white_check_mark: |
