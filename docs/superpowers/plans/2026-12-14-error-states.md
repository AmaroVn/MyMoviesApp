# Error States in the Features Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Show `MovieErrorScreen` when the home or a movie list fails to load. On the home, a single failed row is hidden instead, and the error screen needs all network rows failed and no saved favorites.

**Architecture:**
- **Network errors:** they become `ResponseResult.Fail` at the data-source boundary instead of crashing.
- **Home:** each row ViewModel gains an `Error` state. `HomeScreen` decides whether to show the error screen with a pure function.
- **Movie list:** it reads Paging's `LoadState.Error` for a full-screen error (first page) or a "Try again" footer (later pages).

**Tech Stack:** Kotlin coroutines, Retrofit, Paging 3, Jetpack Compose, JUnit4 + kotlinx-coroutines-test.

**Spec:** `docs/superpowers/specs/2026-12-14-error-states-design.md`

## Global Constraints

- Branch `feat/error-states`, cut from `feat/error-screen`. `MovieErrorScreen` exists only there until PR #10 merges.
- Error handling stays in `ResponseResult`. Don't let exceptions escape the data sources.
- The home error screen shows only when the Upcoming, Now Playing and Discover states are **all** `HomeViewState.Error` **and** the favorites list is empty.
- Home "Try again" calls `loadData()` on the Upcoming, Now Playing and Discover ViewModels. Best Movies isn't loaded on the home and is excluded from the rule.
- Reuse the design system's `R.string.error_retry` ("Try again") for the list footer. Don't add a new string.
- `./gradlew detekt` passes with no new baseline entries. Commit with the project's commit skill.

## Review Focus

1. **Retry while still offline:** the rows go back to `Loading` and then `Error` again, so the error screen comes back with no crash and no endless shimmer. Test: `upcomingViewModel_loadDataAgain_afterFail_endsInError` (Task 3).
2. **Favorites appear or disappear while all rows have failed:** the error screen follows the favorites list live. Saving the first favorite isn't possible from the error screen, but removing the last one from another screen is. Test: `shouldShowHomeError` is a pure function of its inputs, covered by `allFailed_noFavorites_true` and `allFailed_withFavorites_false` (Task 3).
3. **Pull-to-refresh fails after the list already loaded:** the existing items stay (`itemCount > 0`), so no full error screen replaces visible content. Covered by the `itemCount == 0` guard plus the emulator check in Task 5.
4. **Failed search:** the error screen shows and retry repeats the same query. This is an emulator check in Task 5, because Paging retry needs a real `LazyPagingItems`.
5. **Server error (HTTP 4xx/5xx) instead of offline:** `handleResponse` already returns `Fail`, so the row hides the same way. Test: `safeApiCall_httpError_returnsFail` (Task 1).

---

### Task 1: Turn network exceptions into `ResponseResult.Fail`

**Files:**
- Modify: `core/network/src/main/java/com/andura/network/extension/ResponseExt.kt`
- Modify: `core/network/build.gradle.kts` (`testImplementation(libs.kotlinx.coroutines.test)`)
- Modify: `library/data-movie/src/main/java/com/andura/data/movie/repository/MovieRemoteDataSourceImpl.kt`, the four non-paged methods
- Test: `core/network/src/test/java/com/andura/network/extension/SafeApiCallTest.kt`

**Interfaces:**
- Produces: `suspend fun <P, R> safeApiCall(call: suspend () -> Response<P>, mapper: (P) -> R): ResponseResult<R>`

- [ ] **Step 1: Write the failing tests** in `SafeApiCallTest`, using `runTest` and `retrofit2.Response`.
  - `safeApiCall_success_mapsBody`: with `call = { Response.success(2) }` and `mapper = { it * 10 }`, the result is `ResponseResult.Success(20)`.
  - `safeApiCall_ioException_returnsFail`: with `call = { throw IOException("offline") }`, the result is a `ResponseResult.Fail` whose `exception` is that `IOException`.
  - `safeApiCall_httpError_returnsFail`: with `call = { Response.error<Int>(500, "{}".toResponseBody()) }`, the result is a `ResponseResult.Fail`.
- [ ] **Step 2: Run** `./gradlew :core:network:testDebugUnitTest --tests "*SafeApiCallTest"`. Expected: compilation fails with an unresolved `safeApiCall`.
- [ ] **Step 3: Implement `safeApiCall`.** Wrap `call().handleResponse(mapper)` in a try/catch that turns only `IOException` into `ResponseResult.Fail(e)`. Then make each `MovieRemoteDataSourceImpl.get…Movies()` call `safeApiCall({ movieAPI.getX() }) { it.toMovieList(...) }` inside its existing `withContext`.
- [ ] **Step 4: Run** the same command plus `./gradlew :library:data-movie:testDebugUnitTest`. Expected: PASS.
- [ ] **Step 5: Commit** as `fix(network): return Fail instead of crashing when offline`.

### Task 2: `MovieErrorScreen` toolbar actions

**Files:**
- Modify: `core/designsystem/src/main/java/com/andura/designsystem/error/MovieErrorScreen.kt`
- Test: `core/designsystem/src/androidTest/java/com/andura/designsystem/error/MovieErrorScreenTest.kt`

**Interfaces:**
- Produces: a new parameter `actions: ImmutableList<ToolbarAction> = persistentListOf()`, placed after `onBackClick` and passed to `MovieToolbar(actions = actions)`.

- [ ] **Step 1: Write the failing test** `toolbarAction_showsAndClicks`. Pass `actions = persistentListOf(ToolbarAction(Icons.Default.Settings, "Settings") { clicks++ })`, click the content description "Settings", and assert `clicks == 1`.
- [ ] **Step 2: Run** `./gradlew :core:designsystem:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.andura.designsystem.error.MovieErrorScreenTest`. Expected: compilation fails.
- [ ] **Step 3: Add the parameter.** Also add one preview pair, "With action", in light and dark.
- [ ] **Step 4: Run** the same command. Expected: 13 tests pass.
- [ ] **Step 5: Commit** as `feat(designsystem): allow toolbar actions on MovieErrorScreen`.

### Task 3: Home row error state and the "all failed" rule

**Files:**
- Modify: `feature/home/src/main/java/com/andura/home/presentation/HomeViewState.kt` (add `data object Error : HomeViewState`)
- Modify: the `onError { }` in `UpcomingMoviesViewModel`, `NowPlayingMoviesViewModel`, `DiscoverMoviesViewModel` and `BestMoviesViewModel`, to set `HomeViewState.Error`
- Create: `feature/home/src/main/java/com/andura/home/presentation/HomeErrorRule.kt`
- Modify: `feature/home/src/main/java/com/andura/home/presentation/HomeScreen.kt`
- Test: `feature/home/src/test/java/com/andura/home/presentation/HomeErrorRuleTest.kt`
- Test: `feature/home/src/test/java/com/andura/home/presentation/HomeRowViewModelErrorTest.kt`

**Interfaces:**
- Consumes: `MovieErrorScreen(..., actions)` from Task 2.
- Produces: `fun shouldShowHomeError(upcoming: HomeViewState, nowPlaying: HomeViewState, discover: HomeViewState, favorites: List<Movie>): Boolean`

- [ ] **Step 1: Write the failing tests.**
  - In `HomeErrorRuleTest`, with `E = HomeViewState.Error`, `L = HomeViewState.Loading`, `C = HomeViewState.Content()`, and `fav = listOf(Movie(id = 1))`:
    - `allFailed_noFavorites_true`: `(E, E, E, emptyList())` gives true.
    - `allFailed_withFavorites_false`: `(E, E, E, fav)` gives false.
    - `oneRowFailed_false`: `(C, E, C, emptyList())` gives false.
    - `stillLoading_false`: `(E, E, L, emptyList())` gives false.
  - In `HomeRowViewModelErrorTest`, use the `Dispatchers.setMain(UnconfinedTestDispatcher())` pattern from `FavoriteMoviesViewModelTest` with fake `fun interface` use cases that return `ResponseResult.Fail(IOException())`:
    - `upcomingViewModel_fail_endsInError`
    - `nowPlayingViewModel_fail_endsInError`
    - `discoverViewModel_fail_endsInError`
    - `upcomingViewModel_loadDataAgain_afterFail_endsInError`
    - `upcomingViewModel_success_endsInContent`: the use case returns `Success(listOf(Movie(id = 1)))` and the state is `Content` with that list in `upcomingMovies`.
- [ ] **Step 2: Run** `./gradlew :feature:home:testDebugUnitTest`. Expected: compilation fails (no `Error`, no `shouldShowHomeError`).
- [ ] **Step 3: Implement.**
  - Add `Error`, set it in each `onError`, and write `shouldShowHomeError`.
  - In `HomeScreen`, compute `shouldShowHomeError(...)`. When it's true, render `MovieErrorScreen` in place of the `Scaffold`, with:
    - `toolbarTitle = appName()`;
    - the same settings `ToolbarAction`;
    - `onRetryClick` calling `loadData()` on the three ViewModels.
  - Each `Setup…` composable's `when` gets `HomeViewState.Error -> Unit`.
- [ ] **Step 4: Run** `./gradlew :feature:home:testDebugUnitTest :feature:home:detekt`. Expected: PASS.
- [ ] **Step 5: Commit** as `feat(home): hide failed rows and show the error screen when all fail`.

### Task 4: Movie list error screen and append retry

**Files:**
- Modify: `feature/movie/src/main/java/com/andura/movie/list/presentation/MovieList.kt`
- Modify: `feature/movie/src/main/java/com/andura/movie/list/presentation/SearchList.kt`

**Interfaces:**
- Consumes: `MovieErrorScreen`, and `com.andura.designsystem.R.string.error_retry`.
- Produces: `internal fun isInitialLoadError(refresh: LoadState, itemCount: Int): Boolean` in `MovieList.kt`. It's true when `refresh is LoadState.Error && itemCount == 0`.

- [ ] **Step 1: Write the failing test** `MovieListErrorRuleTest` in `feature/movie/src/test/.../list/presentation/`:
  - `refreshError_noItems_true`
  - `refreshError_withItems_false`
  - `refreshLoading_noItems_false`
  - `notLoading_noItems_false`

  Use `LoadState.Error(IOException())`, `LoadState.Loading` and `LoadState.NotLoading(false)`.
- [ ] **Step 2: Run** `./gradlew :feature:movie:testDebugUnitTest --tests "*MovieListErrorRuleTest"`. Expected: compilation fails.
- [ ] **Step 3: Implement.**
  - In `MovieListScreen`, when `isInitialLoadError(movies.loadState.refresh, movies.itemCount)`, render `MovieErrorScreen` with:
    - `toolbarTitle` = the existing feature title;
    - `onBackClick`;
    - `onRetryClick = { movies.retry() }`.
  - Otherwise render the current `Scaffold`.
  - In `SearchScreen`, when `movies.loadState.append is LoadState.Error`, add a last `item` holding a centered `TextButton(onClick = movies::retry)` with `stringResource(com.andura.designsystem.R.string.error_retry)` in `colors.secondary`.
- [ ] **Step 4: Run** `./gradlew :feature:movie:testDebugUnitTest :feature:movie:detekt`. Expected: PASS.
- [ ] **Step 5: Commit** as `feat(movie): show the error screen when a movie list fails to load`.

### Task 5: Whole-app verification on the emulator

- [ ] **Step 1: Run** `./gradlew test detekt assembleDebug`. Expected: `BUILD SUCCESSFUL`, and `git diff -- '*detekt-baseline.xml'` is empty.
- [ ] **Step 2: Turn the network off** with `adb shell svc wifi disable; adb shell svc data disable`. Clear the app data and launch the app. Expected: the home error screen with the Settings gear, and Settings opens.
- [ ] **Step 3: Turn the network back on and tap "Try again".** Expected: the rows shimmer, then load.
- [ ] **Step 4: Save a favorite, turn the network off, and restart the app.** Expected: only the My Favorites row shows, with no error screen. Open its See all, which works offline.
- [ ] **Step 5: Open an Upcoming See all while offline.** Expected: the list error screen with the title "Upcoming movies". Back returns home. With the network on, "Try again" loads the list.
- [ ] **Step 6: Search offline.** Expected: the error screen, and retry with the network on shows the search results. Take light and dark screenshots for the PR.
