# NotationFormatter

Source: [design PR #75](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/75), issue #67. Clock/GUI work remains with its assigned tasks.

## Contract and catalog analysis (steps 1-3)

Method under test: `format(MoveRecord)`. The formatter is stateless, returns SAN
without changing its input, and does not check move legality. Game supplies legal
facts. Pawn capture includes en passant. English piece letters are used for both
colors and locales. Checkmate wins over check when both flags are true.

Catalog clues: Cases (all pieces, castling sides and promotions), Boolean (capture,
en passant, check/mate), Intervals (files/ranks 0 and 7, rendered a/h and 1/8),
Collections (zero/one/multiple other origins), and Pointers (null record). For
other origins use different file, shared file, shared rank and conflicts on both.
Changing the order of origins must not change notation. Off-board positions are
CAN'T SET because Position rejects them before formatting. Its implicit no-arg
constructor has no parameters; every formatter test also covers construction.

## Step 4: cases

| ID | Public methods / state | Expected output | Implemented? |
| --- | --- | --- | --- |
| NF01 | white/black quiet pawns; a1, h8 and middle destinations | destination only; a1/h8 bounds supported | yes |
| NF02 | knight g1-f3 | Nf3 | yes |
| NF03 | K, Q, R, B, N quiet moves in both colors | English piece letter and destination | yes |
| NF04 | pawn captures from a/h files and both colors | source file + x + destination | yes |
| NF05 | other-piece captures | piece letter + x + destination | yes |
| NF06 | en passant marked, with captured pawn present or absent in synthetic record | normal pawn capture, no e.p. suffix | yes |
| NF07 | both castling sides, quiet/check/mate/both flags | O-O or O-O-O with at most one suffix | yes |
| NF08 | all four promotions; quiet/capture; check and mate | pawn notation + =Q/R/B/N and proper suffix | yes |
| NF09 | no check, check only, mate only, both flags | empty suffix, +, #, # | yes |
| NF10 | one/multiple alternatives with different file, including shared rank | file disambiguation, e.g. Nbd2 | yes |
| NF11 | alternative shares file but not rank | rank disambiguation, e.g. R1e2 | yes |
| NF12 | alternatives share source file and source rank; reordered origins | full disambiguation, e.g. Qh4e1, independent of list order | yes |
| NF13 | format(null) | NullPointerException | yes |
| NF14 | pawn/king with synthetic otherOrigins | no disambiguation | yes |
| NF15 | ambiguous piece capture | piece + hint + x + destination | yes |
