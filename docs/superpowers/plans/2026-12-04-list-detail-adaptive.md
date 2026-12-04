# Movie List + Detail Split Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** On windows at least 840dp wide, show the movie list and the selected movie's detail side by side at 1:2, with a placeholder when nothing is selected. Narrow windows behave exactly as today.

**Architecture:** A custom Navigation 3 `Scene` + `SceneStrategy` in `:app`, wired into `NavDisplay`. The decision of which panes to show is a pure function, unit-tested apart from Compose. The detail screen learns it is in a pane through a CompositionLocal from `:core:designsystem`; in a pane it stops forcing light status bar icons and draws a surface-colored strip under the status bar.

**Tech Stack:** Kotlin 2.4, Jetpack Compose (ui 1.11), Navigation 3 1.1.7 (`Scene`, `SceneStrategy`, `NavMetadataKey`, `metadata {}`), Koin, JUnit4, Compose UI test.

**Spec:** `docs/superpowers/specs/2026-12-04-list-detail-adaptive-design.md`

## Global Constraints

- Split when window width ≥ **840dp**: `LocalWindowInfo.current.containerDpSize.width >= 840.dp`. No new dependencies (no `material3-adaptive`, no `androidx.window`).
- List : detail width = **1 : 2**.
- Placeholder text: **"Select a movie to see details"**.
- Split applies only when the list is on top, or a detail sits **directly** on top of the list. A detail over Home stays full screen.
- Selecting a movie while a detail is directly on top of the list **replaces** that detail. Detail entries never stack.
- The `popBackStack` guard in `MainActivity` (never pop the root) stays as the only pop path.
- Theme colors only from `MovieAppTheme.colors` (`surface`, `background`, `text`, `textSecondary`); light and dark both work.
- In a pane, the detail screen does **not** force light status bar icons and draws a `colors.surface` strip exactly the status bar's height; full-screen detail is unchanged.
- Commits use Conventional Commits in English (project `commit` skill), ending with the `Co-Authored-By` line.

## Review Focus

1. **Rotating or folding with a detail open in split** (tablet landscape → portrait at 800dp): the detail shows full screen, and Back shows the list. Checked on the emulator in Task 4.
2. **Tapping movies in the list while split**: the list keeps its scroll position and search text, so it must not be recreated. The scene key is the list entry's `contentKey`. Checked on the emulator in Task 4.
3. **Tapping the same movie twice**: no duplicate detail. Covered by the `replacesDetailWhenSameMovieTappedTwice` test in Task 1.
4. **A detail opened from Home on a tablet**: stays full screen. Covered by the `detailOverHomeIsNotSplit` test in Task 1.
5. **Fast double back in split** (detail → placeholder → Home): the app never pops the root. Checked on the emulator in Task 4.

---

### Task 1: Pane decision and "open detail" back stack rule (pure logic)

**Files:**
- Create: `app/src/main/java/com/andura/mymoviesapp/presentation/adaptive/ListDetailPanes.kt`
- Create: `app/src/test/java/com/andura/mymoviesapp/presentation/adaptive/ListDetailPanesTest.kt`

**Interfaces:**
- Produces:
  - `object ListPaneKey : NavMetadataKey<Boolean>`, `object DetailPaneKey : NavMetadataKey<Boolean>`
  - `fun listPane(): Map<String, Any>` and `fun detailPane(): Map<String, Any>`, built with `metadata { put(Key, true) }`
  - `data class ListDetailPanes<T : Any>(val list: NavEntry<T>, val detail: NavEntry<T>?)`
  - `fun <T : Any> selectListDetailPanes(entries: List<NavEntry<T>>, isWide: Boolean): ListDetailPanes<T>?`
  - `fun MutableList<NavKey>.openMovieDetail(detail: MovieNav.MovieDetail)`

- [ ] **Step 1: Write the failing tests** in `ListDetailPanesTest`. Build entries with `NavEntry(key, metadata = listPane()) {}`, `NavEntry(key, metadata = detailPane()) {}`, and a plain `NavEntry("home") {}`.
  - `listOnTopWhenWideShowsListWithPlaceholder`: `[home, list]`, wide → `panes.list == list && panes.detail == null`
  - `detailOverListWhenWideShowsBoth`: `[home, list, detail]` → `list` and `detail`
  - `detailOverHomeIsNotSplit`: `[home, detail]`, wide → `null`
  - `detailNotDirectlyOverListIsNotSplit`: `[list, home, detail]`, wide → `null`
  - `narrowWindowIsNeverSplit`: `[home, list, detail]`, `isWide = false` → `null`
  - `opensDetailOnTopOfList`: `[Home, MovieList("BEST_MOVIES")]`.openMovieDetail(d1) → `[Home, list, d1]`
  - `replacesDetailDirectlyOverList`: `[Home, list, d1]`.openMovieDetail(d2) → `[Home, list, d2]`
  - `replacesDetailWhenSameMovieTappedTwice`: `[Home, list, d1]`.openMovieDetail(d1) → size 3, last `d1`
  - `doesNotReplaceDetailNotOverList`: `[Home, d1]`.openMovieDetail(d2) → `[Home, d1, d2]`

- [ ] **Step 2: Run and see them fail**
  Run: `./gradlew :app:testDebugUnitTest --tests "com.andura.mymoviesapp.presentation.adaptive.ListDetailPanesTest"`
  Expected: compilation failure (symbols not defined).

- [ ] **Step 3: Implement `ListDetailPanes.kt`**
  - `selectListDetailPanes` returns non-null only when `isWide` holds and either:
    - the last entry has `ListPaneKey`, or
    - the last entry has `DetailPaneKey` and the entry before it has `ListPaneKey`.
  - `openMovieDetail` removes the last element when it is a `MovieNav.MovieDetail` and the element before it is a `MovieNav.MovieList`, then adds `detail`.
  - If NavEntry metadata lookups need `contains`, import `androidx.navigation3.runtime.contains`.

- [ ] **Step 4: Run the tests and see them pass** (same command). Expected: 9 tests pass. Delete `app/src/test/.../ExampleUnitTest.kt` only if it gets in the way. Otherwise leave it.

- [ ] **Step 5: Commit** `feat(app): add list-detail pane selection and detail replace rule`

### Task 2: Pane flag and placeholder

**Files:**
- Create: `core/designsystem/src/main/java/com/andura/designsystem/adaptive/LocalInDetailPane.kt`
- Create: `feature/movie/src/main/java/com/andura/movie/detail/presentation/MovieDetailPlaceholder.kt`
- Modify: `feature/movie/src/main/res/values/strings.xml`: add `movie_detail_placeholder` = "Select a movie to see details"

**Interfaces:**
- Produces:
  - `val LocalInDetailPane: ProvidableCompositionLocal<Boolean> = staticCompositionLocalOf { false }`
  - `@Composable fun MovieDetailPlaceholder(modifier: Modifier = Modifier)`: fills max size, background `colors.surface`, a muted icon (builder's pick from `material-icons-extended`, e.g. `Icons.Outlined.Movie`) above the centered text in `colors.textSecondary`, `MovieAppTheme.typography` body style. Light and dark `@Preview`s, like `MovieToolbar.kt`.

- [ ] **Step 1: Implement both files and the string.** These are declarations with no logic; Task 3's scene test covers the placeholder rendering.
- [ ] **Step 2: Build** `./gradlew :core:designsystem:assembleDebug :feature:movie:assembleDebug`. Expected: BUILD SUCCESSFUL.
- [ ] **Step 3: Commit** `feat(movie): add detail pane placeholder and in-pane flag`

### Task 3: Scene, strategy and wiring in `MainActivity`

**Files:**
- Create: `app/src/main/java/com/andura/mymoviesapp/presentation/adaptive/ListDetailScene.kt`
- Modify: `app/src/main/java/com/andura/mymoviesapp/presentation/MainActivity.kt`
- Modify: `app/build.gradle.kts`: add `androidTestImplementation(libs.androidx.ui.test.junit4)` and `debugImplementation(libs.androidx.ui.test.manifest)`. Also add `implementation(libs.androidx.foundation)` if `Row` / `weight` don't resolve.
- Test: `app/src/androidTest/java/com/andura/mymoviesapp/presentation/adaptive/ListDetailSceneTest.kt`

**Interfaces:**
- Consumes: Task 1 (`selectListDetailPanes`, `listPane`, `detailPane`, `openMovieDetail`), Task 2 (`LocalInDetailPane`, `MovieDetailPlaceholder`).
- Produces:
  - `class ListDetailScene<T : Any>(override val key: Any, override val previousEntries: List<NavEntry<T>>, val listEntry: NavEntry<T>, val detailEntry: NavEntry<T>?, val placeholder: @Composable () -> Unit) : Scene<T>`.
    - `entries` = list, plus detail when present.
    - `content` is a `Row(fillMaxSize)`:
      - the list in `weight(1f)`;
      - a 1dp divider in `colors.background`;
      - the detail pane in `weight(2f)`: `detailEntry.Content()` inside `CompositionLocalProvider(LocalInDetailPane provides true)`, or `placeholder()` when there is no detail.
  - `class ListDetailSceneStrategy<T : Any>(private val isWide: Boolean, private val placeholder: @Composable () -> Unit) : SceneStrategy<T>`.
    - `calculateScene` calls `selectListDetailPanes`.
    - The scene's `key` = `listEntry.contentKey`.
    - `previousEntries` = `entries.dropLast(1)`.
  - `@Composable fun <T : Any> rememberListDetailSceneStrategy(placeholder: @Composable () -> Unit): ListDetailSceneStrategy<T>`.
    - `isWide` comes from `LocalWindowInfo.current.containerDpSize.width >= 840.dp`.
    - The strategy is remembered on `isWide`.
    - The breakpoint is `private val ExpandedWidth = 840.dp`.

- [ ] **Step 1: Write the failing UI tests** in `ListDetailSceneTest`. They render `scene.content()` inside `MovieAppTheme { Box(Modifier.size(900.dp, 600.dp)) { ... } }`. Panes are test-tagged boxes `"list"` and `"detail"`, and the placeholder is `Text("placeholder")`.
  - `listAndDetailSplitOneToTwo`: list width ≈ `(900 - 1) / 3` dp and detail width ≈ `2 * (900 - 1) / 3` dp, each within 1dp. Use `getUnclippedBoundsInRoot()`.
  - `showsPlaceholderWithoutDetail`: `detailEntry = null` → `"placeholder"` displayed and `"detail"` absent.
  - `detailSeesInDetailPaneFlag`: the detail content records `LocalInDetailPane.current`, which is `true`. The list content's value is `false`.
- [ ] **Step 2: Run them and see them fail** on the emulator. Run: `./gradlew :app:connectedDebugAndroidTest --tests "com.andura.mymoviesapp.presentation.adaptive.ListDetailSceneTest"` (if `--tests` isn't accepted, use `-Pandroid.testInstrumentationRunnerArguments.class=…`). Expected: compilation failure.
- [ ] **Step 3: Implement `ListDetailScene.kt`.**
- [ ] **Step 4: Run them and see them pass.** Expected: 3 tests pass.
- [ ] **Step 5: Wire up `MainActivity`.**
  - `NavDisplay(sceneStrategies = listOf(rememberListDetailSceneStrategy { MovieDetailPlaceholder() }), …)`.
  - Tag the `entry<MovieNav.MovieList>` with `metadata = listPane()` and the `entry<MovieNav.MovieDetail>` with `metadata = detailPane()`.
  - The list's `onNavigate` becomes `{ key -> if (key is MovieNav.MovieDetail) backStack.openMovieDetail(key) else backStack.add(key) }`.
  - Home's `onNavigate` and `popBackStack` are unchanged.
- [ ] **Step 6: Build and run the unit tests.** Run `./gradlew assembleDebug test`. Expected: BUILD SUCCESSFUL, all tests pass.
- [ ] **Step 7: Commit** `feat(app): show movie list and detail side by side on wide windows`

### Task 4: Detail screen in a pane (status bar strip), then device verification

**Files:**
- Modify: `feature/movie/src/main/java/com/andura/movie/detail/presentation/MovieDetail.kt`

**Interfaces:**
- Consumes: `LocalInDetailPane` (Task 2).

- [ ] **Step 1: Implement.** In `MovieDetailsScreen`, read `val inPane = LocalInDetailPane.current`.
  - Call `LightStatusBarIcons()` only when `!inPane`.
  - When `inPane`, wrap the existing root `Box` in a `Column`:
    - first, a `Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(MovieAppTheme.colors.surface))`;
    - then the existing `Box` with `Modifier.weight(1f).consumeWindowInsets(WindowInsets.statusBars)`, so its inner `statusBarsPadding()` adds nothing.
  - Full-screen layout is unchanged.
- [ ] **Step 2: Build and install** on the tablet: `./gradlew installDebug` with the `Pixel_Tablet_API_30` AVD running.
- [ ] **Step 3: Verify on Pixel_Tablet_API_30**, landscape, light and then dark:
  - "See all" shows the list on the left third and the placeholder on the right.
  - Tapping 3 movies swaps the detail in place. The list keeps its scroll position and search text (Review Focus 2).
  - Status bar icons are readable over both the toolbar and the strip.
  - Back → placeholder, Back → Home. A fast double back never leaves the app (Review Focus 5).
  - A detail opened from Home is full screen with light icons over the backdrop (Review Focus 4).
  - Rotating to portrait with a detail open shows the detail full screen, and Back shows the list (Review Focus 1).
- [ ] **Step 4: Verify on Pixel_3a_API_34**, portrait and landscape: flows look and behave as before the change.
- [ ] **Step 5: Commit** `feat(movie): adapt detail screen status bar when shown in a pane`
