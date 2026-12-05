# MoveRecord and Builder

Source: [design PR #75](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/75), issue #67. Clock/GUI work remains with its assigned tasks.

## Contract and catalog analysis (steps 1-3)

`builder(Piece, Position, Position)` rejects each missing required reference.
Optional captured/promotion/castling facts start empty; setters reject null rather
than clear them. Only Q/R/B/N are valid promotion choices. Boolean facts are
independent; the formatter gives mate priority over check. `otherOrigins` accepts
zero, one or many positions, copies the list, rejects null lists/elements, and
returns an unmodifiable list. All setters are fluent; reusing a builder cannot
change previous records. Piece/Position are already immutable.

Catalog clues: Pointers (null/real references), Cases (piece, promotion and
castling enum values), Boolean (each flag and all check/mate combinations),
Collections (empty/one/many, aliasing, order), and object equality (same immutable
references). Position rejects out-of-board coordinates before record construction.
The private record constructor has no independent public input path.

## Step 4: cases

| ID | Public methods / state | Expected output | Implemented? |
| --- | --- | --- | --- |
| MR01 | builder(piece,from,to), build(), all getters: white pawn e2-e4 | same immutable references; optionals/list empty; flags false | yes |
| MR02 | builder: null piece, otherwise valid | NullPointerException | yes |
| MR03 | builder: null from, otherwise valid | NullPointerException | yes |
| MR04 | builder: null to, otherwise valid | NullPointerException | yes |
| MR05 | captured(black pawn), build, getCaptured twice; setter returns builder | same captured reference, required facts unchanged | yes |
| MR06 | captured(null) | NullPointerException | yes |
| MR07 | promotion: QUEEN, ROOK, BISHOP, KNIGHT | matching Optional; fluent setter | yes |
| MR08 | promotion: KING, PAWN, null | IllegalArgumentException for K/P; NPE for null | yes |
| MR09 | castling: KING_SIDE, QUEEN_SIDE, null | matching Optional for both; fluent setter; NPE for null | yes |
| MR10 | enPassant false and true | exact boolean retained; fluent setter | yes |
| MR11 | check/checkmate false/false, false/true, true/false, true/true | both facts retained independently; fluent setters | yes |
| MR12 | otherOrigins: empty, one, multiple; change input after setter; mutate returned list | snapshot/order retained; returned list unmodifiable | yes |
| MR13 | otherOrigins: null list, list containing null | NullPointerException | yes |
| MR14 | reuse Builder after build; change optional facts, flags and origins | earlier record unchanged; new record reflects new values | yes |
