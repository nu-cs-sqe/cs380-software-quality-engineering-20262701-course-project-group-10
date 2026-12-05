# Timer and move history integration

## Move history

### Methods under test: `makeMove`, `getMoveHistory`, and `MoveListText.lines`

| ID | State of the system | Expected output | Implemented? |
| --- | --- | --- | --- |
| MHI01 | Play Fool's Mate from the starting position | History shows `1. f3 e5` and `2. g4 Qh4#`. | :white_check_mark: |
| MHI02 | White castles king-side and Black castles queen-side | Both rooks move and the history has one entry per castle. | :white_check_mark: |
| MHI03 | White captures en passant on d6 after Black plays d5 | d5 is empty and the capture appears as `exd6`. | :white_check_mark: |
| MHI04 | White promotes on a8 to a queen, rook, bishop, or knight | The chosen piece is on a8 and the history shows `a8=Q`, `a8=R`, `a8=B`, or `a8=N`. | :white_check_mark: |
| MHI05 | `Ra8` checks Black, who still has a legal reply | History shows `Ra8+` and the game continues. | :white_check_mark: |
| MHI06 | Knights on b1 and f1 can both reach d2; move the b1 knight | History shows `Nbd2`. | :white_check_mark: |
| MHI07 | Rooks on a1 and a3 can both reach a2; move the a1 rook | History shows `R1a2`. | :white_check_mark: |
| MHI08 | Queens on e4, h1, and h4 can reach e1; move the h4 queen | History shows `Qh4e1`. | :white_check_mark: |
| MHI09 | Black attempts an illegal reply to e4 and then plays e5 | The rejection adds nothing; the next legal reply completes `1. e4 e5`. | :white_check_mark: |
| MHI10 | Restart after two accepted moves and play d4 | `startNewGame()` empties the list; new history starts at `1. d4`. | :white_check_mark: |

## Chess clock

### Methods under test: `startNewGame`, `makeMove`, `requiresPromotion`, `checkTime`, and `getRemainingMillis`

| ID | State of the system | Expected output | Implemented? |
| --- | --- | --- | --- |
| CTI01 | Wait before the first move, then play e4 and e5 | No time is spent before e4. Only Black's clock runs after e4, and only White's after e5. | :white_check_mark: |
| CTI02 | Black attempts an illegal reply to e4 | Black remains on turn and Black's clock keeps running. | :white_check_mark: |
| CTI03 | White checks for promotion on a8 and makes no choice | White stays on turn and White's clock keeps running. | :white_check_mark: |
| CTI04 | Black has 1 ms left, then reaches 0 ms and tries to move | At 1 ms the game continues. At 0 ms White wins on time, the clock stops, and the move is rejected. | :white_check_mark: |
| CTI05 | Black delivers mate after spending 1 second | Black's elapsed second is deducted and both totals stop changing. | :white_check_mark: |
| CTI06 | White produces stalemate after spending 1 second | White's elapsed second is deducted and both totals stop changing. | :white_check_mark: |
| CTI07 | Black calls `resign` while Black's clock is running | The result is resignation and both totals stop changing. | :white_check_mark: |
| CTI08 | Players call `agreeDraw` while Black's clock is running | The result is an agreed draw and both totals stop changing. | :white_check_mark: |
| CTI09 | Restart after a timed game ends on time | New Game clears the result, keeps the chosen control, and refills both clocks without starting them. | :white_check_mark: |
| CTI10 | Advance time past five minutes during an untimed game | The next legal move is accepted and the game continues. | :white_check_mark: |

## Time-out and move history

### Methods under test: `makeMove`, `getMoveHistory`, and `MoveListText.lines`

| ID | State of the system | Expected output | Implemented? |
| --- | --- | --- | --- |
| TGI01 | Play e4, e5, and Nf3; Black's time reaches zero before Nc6 | White wins on time. Nc6 is rejected, the knight stays on b8, and the history is still `1. e4 e5`, `2. Nf3`. | :white_check_mark: |
