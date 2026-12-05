# ChessClock

Source: issue #66 and [the timer and history design](../design/timer-and-history.md).

`ChessClock` keeps each player's remaining time and knows which clock is running.
It never reads the system time itself: it calls the `LongSupplier` it was given.
Tests pass a fake time source that they move forward by hand, so no test waits.

## Contract

- `ChessClock(LongSupplier nowMillis)`: a new clock is untimed, nothing runs, and
  both players show 0. A null time source throws `NullPointerException`.
- `reset(TimeControl control)`: both players get the control's starting time and
  nothing runs. This also stops a running clock. For `UNTIMED`, both players show
  0. A null control throws `NullPointerException`.
- `start(Color player)`: the running side's time so far is taken off its total,
  then `player`'s clock runs. Starting the side that is already running loses no
  time. A null player throws `NullPointerException`.
- `stop()`: the running side's time so far is taken off its total, then nothing
  runs. With nothing running it changes nothing.
- `getRemainingMillis(Color player)`: the player's total, minus the time since
  their clock started if it is running. Never below 0. Untimed games always show 0.
  A null player throws `NullPointerException`.
- `getRunning()`: the running player, or empty.
- `hasRunOut(Color player)`: `true` when a timed player's remaining time is 0.
  Always `false` when untimed. A null player throws `NullPointerException`.
- `getTimeControl()`: the control from the last `reset`, or `UNTIMED` for a new clock.
- If the time source goes backwards (the computer clock is set back), that counts
  as no time passing, so no player gains time.

## Catalog clues

**Intervals**: remaining time on 0 (run out) and 1 or more (not run out), so the
boundary is 1 ms left vs exactly at the limit vs 1 ms past it. **Cases**: each
`TimeControl`; which player runs (none, White, Black). **Boolean**: running or not;
timed or untimed. **Pointers**: null time source, control and player. **Order**:
start, switch, stop, reset in sequence; switching at the last moment.

All cases use 5 minutes (300000 ms) unless they say otherwise. "Advance" means the
test moves its fake time source forward.

## Test cases

| ID | State of the system | Expected output | Implemented? |
| --- | --- | --- | --- |
| CK01 | New clock | `UNTIMED`; nothing running; both show 0; neither has run out | :white_check_mark: |
| CK02 | `new ChessClock(null)` | `NullPointerException` | :white_check_mark: |
| CK03 | `reset(FIVE_MINUTES)` | both show 300000; nothing running; `getTimeControl()` is `FIVE_MINUTES` | :white_check_mark: |
| CK04 | `reset(TEN_MINUTES)`, then `reset(FIFTEEN_MINUTES)` | 600000 each, then 900000 each; control follows the last reset | :white_check_mark: |
| CK05 | `reset(null)` | `NullPointerException` | :white_check_mark: |
| CK06 | `start(WHITE)`, advance 1000 | White 299000, Black 300000; running White | :white_check_mark: |
| CK07 | `start(WHITE)`, advance 1000, `start(BLACK)`, advance 2000 | White 299000, Black 298000; running Black | :white_check_mark: |
| CK08 | `start(WHITE)`, advance 1000, `stop()`, advance 5000 | White 299000; nothing running | :white_check_mark: |
| CK09 | `stop()` with nothing running | both still 300000; nothing running | :white_check_mark: |
| CK10 | `start(WHITE)`, advance 1000, `start(WHITE)`, advance 1000 | White 298000 (restarting loses no time) | :white_check_mark: |
| CK11 | `start(WHITE)`, advance 299999 | White 1; White has not run out | :white_check_mark: |
| CK12 | `start(WHITE)`, advance 300000 | White 0; White has run out; Black has not | :white_check_mark: |
| CK13 | `start(WHITE)`, advance 300001 | White 0 (never below 0); White has run out | :white_check_mark: |
| CK14 | `start(WHITE)`, advance 299999, `start(BLACK)`, advance 300000 | White stays 1 and has not run out; Black has run out | :white_check_mark: |
| CK15 | `start(WHITE)`, advance 1000, `reset(TEN_MINUTES)` | both 600000; nothing running | :white_check_mark: |
| CK16 | `reset(UNTIMED)`, `start(WHITE)`, advance 900000 | White 0; running White; neither has run out | :white_check_mark: |
| CK17 | `start(WHITE)`, time source goes back 1000 | White 300000 (no time gained) | :white_check_mark: |
| CK18 | `start(null)`, `getRemainingMillis(null)`, `hasRunOut(null)` | `NullPointerException` for each | :white_check_mark: |
