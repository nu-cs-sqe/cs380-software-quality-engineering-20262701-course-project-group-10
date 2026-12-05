# Messages

## Contract and catalog analysis

All visible text comes from UTF-8 ResourceBundles, as described in the i18n slides
and the Canvas requirement supplied by the project owner: choose at least two
languages before play, and add new locales without editing existing Java code.
`messages.properties` is the English fallback; `messages_en.properties` and
`messages_es.properties` are complete translations. Region-specific locales use
Java's language fallback; unsupported/root locales use the base bundle, without
consulting the machine's default locale. New languages need a bundle and an entry
in `languages.properties`, not an enum or Java-language switch.

`Messages(Locale)` rejects null. `get(String)` rejects null; empty/unknown keys
throw MissingResourceException. `turnText(Color, boolean)` rejects null color.
`errorText(MoveError)` rejects null error. `resultText(GameStatus, Optional<Color>)`
rejects null status/Optional; CHECKMATE and RESIGNED require a winner; other results
ignore a present winner. `languageOptions()` returns a sorted, unmodifiable map of
locales to native display names from the language registry.

Catalog clues: Cases (every locale, player, error, result, promotion label),
Boolean (check on/off), Pointers (null/real), Strings (empty/unknown/exact keys,
accented Unicode), Collections (equal bundle key sets, nonempty values, language
registry), and Searching (missing keys, locale fallback). Locale switching creates
another Messages object without changing the game. Use MessageFormat placeholders
for composed text so translators can reorder names.

## Step 4: tests

| ID | Methods and state | Expected output | Implemented? |
| --- | --- | --- | --- |
| M01 | construct en; get app.title | Chess | yes |
| M02 | construct es; get app.title | Ajedrez | yes |
| M03 | null locale | NullPointerException | yes |
| M04 | get null, empty, unknown keys | NPE for null; MissingResourceException otherwise | yes |
| M05 | en_US / en_GB / es_MX / es_ES | language bundle selected | yes |
| M06 | root/unsupported locale with Spanish JVM default | English base fallback, global locale restored | yes |
| M07 | test-only fr bundle | French text without production Java changes | yes |
| M08 | both colors, both check states, en/es | exact localized turn/check text | yes |
| M09 | null player | NullPointerException | yes |
| M10 | every MoveError, en/es | exact corresponding translated error | yes |
| M11 | null error | NullPointerException | yes |
| M12 | every GameStatus, both winners for decisive results, en/es | exact formatted result | yes |
| M12a | THREEFOLD_REPETITION, en/es (issue #74) | Draw by threefold repetition. / Tablas por triple repetición. | yes |
| M12b | FIFTY_MOVE_RULE, en/es (issue #74) | Draw by the fifty-move rule. / Tablas por la regla de los cincuenta movimientos. | yes |
| M14a | THREEFOLD_REPETITION and FIFTY_MOVE_RULE with a present winner (issue #74) | winner ignored; same draw text | yes |
| M13 | null status / null Optional / decisive status without winner | NPE / NPE / IllegalArgumentException | yes |
| M14 | draw/in-progress with a present winner | winner ignored; same nondecisive text | yes |
| M15 | raw base/en/es bundles | identical keys; no blank/duplicate entries; readable Unicode | yes |
| M16 | languageOptions | en/English and es/Español; sorted and unmodifiable | yes |
| M17 | two Messages instances for en/es with real game | text changes, game state unchanged | yes |
| M18 | all promotion piece names, en/es | localized choices; enum names never shown to players | yes |
| M19 | get history.title, en/es (issue #68) | Move History / Historial de jugadas | yes |
| M20 | get start.timeControl, en/es (issue #68) | Choose a time control: / Elige un control de tiempo: | yes |
| M21 | get timeControl.UNTIMED, FIVE_MINUTES, TEN_MINUTES, FIFTEEN_MINUTES, en/es (issue #68) | Untimed, 5 minutes, 10 minutes, 15 minutes / Sin límite de tiempo, 5 minutos, 10 minutos, 15 minutos | yes |
| M22 | get result.TIMEOUT, en/es (issue #68) | {0} wins on time. / {0} ganan por tiempo. | yes |
| M23 | TIMEOUT with each winner, en/es (issue #82) | White wins on time. / Black wins on time. / Blancas ganan por tiempo. / Negras ganan por tiempo. | yes |
| M13a | TIMEOUT with no winner (issue #82) | IllegalArgumentException | yes |

## Domain error boundary

`IllegalMoveException` extends IllegalArgumentException and retains a non-null
MoveError plus an English diagnostic for logs; the GUI translates the error code,
never the diagnostic. Its tests cover all codes, getter identity, superclass
compatibility and null rejection. Game rule rejections are checked for their precise error codes in the existing
move, castling, and promotion tests, which retain board/state rejection coverage.
Game-over actions themselves remain with the separate lifecycle task.

## Swing review

Manually review startup language selection; menus/title/turn/check refresh;
localized error and confirmation buttons; promotion labels/cancellation; and
result text. Switching languages must preserve the board, player, selection and
result. View classes remain excluded under the existing project policy.


## Insufficient-material result

IG15 in [Game BVA](Game.md#insufficient-material-results-issue-73) covers
`resultText(INSUFFICIENT_MATERIAL, winner)` in English and Spanish. Empty and
present winners both produce the draw text, without a color prefix. The base,
English and Spanish bundles retain equal keys. This uses the existing generic
result formatter; no Swing or message-parsing special case is needed.
