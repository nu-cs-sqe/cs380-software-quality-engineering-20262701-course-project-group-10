# ClockText

Source: issue #68 and [the timer and history design](../design/timer-and-history.md).

`ClockText` turns a player's remaining milliseconds into the text on the clock
label. It contains no Swing code and keeps no state.

## Method under test: `format(long millis)`

### Contract

- The text is minutes, a colon, and seconds (`m:ss`). Seconds always have two
  digits. Minutes have no leading zero.
- Part of a second counts as a whole second, so `0:00` appears only when no time
  is left.
- Minutes are not limited to 59. There is no hours field.
- A clock never shows less than `0:00`, so a negative value is shown as `0:00`.

Issue #68 gives `09:59` as an example. The design shows minutes without a leading
zero (`9:59`), and this class follows the design.

### Inputs and outputs

Input: milliseconds left, as a `long`. Output: the clock text.

### Catalog clues

**Intervals**: negative, zero, positive. **Boundaries**: one whole second
(999, 1000, 1001), seconds from one digit to two (9 s, 10 s), one whole minute
(59000, 59001, 60000, 60001), minutes from one digit to two (599000, 599001), and
the longest time control (900000). `Long.MIN_VALUE` and `Long.MAX_VALUE` are the
ends of the type; rounding up must not overflow at `Long.MAX_VALUE`. The implicit
no-argument constructor has no parameters and is covered by every test.

### Test cases

| ID | State of the system | Expected output | Implemented? |
| --- | --- | --- | --- |
| CT01 | 0 | `0:00` | :white_check_mark: |
| CT02 | 1 | `0:01` (rounds up) | :white_check_mark: |
| CT03 | 999 | `0:01` (just below a whole second) | :white_check_mark: |
| CT04 | 1000 | `0:01` (exactly one second) | :white_check_mark: |
| CT05 | 1001 | `0:02` (just past one second) | :white_check_mark: |
| CT06 | 9000 | `0:09` (last one-digit second) | :white_check_mark: |
| CT07 | 10000 | `0:10` (first two-digit second) | :white_check_mark: |
| CT08 | 59000 | `0:59` (last whole second below a minute) | :white_check_mark: |
| CT09 | 59001 | `1:00` (rounding carries into the minute) | :white_check_mark: |
| CT10 | 60000 | `1:00` (exactly one minute) | :white_check_mark: |
| CT11 | 60001 | `1:01` | :white_check_mark: |
| CT12 | 599000 | `9:59` (last one-digit minute) | :white_check_mark: |
| CT13 | 599001 | `10:00` (first two-digit minute) | :white_check_mark: |
| CT14 | 900000 | `15:00` (longest time control) | :white_check_mark: |
| CT15 | 3600000 | `60:00` (one hour, no hours field) | :white_check_mark: |
| CT16 | -1 | `0:00` | :white_check_mark: |
| CT17 | `Long.MIN_VALUE` | `0:00` | :white_check_mark: |
| CT18 | `Long.MAX_VALUE` | `153722867280912:56` (no overflow) | :white_check_mark: |
