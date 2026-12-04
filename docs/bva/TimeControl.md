# TimeControl

Source: issue #66 and [the timer and history design](../design/timer-and-history.md).

`TimeControl` is an enum, but it has methods, so it is tested instead of excluded
from coverage. It lists the time controls a player can choose before a game.

## Contract

- The values are `UNTIMED`, `FIVE_MINUTES`, `TEN_MINUTES` and `FIFTEEN_MINUTES`, in
  that order. `UNTIMED` comes first because it is the default on the start screen.
- `isTimed()` is `false` for `UNTIMED` and `true` for the other three.
- `getStartingMillis()` gives each player's starting time: 300000, 600000 and
  900000 milliseconds. `UNTIMED` has no starting time, so it throws
  `IllegalStateException`.

## Catalog clues

**Cases**: each of the four values. **Boolean**: timed or untimed. **Collections**:
the list of values and its order. There are no number inputs, so the boundaries are
the cases themselves.

## Method under test: `isTimed()`

| ID | State of the system | Expected output | Implemented? |
| --- | --- | --- | --- |
| TC01 | `UNTIMED` | `false` | :white_check_mark: |
| TC02 | `FIVE_MINUTES`, `TEN_MINUTES`, `FIFTEEN_MINUTES` | `true` for each | :white_check_mark: |

## Method under test: `getStartingMillis()`

| ID | State of the system | Expected output | Implemented? |
| --- | --- | --- | --- |
| TC03 | `FIVE_MINUTES` | 300000 | :white_check_mark: |
| TC04 | `TEN_MINUTES` | 600000 | :white_check_mark: |
| TC05 | `FIFTEEN_MINUTES` | 900000 | :white_check_mark: |
| TC06 | `UNTIMED` | `IllegalStateException` | :white_check_mark: |

## Method under test: `values()`

| ID | State of the system | Expected output | Implemented? |
| --- | --- | --- | --- |
| TC07 | all values | `UNTIMED`, `FIVE_MINUTES`, `TEN_MINUTES`, `FIFTEEN_MINUTES`, in that order | :white_check_mark: |
