# Design: Chess Clock and Move History

Requirements: [docs/requirements/timer-and-history.md](../requirements/timer-and-history.md)
Builds on: [docs/design/game-end-conditions.md](game-end-conditions.md)

## Goals
- Keep timing and notation rules in `domain`, so they are unit tested without
  Swing or real waiting.
- Add both features through the existing `Game.commit` step, so every accepted
  move updates the clock and the history exactly once.
- Keep the GUI as a reader: it asks `Game` for the clocks and the history and
  only formats and draws them.

## Classes

| Class | Change | Responsibility |
| --- | --- | --- |
| `TimeControl` | **New** enum | `UNTIMED`, `FIVE_MINUTES`, `TEN_MINUTES`, `FIFTEEN_MINUTES`. Each value knows its starting time in milliseconds; `UNTIMED` has none. |
| `ChessClock` | **New** | Remaining time per player, which clock is running, and whether a player has run out. Reads the current time from an injected `LongSupplier`. |
| `CastlingSide` | **New** enum | `KING_SIDE`, `QUEEN_SIDE`. Used by `MoveRecord`. |
| `MoveRecord` | **New** | Immutable facts about one accepted move: what moved, where, what was captured, special moves, and whether it gave check or checkmate. |
| `NotationFormatter` | **New** | Turns one `MoveRecord` into Standard Algebraic Notation. Stateless. |
| `GameStatus` | **Change** | Adds `TIMEOUT`. |
| `Game` | **Change** | Owns a `ChessClock` and the move history. Updates both in `commit`. Ends the game on time-out. |
| `ClockText` | **New** (`ui`) | Formats remaining milliseconds as `m:ss`. No Swing code, so it is unit tested. |
| `MoveListText` | **New** (`ui`) | Builds the numbered lines (`1. e4 e5`) from the history using `NotationFormatter`. No Swing code. |
| `ChessFrame` | **Change** (view) | Time-control choice on the start screen, clock labels, history panel, a `javax.swing.Timer` tick, and the time-out result. |
| `BoardPanel`, `Main` | **Change** (view) | Pass the new callbacks and build `Game` with a real clock. |

## Shared signatures

Everyone codes against these. Each task stubs or mocks the parts it does not
own in its own branch.

```java
public enum TimeControl {
    UNTIMED, FIVE_MINUTES, TEN_MINUTES, FIFTEEN_MINUTES;
    public boolean isTimed();
    public long getStartingMillis();   // throws IllegalStateException for UNTIMED
}

public class ChessClock {
    public ChessClock(LongSupplier nowMillis);
    public void reset(TimeControl control);          // both clocks full, nothing running
    public void start(Color player);                 // stops the other side and starts this one
    public void stop();                              // nothing running
    public long getRemainingMillis(Color player);    // never below 0
    public Optional<Color> getRunning();
    public boolean hasRunOut(Color player);          // always false when untimed
    public TimeControl getTimeControl();
}

public final class MoveRecord {
    public static Builder builder(Piece piece, Position from, Position to);
    public Piece getPiece();
    public Position getFrom();
    public Position getTo();
    public Optional<Piece> getCaptured();
    public Optional<PieceType> getPromotion();
    public Optional<CastlingSide> getCastling();    // KING_SIDE or QUEEN_SIDE
    public boolean isEnPassant();
    public boolean isCheck();
    public boolean isCheckmate();
    public List<Position> getOtherOrigins();        // see "Disambiguation"
}

public class NotationFormatter {
    public String format(MoveRecord move);
}
```

`Game` additions:

- `Game(Board board)` keeps working and uses an untimed clock built on
  `System::currentTimeMillis`.
- `Game(Board board, ChessClock clock)` for tests and for `Main`.
- `startNewGame(TimeControl control)` starts a game with that control.
  `startNewGame()` keeps the current control, so **New Game** reuses it.
- `checkTime()` ends the game with `TIMEOUT` if the player to move has run out.
  It does nothing when the game is over or untimed.
- `getRemainingMillis(Color player)` and `getTimeControl()` for the GUI.
- `getMoveHistory(): List<MoveRecord>` returns an unmodifiable copy.

`ui` additions:

- `ClockText.format(long millis): String`
- `MoveListText.lines(List<MoveRecord> history): List<String>`

## Chess clock

### Time source
`ChessClock` never calls `System.currentTimeMillis()` itself. It receives a
`LongSupplier`. Production code passes `System::currentTimeMillis`. Tests pass
a fake that they move forward by hand, so no test sleeps or depends on the
machine's speed.

### How time is kept
The clock stores each player's remaining time and, for the running side, the
time it started. `getRemainingMillis` subtracts the time since then for the
running side and returns at least 0. `start` and `stop` first fold the elapsed
time into the running side's total.

### When the clocks run

| Event in `Game` | Clock call |
| --- | --- |
| `startNewGame(control)` | `reset(control)`. Nothing runs. |
| White's first accepted move | `start(BLACK)` |
| Any later accepted move | `start(opponent of mover)` |
| Rejected move, cancelled promotion, declined draw | none |
| Checkmate, stalemate, resignation, agreed draw, time-out | `stop()` |

Untimed games still call the same methods. `hasRunOut` is always `false`, and
the GUI hides the clocks.

### Time-out
Time passes without any call into `Game`, so something has to look:
1. The GUI's `javax.swing.Timer` calls `game.checkTime()` about every 200 ms,
   then repaints the clocks.
2. `makeMove`, `resign`, and `agreeDraw` call `checkTime()` first. If the
   player's time has already run out, the game ends on time and the action is
   rejected with `MoveError.GAME_OVER`. A move arriving after 0:00 never counts.

`checkTime()` sets `TIMEOUT`, makes the other player the winner, and stops the
clock. The insufficient-material enhancement supplies two read-only `DrawRules`
predicates for the clock task: `isInsufficientMaterial(board)` checks the supported
global patterns, and `hasOnlyKing(board, potentialWinner)` checks whether the player
who would win on time has only a king. Either result makes the time-out a draw
with `GameStatus.INSUFFICIENT_MATERIAL` and no winner. Check the potential winner,
not the player whose time expired. The lone-king helper is not a general solver
for every position in which checkmate is impossible. The clock task must add the
actual time-out integration and its tests.

## Move history

### Order inside `commit`
Both features add one step to the end of `commit`. To avoid merge conflicts,
the steps are fixed in this order:

1. Copy the trial board into the real board.
2. Update castling rights and the last move.
3. Pass the turn.
4. Update the status (checkmate or stalemate).
5. **Record the move** (Move History task). The status from step 4 tells it
   whether the move gave check or checkmate.
6. **Update the clock** (Chess Clock task): `stop()` if the game is over,
   otherwise `start(currentPlayer)`.

### What is recorded
`trialMove` already knows whether the move is castling or en passant. `commit`
receives these facts along with the trial board, so `MoveRecord` is built
from what the move flow decided, not worked out again.

The captured piece is the piece on `to` before the move, or for en passant
the pawn removed from beside the moving pawn.

### Disambiguation
`getOtherOrigins()` lists the squares of other pieces with the same type and
color that could also legally move to `to`. `Game` finds them before the move
by calling `trialMove` from each such square, the same way `hasAnyLegalMove`
does. Pawns and kings never need this.

`NotationFormatter` then chooses:

| Other origins | Added to the notation |
| --- | --- |
| none | nothing |
| none share the moving piece's file | file, e.g. `Nbd2` |
| some share the file, none share the rank | rank, e.g. `R1e2` |
| some share the file and some share the rank | file and rank, e.g. `Qh4e1` |

Keeping legality in `Game` and the letters in `NotationFormatter` means the
formatter can be tested with hand-built records and no board.

### Notation rules (`NotationFormatter`)
| Move | Format | Example |
| --- | --- | --- |
| Castling | `O-O` / `O-O-O`, then `+` or `#` | `O-O-O+` |
| Pawn, no capture | destination | `e4` |
| Pawn capture (incl. en passant) | from-file, `x`, destination | `exd6` |
| Promotion | pawn notation, `=`, piece letter | `exd8=N+` |
| Other pieces | letter, disambiguation, `x` if capture, destination | `Nbxd2` |
| Check / checkmate | suffix `+` / `#` (never both) | `Qh4#` |

Files are `a`–`h` and ranks are `1`–`8` (file index + `'a'`, rank index + 1).

## GUI

- **Start screen:** a time-control combo box below the language choice.
  **Start Game** calls `game.startNewGame(selectedControl)`.
- **Clocks:** two labels above and below the board, Black on top. The running
  clock is shown in bold. Hidden when untimed.
- **Tick:** one `javax.swing.Timer` started with the frame. Each tick calls
  `game.checkTime()`, refreshes the clock labels with `ClockText`, and if the
  game just ended, shows the result dialog once.
- **History:** a `JList` in a `JScrollPane` to the right of the board, filled
  from `MoveListText.lines(game.getMoveHistory())` after every move, and
  scrolled to the last line.
- **Text:** new keys in both bundles: `start.timeControl`,
  `timeControl.UNTIMED`, `timeControl.FIVE_MINUTES`, `timeControl.TEN_MINUTES`,
  `timeControl.FIFTEEN_MINUTES`, `history.title`, and
  `result.TIMEOUT={0} wins on time.`

### `ClockText.format`
Shows `m:ss`, rounding up to the next whole second, so `0:00` appears only
when time has really run out. Examples: 0 → `0:00`, 1 → `0:01`, 1000 → `0:01`,
1001 → `0:02`, 60000 → `1:00`, 900000 → `15:00`.

## Design decisions
- **The clock reads time from a `LongSupplier`.** Tests control time exactly
  and run instantly. This is the main thing that makes the clock testable.
- **`Game` owns the clock instead of the GUI.** Time-out is a game result like
  checkmate, and moves after 0:00 must be rejected by the domain, not only
  hidden by the GUI.
- **No clock runs before White's first move.** Players are not penalised for
  reading the start screen. This matches common online chess sites.
- **Time-out is checked on demand, not by a background thread in `Game`.**
  `Game` stays single-threaded. The Swing timer and every action call
  `checkTime()`.
- **`MoveRecord` stores facts, not text.** The same record can be formatted in
  other notations later, and tests can check the facts directly.
- **`Game` finds other origins, `NotationFormatter` chooses letters.** Legality
  stays in one place, and the formatter needs no board.
- **English piece letters in both languages.** SAN is a shared standard, and
  translating letters (Spanish uses R, D, T, A, C) would add a second notation
  to test. It is listed as out of scope.

## Coverage and mutation testing
- Add `domain/CastlingSide.class` to the enum exclusions in `build.gradle.kts`,
  like the other enums.
- `TimeControl` has methods (`isTimed`, `getStartingMillis`), so test it
  instead of excluding it.
- `ChessClock`, `MoveRecord`, `NotationFormatter`, `ClockText`, and
  `MoveListText` must reach 100% coverage with no surviving non-equivalent
  mutants.
- Swing view changes are tested manually.

## Integration tests
Real `Game`, `Board`, `MoveValidator`, `ChessClock`, and `NotationFormatter`.
The only fake is the time source.

| Test class | Scenarios |
| --- | --- |
| `ChessClockIntegrationTests` | No clock runs before the first move; clocks switch after each accepted move but not after a rejected move or cancelled promotion; time-out ends the game with the right winner and rejects the next move; clocks stop on checkmate, stalemate, resignation, and agreed draw; New Game resets; untimed games never time out. |
| `MoveHistoryIntegrationTests` | Fool's Mate gives `f3 e5 g4 Qh4#`; both castling sides; en passant; all four promotions; check; file, rank, and full disambiguation; rejected moves add nothing; New Game clears the history. |
| `TimedGameIntegrationTests` | A timed game that ends on time keeps the full history up to the last accepted move. |

## BVA files to write or update
- `docs/bva/ChessClock.md` (new): `reset`, `start`, `stop`,
  `getRemainingMillis` (0, 1, exactly at the limit, past the limit),
  `hasRunOut`, untimed.
- `docs/bva/MoveRecord.md` (new): builder required fields, optional fields
  empty vs. set.
- `docs/bva/NotationFormatter.md` (new): each row of the notation table, each
  disambiguation case, check vs. checkmate.
- `docs/bva/Game.md`: `startNewGame(TimeControl)`, `checkTime`,
  `getRemainingMillis`, `getMoveHistory`, and the time-out rejection.
- `docs/bva/ClockText.md` and `docs/bva/MoveListText.md` (new).

## Task split

| Task | Work |
| --- | --- |
| 0 | This requirements and design doc. |
| 1. Chess Clock | `TimeControl`, `ChessClock`, `GameStatus.TIMEOUT`, `Game` clock steps and `checkTime`. |
| 2. Move History and Notation | `MoveRecord`, `CastlingSide`, `NotationFormatter`, `Game` history step, other origins. |
| 3. Timer and Move History GUI | `ClockText`, `MoveListText`, `ChessFrame` start screen, clocks, tick, history panel, new message keys. |
| 4. Integration Tests | The three integration test classes above, README update. |

Separate bug and enhancement tasks run alongside this feature:
- **Bug: build fails at PIT when the default Java is not JDK 11.** Merge this
  first so local builds work for everyone.
- **Bug: reselecting an own piece and the turn label after the game ends.**
  Touches `BoardClickHandler` and `ChessFrame`; coordinate with Task 3.
- **Enhancement: draw by insufficient material.** Adds
  `GameStatus.INSUFFICIENT_MATERIAL`, `DrawRules.isInsufficientMaterial`, and
  `DrawRules.hasOnlyKing` for reuse by the time-out rule above.
- **Enhancement: threefold repetition and the fifty-move rule.** Starts after
  Task 2 merges.

Tasks 1 and 2 both edit `Game.commit`. Follow the step order above, and pull
from `main` often.
