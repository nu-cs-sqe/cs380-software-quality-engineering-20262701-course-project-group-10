# Game status display

## Status label (Issue #72)

| ID | Game state | Expected label |
| --- | --- | --- |
| GS01 | Any terminal status, including time-out and the automatic draws | The result in English or Spanish, with the winner when applicable. |
| GS02 | Game in progress, player to move in check or not in check | The current turn, with the check indicator only when in check. |
| GS03 | The game has not started | The current turn with no check indicator; the board is not queried for check. |
