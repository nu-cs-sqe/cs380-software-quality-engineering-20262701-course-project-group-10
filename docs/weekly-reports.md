# Week 3 (10/12/2026-10/18/2026)

**Planning and Progress Tracking**:

- Didn't have admin permission for setting up branch protection, Github Actions and finish the following steps.

# Week 4 (10/19/2026-10/25/2026)

**Decisions**:

- Application: Chess, built as a GUI application with **Java Swing** (same library as the reference starter code).
- First feature: **Game Setup Phase** ([requirements](requirements/game-setup.md), [design](design/game-setup.md)).
- Game rules documented in [requirements/game-rules.md](requirements/game-rules.md).

**Planning and Progress Tracking**:

- [done] Youran Ma: Gradle CI and build status badge ([PR #1](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/1))
- [done] Mengpang Xing: Game rules, Game Setup user story / use case, and design docs ([PR #3](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/3))

# Week 5 (10/26/2026-11/01/2026)

**Planning and Progress Tracking**:

- [done] Mengpang: Add piece types, colors, and piece tests ([PR #9](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/9))
- [done] Yurou Quan: Implement Board functionality and complete BVA tests; update Board documentation and configure UTF-8 encoding ([PR #12](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/12))
- [done] Youran Ma: Implement Position with bounds checking, equality, BVA, and tests ([PR #13](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/13))
- [done] Naman Dua: Game (TDD, BVA G01–G06) and Swing GUI (Main, ChessFrame, BoardPanel), Board/Position stubbed until merged ([PR #11](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/11))

# Week 6 (11/2/2026-11/8/2026)

**Planning and Progress Tracking**:

- [done] Mengpang Xing: One Turn requirements (user story, acceptance criteria, use case) and design docs ([PR #15](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/15))
- [done] Naman Dua: Click-to-move GUI (BoardClickHandler with TDD + BVA, BoardPanel, ChessFrame turn label and error dialog), makeMove stubbed until the make-move task merges ([PR #23](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/23))
- [done] Mengpang Xing: Set up Checkstyle and SpotBugs; fixed 1,237 Checkstyle violations by correcting indentation and long lines, and documented a targeted suppression for one intentional shared-board SpotBugs finding ([PR #25](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/25)).
- [done] Mengpang Xing: Implement Pawn, Knight, and King move rules with BVA and tests ([PR #32](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/32)).
- [done] Youran Ma: Implement Rook, Bishop, and Queen move rules with BVA and tests ([PR #30](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/30)).
- [done] Yurou Quan: Implement Board.movePiece and Game.makeMove (turn rules and captures) with BVA and tests ([PR #37](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/37))
   - Board.movePiece with capture support; Game.makeMove with turn rules, legality and own-piece capture checks (BOARD-MOVE-01 to 11, G07 to G18).
   - Replaced magic numbers in Board with named constants.

# Week 7 (11/9/2026-11/15/2026)

**Planning and Progress Tracking**:

- [done] Mengpang Xing: Set up Google-based Checkstyle and fixed all violations; set up JaCoCo and the coverage badge, achieving 100% cyclomatic complexity coverage for all required classes, excluding Views, Main, and enums ([PR #36](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/36)).
- [done] Naman Dua: Check detection, no moving into check, and castling with TDD and BV. Board copy, attack and check detection; `makeMove` rejects moves that leave the king in check; castling rights and the castling move (BOARD-COPY, AT, CK, G18 to G64)([PR #45](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/45)).
- [done] Youran Ma: Set up PIT and added a Position hash test (#28).
- [done] Mengpang Xing: Enforced 100% non-equivalent mutants killed during check/build, documented three equivalent mutants, strengthened Position hash tests and refactored hashing to pass; added the mutants-killed badge and combined badge publishing in `badges.yml` (236/236 eligible mutants killed; full build and all 374 tests pass) ([PR #47](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/47)).
- [done] Yurou Quan: Implemented en passant and pawn promotion with TDD, BVA tests, and GUI promotion support ([PR #57](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/57)).

# Week 8 (11/16/2026-11/22/2026)

**Planning and Progress Tracking**:

- [done] Mengpang Xing: Game end conditions, start screen, and i18n requirements and design docs ([PR #55](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/55))
- [done] Mengpang Xing: Checkmate and stalemate detection with BVA and tests, including mocked future replies ([PR #56](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/56)).
- [done] Youran Ma: Implemented resignation, agreed draws, game-over guards, and new game reset with BVA and tests ([PR #63](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/63)).
- [done] Mengpang Xing: English/Spanish resource bundles, typed move errors, locale selection, BVA and tests ([PR #60](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/60)).
- [done] Naman Dua: End-of-game GUI with Resign and Offer Draw, BVA and tests ([PR #61](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/61)).
- [done] Yurou Quan: Added integration tests for multiple-turn chess gameplay without mocks, covering normal moves and captures, castling, en passant, pawn promotion, king safety, and composite move sequences ([PR #64](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/64)).
- [done] Yurou Quan: Added game-end integration tests covering Fool's Mate, stalemate, resignation, move rejection after game termination, and resetting the game state. Verified game status, winner, board state, and turn management ([PR #65](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/65)).

# Week 9 (11/23/2026-11/29/2026)

**Planning and Progress Tracking**:

- [done] Mengpang Xing: Chess clock and move history requirements and design docs ([PR #75](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/75))
- [done] Mengpang Xing: Move history and standard chess notation with BVA and tests ([PR #76](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/76)).

# Week 10 (11/30/2026-12/06/2026)

**Planning and Progress Tracking**:

- [done] Naman Dua: Threefold repetition and fifty-move rule as automatic draws, with BVA, unit and integration tests ([PR #79](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/79)).
- [done] Mengpang Xing: Insufficient-material draws, English/Spanish results, BVA and tests ([PR #80](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/80)).
- [done] Naman Dua: Timer and move history GUI in English and Spanish, with BVA and unit tests; real clock and time-out moved to [issue #82] ([PR #81](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/81)).
- [done] Naman Dua: Chess clock with time controls, time-out with the lone-king draw rule, BVA and unit tests ([PR #83](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/83)).
- [done] Youran Ma: Fixed overlapping time-out dialogs and added regression tests ([PR #89](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/89)).
- [done] Naman Dua: Timer GUI connected to the real chess clock: time-out result in English and Spanish, safe dialogs at time-out, result dialog shown once per game ([PR #84](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/84, also fixes issue #78).
- [done] Youran Ma: Added chess clock and move history integration tests and a manual GUI checklist ([PR #86](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/86)).
- [done] Yurou Quan: Configured PIT to use JDK 11 and added a Gradle run command for Chess ([PR #90](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/pull/90)).

# One section per week until the last week of class (the week before the Finals week)

# Week X (XX/XX/2026-XX/XX/2026) TEMPLATE (You can change the format to whatever the team likes better)

**Planning and Progress Tracking**:

- [done] Person: Task (Links to PR)
- [not started] Person: Task (Links to PR)
- [80% done] Person: Task (Links to PR)
