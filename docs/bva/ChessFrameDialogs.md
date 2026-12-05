# ChessFrame dialogs

### Methods under test: `tick`, `showIllegalMove`, and `offerDraw`

| ID | State of the system | Expected output | Implemented? |
| --- | --- | --- | --- |
| DG01 | Black reaches `0:00` with the illegal-move warning open. | White wins on time immediately. The result appears once after the warning closes. | :white_check_mark: |
| DG02 | Black declines a draw before the deadline and reaches `0:00` while the decline notice is open. | White wins on time immediately. The result appears once after the notice closes. | :white_check_mark: |
| DG03 | Black declines a draw at `0:00` before the timer handles the deadline. | The result appears once. No decline notice appears. | :white_check_mark: |
| DG04 | Black declines a draw with time remaining. | The decline notice appears, Black's clock stays on, and the game continues. | :white_check_mark: |
