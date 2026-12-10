# Favorite Movies List Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A live "My Favorites" row at the top of home (only when something is saved) whose "See all" opens the existing list screen with the favorites, most recently saved first.

**Architecture:** Room gets a `savedAt` column (auto-migration 1→2) and orders favorites by it. `FeatureName.FAVORITE_MOVIES` makes the `:feature:movie` repository return `PagingData.from(favorites)` instead of TMDB paging. `:feature:home` gets a `FavoriteMoviesViewModel` that collects the favorites Flow.

**Tech Stack:** Room 3.0.3 AutoMigration, Paging 3 (`PagingData.from`), Koin annotations, Compose, coroutines-test.

**Spec:** `docs/superpowers/specs/2026-12-10-favorite-movies-list-design.md`

## Global Constraints
- Branch `feat/favorite-movies-list` from `main`.
- Order: `savedAt DESC, title ASC`; `savedAt` epoch ms, `@ColumnInfo(defaultValue = "0")`; re-saving refreshes `savedAt`.
- DB version 2 with `AutoMigration(from = 1, to = 2)`; commit `schemas/.../2.json`.
- Row and list title: "My Favorites". Row uses `MoviesSection` (small posters), placed above Upcoming.
- Row hidden when the list is empty; never an empty row.

## Review Focus
1. Upgrading from the v1 database (favorites saved with the merged PR) keeps them and doesn't crash → manual upgrade install in Task 5.
2. Removing the last favorite on the detail, then going back: row disappears (home) / list shows empty (See all) → live Flow tests in Tasks 3 & 4, manual check Task 5.
3. Re-saving a movie moves it to the top → Task 1 test `resavingMovesToTop`.
4. Search on the favorites list filters by title like the other lists → manual check Task 5 (filter code is shared and already in use).
5. A favorites read error must not crash home → `FavoriteMoviesViewModel` catches and emits empty (Task 4 test).

---

### Task 1: `savedAt` column, ordering, migration (`:library:data-movie`)

**Files:** `FavoriteMovieEntity.kt` (+`savedAt: Long`), `FavoriteMovieMapper.kt` (`Movie.toEntity(savedAt: Long)`), `FavoriteMovieDao.kt` (`observeAll` → `ORDER BY savedAt DESC, title ASC`), `MovieDatabase.kt` (version 2, `autoMigrations = [AutoMigration(from = 1, to = 2)]`), `MovieLocalDataSourceImpl.kt`, test `MovieLocalDataSourceTest.kt`, generated `schemas/.../2.json`.

**Interfaces:**
- `MovieLocalDataSourceImpl(dao)` gets `internal var now: () -> Long = System::currentTimeMillis` (tests set it); `saveFavorite` stores `now()`.
- `MovieLocalDataSource` public API unchanged.

- [ ] Step 1: Tests: `favoritesAreMostRecentFirst` (save A at t=1, B at t=2 → `[B, A]`); `resavingMovesToTop` (A t=1, B t=2, A t=3 → `[A, B]`); `sameSavedAtSortsByTitle` (t=0 for "Beta" and "Alpha" → `[Alpha, Beta]`).
- [ ] Step 2: Run `ANDROID_SERIAL=emulator-5554 ./gradlew :library:data-movie:connectedDebugAndroidTest` → FAIL.
- [ ] Step 3: Implement.
- [ ] Step 4: Re-run → PASS; `2.json` generated.
- [ ] Step 5: Commit `feat(data-movie): order favorites by most recently saved`.

### Task 2: Favorites in the "See all" list (`:core:navigation`, `:feature:movie`)

**Files:** `MovieNav.kt` (`FeatureName.FAVORITE_MOVIES("favorite_movies")`), `feature/movie/.../data/HomeRepositoryImpl.kt` (inject `MovieLocalDataSource`), `FeatureTitle.kt` + `strings.xml` (`movie_list_title_favorites` = "My Favorites"), tests `FeatureTitleTest.kt`, new `MovieRepositoryFavoritesTest.kt`.

**Interfaces:**
- `HomeRepositoryImpl(remoteDataSource, localDataSource: MovieLocalDataSource)`; `getMoviesPaginated(FAVORITE_MOVIES.name)` = `localDataSource.favorites().map { PagingData.from(it) }`; other names unchanged.

- [ ] Step 1: Tests: `featureTitleRes(FAVORITE_MOVIES.name) == R.string.movie_list_title_favorites`; repository test with fake data sources: favorites feature emits the local list (collect with `asSnapshot()` from `paging-testing` if available, else assert the remote fake was not called and the flow emits once per local change).
- [ ] Step 2: Run `./gradlew :feature:movie:testDebugUnitTest` → FAIL.
- [ ] Step 3: Implement.
- [ ] Step 4: Re-run → PASS.
- [ ] Step 5: Commit `feat(movie): show favorite movies in the see-all list`.

### Task 3 + 4: "My Favorites" row on home (`:feature:home`, `:app`)

**Files:** `domain/usecases/ObserveFavoriteMoviesUseCase.kt` (`operator fun invoke(): Flow<List<Movie>>`, via `HomeRepository.observeFavorites()` → `MovieLocalDataSource.favorites()`), `presentation/viewmodel/FavoriteMoviesViewModel.kt`, `HomeScreen.kt` (new param + `SetupFavoriteMovies`), `res/values/strings.xml` (`home_favorites_title` = "My Favorites"), `MainActivity.kt`, test `FavoriteMoviesViewModelTest.kt`; `build.gradle.kts` testImplementation coroutines-test.

**Interfaces:**
- `@KoinViewModel FavoriteMoviesViewModel(observeFavorites)`: `viewState: StateFlow<ImmutableList<Movie>>` (`stateIn(WhileSubscribed(5_000), persistentListOf())`, `.catch { emit(empty) }`); `event: SharedFlow<HomeViewEvent>`; `dispatchAction(HomeViewAction)` — `MovieClicked` → `Navigate(MovieNav.MovieDetail(...same fields as other rows..., movie))`, `SeeAllMoviesClicked` → `Navigate(MovieList(FAVORITE_MOVIES.name))`.
- `HomeScreen(favoriteMoviesViewModel, upcoming…, …)`; row rendered first, only `if (favorites.isNotEmpty())`, collected with `collectAsStateWithLifecycle`; its events added to `ObserverEvents`.

- [ ] Step 1: Tests: `emptyUntilSomethingSaved`; `showsMoviesInRepositoryOrder`; `updatesLiveWhenRemoved`; `seeAllNavigatesToFavoritesList`; `readErrorShowsNoRow`.
- [ ] Step 2: Run `./gradlew :feature:home:testDebugUnitTest` → FAIL.
- [ ] Step 3: Implement, wire in `MainActivity`.
- [ ] Step 4: Run `./gradlew assembleDebug test` → PASS.
- [ ] Step 5: Commit `feat(home): add My Favorites row`.

### Task 5: Verify on device
- [ ] Upgrade: install `main` build, save 2 movies, install this branch over it → app opens, both still in the row.
- [ ] Phone: no favorites → no row; save one → row appears at top; save another → it comes first; See all → "My Favorites" list in same order; search filters; remove last → row gone.
- [ ] Tablet: See all favorites shows list + detail side by side; removing the open movie updates the list on return.
