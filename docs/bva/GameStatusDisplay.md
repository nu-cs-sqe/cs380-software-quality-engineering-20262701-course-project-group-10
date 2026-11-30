# Game status display

## Status label (Issue #72)

| ID | Game state | Expected label |
| --- | --- | --- |
| GS01 | Checkmate, stalemate, resignation, or agreed draw | The result in English or Spanish, with the winner when applicable. |
| GS02 | Game in progress, player to move in check or not in check | The current turn, with the check indicator only when in check. |
| GS03 | The game has not started | The current turn with no check indicator; the board is not queried for check. |

## Result dialog (Issue #78)

| ID | Game state across refreshes | Expected result |
| --- | --- | --- |
| GS04 | In progress, then finished, then still finished | Show the dialog only on the first finished refresh. |
| GS05 | Finished, then New Game, then finished again | Show one result per game. |
