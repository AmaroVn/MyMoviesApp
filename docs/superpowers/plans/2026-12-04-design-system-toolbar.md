# Design System Toolbar Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a reusable `MovieToolbar` (optional back button, centered title, up to two circle icon buttons) to `:core:designsystem` with real dark-mode colors, and show it (back + title) on the movie list screen.

**Architecture:** A custom Compose `Layout` in `com.andura.designsystem.toolbar` reserves equal width on both sides so the title is centered on the full bar. All colors come from `MovieAppTheme.colors`, which gains a `surface` color and real dark values. `:feature:movie` maps the `FeatureName` string to a string-resource title and puts the toolbar in the list screen's `Scaffold` `topBar`; `MainActivity` wires back to the back stack.

**Tech Stack:** Kotlin 2.4, Jetpack Compose (ui 1.11.0, material3 1.4.0), kotlinx-collections-immutable 0.4.0, JUnit4, Compose UI test (`ui-test-junit4` / `ui-test-manifest` 1.11.0, instrumented on the emulator).

**Spec:** `docs/superpowers/specs/2026-12-04-toolbar-design.md`

## Global Constraints

- Package for new components: `com.andura.designsystem.toolbar`.
- Circle buttons: 40dp, filled with `MovieAppTheme.colors.background`, 20dp icon tinted `MovieAppTheme.colors.text`.
- Toolbar: 56dp tall + `statusBarsPadding()`, horizontal padding `dimens.spacing16`, background `colors.surface`, no divider, no elevation.
- Title: Suse Bold, `fontSizeL` (20sp) / `lineHeightL` (28sp), `colors.text`, `maxLines = 1`, `TextOverflow.Ellipsis`.
- At most two actions; more fails `require` with an `IllegalArgumentException`.
- Light colors: `surface #FFFFFF`, `background #F6F6F8`, `text #111111`, `textSecondary #8E8E93`.
- Dark colors: `surface #0E0E10`, `background #1C1C1F`, `text #F2F2F4`, `textSecondary #8E8E93`.
- Back button content description: `"Back"`.
- No new dependency beyond `ui-test-junit4` and `ui-test-manifest` (androidTest/debug only) and `kotlinx-collections` in `:core:designsystem`.
- Commits go through the project's `commit` skill (Conventional Commits).

## Review Focus

1. **Back only, no actions:** the title must still be centered on the bar, not shifted right by the back button → `titleIsCenteredWithBackOnly` (Task 3).
2. **Actions only, no back:** same, mirrored → `titleIsCenteredWithActionsOnly` (Task 3).
3. **Long title** ("The Lord of the Rings: The Return of the King"): ellipsizes and never overlaps either side's buttons → `longTitleDoesNotOverlapButtons` (Task 3).
4. **Right-to-left locale:** the back button sits on the right edge and points the other way (auto-mirrored icon, `placeRelative`) → `backButtonIsOnTheRightInRtl` (Task 3).
5. **Dark mode:** the bar actually paints the dark surface, not the light default → `toolbarUsesDarkSurfaceInDarkTheme` (Task 3).

---

### Task 1: Dark-mode theme colors and title typography

**Files:**
- Modify: `core/designsystem/src/main/java/com/andura/designsystem/theme/Color.kt`
- Modify: `core/designsystem/src/main/java/com/andura/designsystem/theme/Typography.kt`
- Test: `core/designsystem/src/test/java/com/andura/designsystem/theme/MovieColorsTest.kt`

**Interfaces:**
- Produces: `MovieColors.surface: Color` (default `Color.White`); `LightMovieColors` / `DarkMovieColors` with the Global Constraints values; `MovieTypography.title01Style: TextStyle`. `LightColorScheme`/`DarkColorScheme` get `background` and `surface` equal to the matching `surface` value.

- [ ] **Step 1: Write the failing test**

```kotlin
class MovieColorsTest {
    @Test fun darkColorsUseDarkSurfaces() {
        assertEquals(Color(0xFF0E0E10), DarkMovieColors.surface)
        assertEquals(Color(0xFF1C1C1F), DarkMovieColors.background)
        assertEquals(Color(0xFFF2F2F4), DarkMovieColors.text)
        assertEquals(Color(0xFF8E8E93), DarkMovieColors.textSecondary)
    }
    @Test fun lightColorsKeepCurrentValues() {
        assertEquals(Color(0xFFFFFFFF), LightMovieColors.surface)
        assertEquals(Color(0xFFF6F6F8), LightMovieColors.background)
        assertEquals(Color(0xFF111111), LightMovieColors.text)
    }
    @Test fun materialSchemesMatchMovieSurfaces() {
        assertEquals(LightMovieColors.surface, LightColorScheme.background)
        assertEquals(DarkMovieColors.surface, DarkColorScheme.background)
        assertEquals(DarkMovieColors.surface, DarkColorScheme.surface)
    }
}
```

- [ ] **Step 2: Run it and confirm it fails**

Run: `./gradlew :core:designsystem:testDebugUnitTest --tests "com.andura.designsystem.theme.MovieColorsTest"`
Expected: compilation FAIL, `Unresolved reference 'surface'`.

- [ ] **Step 3: Implement**

Add `surface` to `MovieColors`; add `DarkSurface`, `DarkBackground`, `LightText` constants; set the dark values on `DarkMovieColors`, `surface = Color.White` on `LightMovieColors`; pass `background`/`surface` into `lightColorScheme(...)` / `darkColorScheme(...)`. Add `title01Style = TextStyle(fontFamily = Suse, fontWeight = FontWeight.Bold, fontSize = fontSizeL, lineHeight = lineHeightL)` to `MovieTypography`.

- [ ] **Step 4: Run the test and confirm it passes**

Same command. Expected: `BUILD SUCCESSFUL`, 3 tests passed.

- [ ] **Step 5: Commit** — `feat(designsystem): add dark mode surface and text colors`

---

### Task 2: Circle icon button and Compose UI test setup

**Files:**
- Modify: `gradle/libs.versions.toml` (add `androidx-ui-test-junit4` and `androidx-ui-test-manifest`, both `androidx.compose.ui`, `version.ref = "composeUi"`)
- Modify: `core/designsystem/build.gradle.kts` (`androidTestImplementation(libs.androidx.ui.test.junit4)`, `debugImplementation(libs.androidx.ui.test.manifest)`, `api(libs.kotlinx.collections)`)
- Create: `core/designsystem/src/main/java/com/andura/designsystem/toolbar/MovieCircleIconButton.kt`
- Test: `core/designsystem/src/androidTest/java/com/andura/designsystem/toolbar/MovieCircleIconButtonTest.kt`

**Interfaces:**
- Consumes: `MovieAppTheme.colors.background`, `.text` (Task 1).
- Produces: `@Composable fun MovieCircleIconButton(icon: ImageVector, contentDescription: String?, onClick: () -> Unit, modifier: Modifier = Modifier)`.

- [ ] **Step 1: Write the failing test** (`createComposeRule()`, content wrapped in `MovieAppTheme`)

```kotlin
@Test fun clickInvokesOnClick() {
    var clicks = 0
    rule.setContent { MovieAppTheme { MovieCircleIconButton(Icons.Default.Share, "Share", { clicks++ }) } }
    rule.onNodeWithContentDescription("Share").performClick()
    assertEquals(1, clicks)
}
@Test fun buttonIs40dp() {
    rule.setContent { MovieAppTheme { MovieCircleIconButton(Icons.Default.Share, "Share", {}) } }
    rule.onNodeWithContentDescription("Share").assertWidthIsEqualTo(40.dp).assertHeightIsEqualTo(40.dp)
}
```

- [ ] **Step 2: Run it and confirm it fails**

Run: `./gradlew :core:designsystem:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.andura.designsystem.toolbar.MovieCircleIconButtonTest`
Expected: compilation FAIL, `Unresolved reference 'MovieCircleIconButton'`.

- [ ] **Step 3: Implement** with `IconButton` + `Modifier.size(40.dp).background(colors.background, CircleShape)`, inner `Icon` at 20dp tinted `colors.text`, following the detail screen's existing buttons. Make sure the content description is on the clickable node (the test looks it up there).

- [ ] **Step 4: Run the test and confirm it passes** — same command, 2 tests passed.

- [ ] **Step 5: Commit** — `feat(designsystem): add circle icon button`

---

### Task 3: MovieToolbar

**Files:**
- Create: `core/designsystem/src/main/java/com/andura/designsystem/toolbar/ToolbarAction.kt`
- Create: `core/designsystem/src/main/java/com/andura/designsystem/toolbar/MovieToolbar.kt`
- Test: `core/designsystem/src/androidTest/java/com/andura/designsystem/toolbar/MovieToolbarTest.kt`

**Interfaces:**
- Consumes: `MovieCircleIconButton` (Task 2), `title01Style` and `colors.surface` (Task 1).
- Produces:
  - `@Immutable data class ToolbarAction(val icon: ImageVector, val contentDescription: String, val onClick: () -> Unit)`
  - `const val MovieToolbarTestTag = "MovieToolbar"` (applied to the root of the bar, the node that has the background)
  - `@Composable fun MovieToolbar(modifier: Modifier = Modifier, title: String? = null, onBackClick: (() -> Unit)? = null, actions: ImmutableList<ToolbarAction> = persistentListOf())`

Helper used by the tests: `fun centerX(r: DpRect) = (r.left + r.right) / 2`, with bounds from `getUnclippedBoundsInRoot()`. Every test wraps content in `MovieAppTheme` (dark test: `MovieAppTheme(darkTheme = true)`); the bar is 360dp wide via `Modifier.width(360.dp)`.

- [ ] **Step 1: Write the failing tests**

| Test | Setup | Assertion |
|---|---|---|
| `showsOnlyWhatIsProvided` | `title = "Popular movies"`, no back, no actions | `onNodeWithContentDescription("Back").assertDoesNotExist()`; title displayed |
| `backClickInvokesCallback` | back + title | click "Back" → callback count 1 |
| `actionClicksInvokeTheirCallbacks` | two actions "Filter", "Grid" | each click increments only its own counter |
| `titleIsCenteredWithBackOnly` | back + "Popular movies" | `abs(centerX(title) - centerX(bar)) <= 1.dp` |
| `titleIsCenteredWithActionsOnly` | "Popular movies" + one action | same |
| `longTitleDoesNotOverlapButtons` | back + 2 actions + `"The Lord of the Rings: The Return of the King"` | `title.left >= back.right` and `title.right <= firstAction.left` |
| `barIs56dpWithoutTitle` | back only, no title | `onNodeWithTag(MovieToolbarTestTag).assertHeightIsEqualTo(56.dp + statusBarHeight)`, where `statusBarHeight` is read inside `setContent` via `WindowInsets.statusBars.asPaddingValues().calculateTopPadding()` |
| `moreThanTwoActionsIsRejected` | three actions | `assertThrows(IllegalArgumentException::class.java) { rule.setContent { … } }` |
| `backButtonIsOnTheRightInRtl` | back + title inside `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl)` | `back.left > title.right` |
| `toolbarUsesDarkSurfaceInDarkTheme` | `MovieAppTheme(darkTheme = true)`, title only | `onNodeWithTag(MovieToolbarTestTag).captureToImage().toPixelMap()[2, 2] == Color(0xFF0E0E10)` |

- [ ] **Step 2: Run them and confirm they fail**

Run: `./gradlew :core:designsystem:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.andura.designsystem.toolbar.MovieToolbarTest`
Expected: compilation FAIL, `Unresolved reference 'MovieToolbar'`.

- [ ] **Step 3: Implement `MovieToolbar`**

`require(actions.size <= 2)` first. Root: `modifier.testTag(MovieToolbarTestTag).background(colors.surface).statusBarsPadding().height(56.dp).padding(horizontal = spacing16)`. Back uses `Icons.AutoMirrored.Filled.ArrowBack`, content description `"Back"`. Actions are a `Row` spaced `spacing8`. Title is a `Text` with `title01Style`, `colors.text`, `maxLines = 1`, `Ellipsis`, `TextAlign.Center`. Centering layout (the one piece the tests don't dictate):

```kotlin
Layout(content = { leading(); titleSlot(); trailing() }) { measurables, constraints ->
    val loose = constraints.copy(minWidth = 0)
    val lead = measurables[0].measure(loose)
    val trail = measurables[2].measure(loose)
    val side = maxOf(lead.width, trail.width)
    val titleWidth = (constraints.maxWidth - 2 * side).coerceAtLeast(0)
    val title = measurables[1].measure(loose.copy(minWidth = titleWidth, maxWidth = titleWidth))
    layout(constraints.maxWidth, constraints.maxHeight) {
        val cy = { h: Int -> (constraints.maxHeight - h) / 2 }
        lead.placeRelative(0, cy(lead.height))
        title.placeRelative(side, cy(title.height))
        trail.placeRelative(constraints.maxWidth - trail.width, cy(trail.height))
    }
}
```

Empty slots emit an empty `Box` so the indices stay fixed. Add `@Preview`s: back + title, title only, back + title + 2 actions, long title, each also with `uiMode = Configuration.UI_MODE_NIGHT_YES` and `MovieAppTheme(darkTheme = isSystemInDarkTheme())`.

- [ ] **Step 4: Run the tests and confirm they pass** — same command, 10 tests passed.

- [ ] **Step 5: Commit** — `feat(designsystem): add MovieToolbar component`

---

### Task 4: Movie list toolbar titles

**Files:**
- Create: `feature/movie/src/main/res/values/strings.xml`
- Create: `feature/movie/src/main/java/com/andura/movie/list/presentation/FeatureTitle.kt`
- Test: `feature/movie/src/test/java/com/andura/movie/list/presentation/FeatureTitleTest.kt`

**Interfaces:**
- Produces: `@StringRes fun featureTitleRes(featureName: String): Int`, plus strings `movie_list_title_upcoming` "Upcoming movies", `movie_list_title_popular` "Popular movies", `movie_list_title_now_playing` "Now playing", `movie_list_title_discover` "Discover".

- [ ] **Step 1: Write the failing test**

```kotlin
@Test fun mapsEachFeatureToItsTitle() {
    assertEquals(R.string.movie_list_title_upcoming, featureTitleRes(FeatureName.UPCOMING_MOVIES.name))
    assertEquals(R.string.movie_list_title_popular, featureTitleRes(FeatureName.BEST_MOVIES.name))
    assertEquals(R.string.movie_list_title_now_playing, featureTitleRes(FeatureName.NOW_PLAYING_MOVIES.name))
    assertEquals(R.string.movie_list_title_discover, featureTitleRes(FeatureName.DISCOVER_MOVIES.name))
}
@Test fun unknownFeatureFallsBackToPopular() {
    assertEquals(R.string.movie_list_title_popular, featureTitleRes("SOMETHING_ELSE"))
    assertEquals(R.string.movie_list_title_popular, featureTitleRes("best_movies")) // lowercase arg is not the key
}
```

- [ ] **Step 2: Run it and confirm it fails**

Run: `./gradlew :feature:movie:testDebugUnitTest --tests "com.andura.movie.list.presentation.FeatureTitleTest"`
Expected: compilation FAIL, `Unresolved reference 'featureTitleRes'`.

- [ ] **Step 3: Implement** with a `when` over `FeatureName.X.name`, the same comparison `MoviePagingSource` uses, and `else → popular`.

- [ ] **Step 4: Run the test and confirm it passes** — 2 tests passed.

- [ ] **Step 5: Commit** — `feat(movie): add movie list section titles`

---

### Task 5: Toolbar on the movie list screen

**Files:**
- Modify: `feature/movie/src/main/java/com/andura/movie/list/presentation/MovieList.kt:21-48`
- Modify: `app/src/main/java/com/andura/mymoviesapp/presentation/MainActivity.kt:67-73`

**Interfaces:**
- Consumes: `MovieToolbar`, `featureTitleRes`.
- Produces: `MovieListScreen(movieListViewModel: MovieListViewModel, featureName: String, onBackClick: () -> Unit, onNavigate: (NavKey) -> Unit = {})`.

- [ ] **Step 1: Wire it up**

`Scaffold(topBar = { MovieToolbar(title = stringResource(featureTitleRes(featureName)), onBackClick = onBackClick) }, …)`. The toolbar already applies the status-bar padding, so the body uses the `Scaffold` padding as it does today. In `MainActivity`, pass `onBackClick = { backStack.removeLastOrNull() }`, the same as the detail entry.

- [ ] **Step 2: Build and run the full unit test suite**

Run: `./gradlew assembleDebug test`
Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 3: Verify on the emulator, light and dark**

Run `./gradlew installDebug`, open Home and tap "See all" on Upcoming. Expected: "Upcoming movies" centered, circle back arrow on the left, the search bar below it, nothing under the status bar. Tap back and you return to Home. Then `adb shell cmd uimode night yes`, reopen the list, and confirm a near-black bar and light title, with the search bar on the dark fill. Finish with `adb shell cmd uimode night no`.

- [ ] **Step 4: Commit** — `feat(movie): show toolbar on movie list screen`
