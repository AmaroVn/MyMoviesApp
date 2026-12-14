# Default Error Screen Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add `MovieErrorScreen`, a reusable full-screen error state in `:core:designsystem`. It has an optional icon, a default title and subtitle, a toolbar with back, and optional Retry and OK buttons.

**Architecture:** One stateless composable with nullable callbacks: a `null` callback hides its button, the same pattern as `MovieToolbar`. The default texts come from the design system's first `strings.xml`. The screen uses only `MovieAppTheme` tokens, so dark mode works with no extra code.

**Tech Stack:** Jetpack Compose (Material 3 `Button` / `OutlinedButton`), material-icons-extended, Compose UI test (instrumented).

**Spec:** `docs/superpowers/specs/2026-12-14-error-screen-design.md`

## Global Constraints

- Package `com.andura.designsystem.error`. File `core/designsystem/src/main/java/com/andura/designsystem/error/MovieErrorScreen.kt`.
- Strings, verbatim:
  - `error_default_title` = "Something went wrong"
  - `error_default_subtitle` = "We couldn't load this right now. Check your connection and try again."
  - `error_retry` = "Try again"
  - `error_ok` = "OK"
- Use only `MovieAppTheme.colors` / `.typography` / `.dimens`. No hard-coded colors. The only literal sizes allowed are the 64dp icon and the touch-friendly button height.
- Reuse `MovieToolbar` for the top bar. Don't build a new one.
- `./gradlew :core:designsystem:detekt` must pass with no new baseline entries. Don't regenerate the baseline.
- Branch `feat/error-screen`. Commit with the project's commit skill.

## Review Focus

1. **Long subtitle or large font scale on a small phone:** the buttons must stay visible at the bottom and the text area scrolls. Test: `longSubtitle_buttonsStayVisible`.
2. **Filled Retry button in dark mode:** `colors.secondary` is the light `SoftPink` in dark mode, so the label must use a dark content color (`colors.surface`) to stay readable in both themes. Check this in the dark preview, and in the test by finding the label via text.
3. **Neither button passed:** no empty bottom gap and no stray clickable nodes. Test: `noCallbacks_showsNoButtons`.
4. **Back button without a toolbar title:** the back button still shows and works. This is covered by `backButton_showsAndClicks_whenOnBackClickSet`, which passes no `toolbarTitle`.
5. **`icon = null`:** no icon node, and the title stays centered. Test: `nullIcon_showsNoIcon`.

---

### Task 1: `MovieErrorScreen` component, strings, previews and tests

**Files:**
- Create: `core/designsystem/src/main/res/values/strings.xml`
- Create: `core/designsystem/src/main/java/com/andura/designsystem/error/MovieErrorScreen.kt`
- Test: `core/designsystem/src/androidTest/java/com/andura/designsystem/error/MovieErrorScreenTest.kt`

**Interfaces:**
- Consumes: `MovieToolbar(modifier, title: String?, onBackClick: (() -> Unit)?, actions)`, whose back button has `contentDescription = "Back"`. Also `MovieAppTheme`.
- Produces:
  - `const val MOVIE_ERROR_ICON_TEST_TAG = "MovieErrorIcon"`, so tests can find the decorative icon.
  - The function below:

```kotlin
@Composable
fun MovieErrorScreen(
    modifier: Modifier = Modifier,
    icon: ImageVector? = Icons.Outlined.ErrorOutline,
    title: String = stringResource(R.string.error_default_title),
    subtitle: String = stringResource(R.string.error_default_subtitle),
    toolbarTitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    onRetryClick: (() -> Unit)? = null,
    onOkClick: (() -> Unit)? = null,
    retryLabel: String = stringResource(R.string.error_retry),
    okLabel: String = stringResource(R.string.error_ok)
)
```

- [ ] **Step 1: Write the failing tests** in `MovieErrorScreenTest`. Follow `MovieToolbarTest`'s style: a `createComposeRule()` rule and content wrapped in `MovieAppTheme { }`.

| Test | Setup | Assertions |
|---|---|---|
| `defaults_showDefaultTitleAndSubtitleAndIcon` | `MovieErrorScreen()` | text "Something went wrong" is displayed; text "We couldn't load this right now. Check your connection and try again." is displayed; tag `MOVIE_ERROR_ICON_TEST_TAG` is displayed |
| `customTexts_areShown` | `title = "No movies"`, `subtitle = "Try later"`, `toolbarTitle = "Upcoming"` | all three texts displayed; "Something went wrong" does not exist |
| `nullIcon_showsNoIcon` | `icon = null` | tag `MOVIE_ERROR_ICON_TEST_TAG` does not exist |
| `noCallbacks_showsNoButtons` | `MovieErrorScreen()` | "Try again", "OK" and content description "Back" do not exist |
| `retryButton_showsAndClicks_whenOnRetryClickSet` | `onRetryClick = { retries++ }` | click "Try again" makes `retries == 1`; "OK" does not exist |
| `okButton_showsAndClicks_whenOnOkClickSet` | `onOkClick = { oks++ }` | click "OK" makes `oks == 1`; "Try again" does not exist |
| `bothButtons_callTheirOwnCallback` | both set | click "Try again" gives `retries == 1, oks == 0`; then click "OK" gives `oks == 1` |
| `customButtonLabels_areShown` | `retryLabel = "Reload"`, `okLabel = "Close"`, both callbacks set | "Reload" and "Close" displayed |
| `backButton_showsAndClicks_whenOnBackClickSet` | `onBackClick = { backs++ }`, no toolbarTitle | click content description "Back" gives `backs == 1` |
| `longSubtitle_buttonsStayVisible` | subtitle = `"Long text. ".repeat(200)`, both callbacks set | "Try again" and "OK" `assertIsDisplayed()` |

- [ ] **Step 2: Run the tests and verify they fail**

Run: `./gradlew :core:designsystem:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.andura.designsystem.error.MovieErrorScreenTest` (needs an emulator).
Expected: compilation FAILS with an unresolved reference to `MovieErrorScreen`.

- [ ] **Step 3: Add the four strings** to the new `strings.xml`, exactly as in Global Constraints.

- [ ] **Step 4: Implement `MovieErrorScreen`** in `MovieErrorScreen.kt`.
  - Layout: a `Column(fillMaxSize, background = colors.surface)` holding:
    - `MovieToolbar(title = toolbarTitle, onBackClick = onBackClick)`;
    - a `Column(Modifier.weight(1f).verticalScroll(...))` that centers the icon, title and subtitle both ways. The icon is 64dp, tinted `colors.secondary`, `contentDescription = null`, tagged with `MOVIE_ERROR_ICON_TEST_TAG`. The title uses `title01Style` / `colors.text`, the subtitle `bodyText02Style` / `colors.textSecondary`. Both are `TextAlign.Center`, with `spacing16` horizontal padding and `spacing8` between items;
    - the button column, emitted only if at least one callback isn't null, with `navigationBarsPadding()`, `spacing16` padding and `spacing8` between buttons.
  - Retry is a full-width filled `Button` with `containerColor = colors.secondary` and `contentColor = colors.surface`.
  - OK is a full-width `OutlinedButton` with its text in `colors.text`.
  - Button labels use `label03Style`.
  - Previews: write `@Preview` plus a `uiMode = UI_MODE_NIGHT_YES` pair for each of "All options", "No icon", "Retry only" and "No buttons", wrapped in `MovieAppTheme(darkTheme = isSystemInDarkTheme())` like `MovieToolbar.kt`.

- [ ] **Step 5: Run the tests and verify they pass**

Run: the same command as Step 2.
Expected: `BUILD SUCCESSFUL`, 10 tests passed.

- [ ] **Step 6: Run static analysis and the unit build**

Run: `./gradlew :core:designsystem:detekt :core:designsystem:testDebugUnitTest assembleDebug`
Expected: `BUILD SUCCESSFUL`, and `git diff core/designsystem/detekt-baseline.xml` is empty.

- [ ] **Step 7: Check the previews visually.** Render the dark "All options" preview, or screenshot a debug host, and confirm the Retry label is readable on the pink button in both themes.

- [ ] **Step 8: Commit** with the commit skill. Message: `feat(designsystem): add default MovieErrorScreen`. Include the spec and plan docs in a separate `docs:` commit first.
