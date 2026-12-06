# Chess 

[![Gradle Build](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/actions/workflows/main.yml/badge.svg?branch=main&event=push)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/actions/workflows/main.yml)

![Missed complexity](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/raw/badges/complexity.svg)

[![Mutants killed](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-10/raw/badges/mutation.svg)](config/pitest/equivalent-mutants.xml)

## Contributors
- Youran Ma
- Mengpang Xing
- Naman Dua
- Yurou Quan

## Dependencies
- JDK 11 toolchain
- JUnit 5.10
- Gradle 8.10
- EasyMock 5.4.0
- Checkstyle 10.12.5
- SpotBugs Gradle plugin 6.0.25
- PIT Gradle plugin 1.19.0

## How to run

Run Gradle with JDK 11 or 17. Gradle 8.10 does not officially support running
on JDK 24. Keep JDK 11 installed for compilation, tests, PIT, and the game.
Run `./gradlew -q javaToolchains` to see which installations Gradle detects.
If JDK 11 is missing from the list, set `org.gradle.java.installations.paths`
in your local Gradle properties to the JDK 11 installation directory.

From the repository root, run `./gradlew run` (`.\gradlew.bat run` on Windows)
to open the Chess start screen.

### Verify the Gradle setup

- Run `./gradlew clean build --info` with Gradle on JDK 17 and JDK 11 installed.
  Check that the build passes and the PIT command uses the JDK 11 executable.
- Run `./gradlew run --info` in the same setup. Check that `ui.Main` uses JDK 11
  and the Chess start screen opens.
- Run `./gradlew clean build` with Gradle on JDK 11 in a headless environment.
  Check that the build passes the same checks as CI.

## Exceptions
Swing view classes, verified manually.
### Code Coverage
Run `bash ./gradlew jacocoTestCoverageVerification`, then open the
[HTML report](build/reports/jacoco/test/html/index.html) locally.

Requires 100% cyclomatic complexity coverage, excluding View classes, `Main`,
and enums. This check also runs during `build`.

### Mutation Testing
Run `bash ./gradlew pitest` (or `.\gradlew.bat pitest` on Windows).
Open the [HTML report](build/reports/pitest/index.html) locally. PIT uses the
JDK 11 toolchain and the same class exclusions as JaCoCo.
`bash ./gradlew mutationVerification` requires every non-equivalent mutant to be
killed; this also runs during `check` and `build`. Equivalence proofs are recorded
in `config/pitest/equivalent-mutants.xml` and must be reviewed after source changes.
The badge shows killed/eligible mutants, excluding only reviewed equivalents;
it updates on `main` alongside the complexity badge.

### Others
- SpotBugs `EI_EXPOSE_REP` is suppressed only on `Game.getBoard()`. The design
  and BVA cases G01/G06 require returning the supplied board so the GUI observes
  the same board across resets. Returning a defensive copy would break that
  contract. The method annotation records this reason; other findings still fail
  the build.

## Static analysis
Run `bash ./gradlew check` for tests, Checkstyle, SpotBugs, coverage, and mutation verification.
`build` runs the same checks; findings fail the build.

Reports: `build/reports/checkstyle/` and `build/reports/spotbugs/`.
Checkstyle rules: `config/checkstyle/checkstyle.xml`.

## Comment style
Every production class and enum starts with a short Javadoc comment describing
its responsibility. Keep implementation comments where they explain a reason or
constraint that is not clear from the code; avoid comments that repeat the code.

## Languages
Choose English or Español before starting, or use the language menu during play.
Switching the language preserves the current game.

To add a locale without editing Java, copy `src/main/resources/messages_en.properties`
to `messages_<language>.properties` and translate every value, retaining the keys
and MessageFormat placeholders. Register its BCP 47 tag and native name in
`src/main/resources/languages.properties` (for example `fr=Français`). For a
regional tag such as `fr-CA`, use `messages_fr_CA.properties`. The base bundle is
the English fallback. Tests check every registered bundle for matching keys,
nonempty values and duplicate keys. Run the full build after adding a language.

## Time control

Choose **Untimed**, **5 minutes**, **10 minutes**, or **15 minutes** per player
on the start screen, then click **Start Game**. Both clocks stay paused until
White's first legal move. **Game > New Game** keeps the chosen time control,
resets both clocks, and clears the move history.

### Manual GUI checklist

- Start an untimed game. Check that the clocks are hidden and e4 followed by e5
  appears as `1. e4 e5`.
- Start a five-minute game. Check that both clocks are full and paused. Play
  e4, try the illegal e7-e4, then play e5 and Nf3. Check that the rejected move
  leaves the same clock running and adds no history. After Nf3, Black's clock
  should be running and the list should show `1. e4 e5` and `2. Nf3`.
- Let Black's clock run out. Check that White wins on time and the move
  history stays visible. Dismiss the result and click the board. Check that the
  dialog stays closed. Start a new game and check that the clocks are full and
  paused and the history is empty.

The [timer and move history integration cases](docs/bva/TimerHistoryIntegration.md)
run during the normal Gradle build.
