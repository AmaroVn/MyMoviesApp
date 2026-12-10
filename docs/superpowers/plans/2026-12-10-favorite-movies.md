# Favorite Movies Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The heart on the movie detail screen saves the movie to Room / removes it, and shows the saved state on open.

**Architecture:** `MovieNav.MovieDetail` carries the full `Movie`. `:library:data-movie` gets a Room 3 database and a public `MovieLocalDataSource`. `:feature:movie` gets a favorites repository, two use cases and a `MovieDetailViewModel` that drives the heart.

**Tech Stack:** Room 3.0.3 (`androidx.room3`) + `AndroidSQLiteDriver`, KSP, Koin annotations (`@InjectedParam`), coroutines/Flow, Compose.

**Spec:** `docs/superpowers/specs/2026-12-10-favorite-movies-design.md`

## Global Constraints
- Branch `feat/favorite-movies` from `main`.
- Room 3 (`androidx.room3`, 3.0.3) with KSP; driver `AndroidSQLiteDriver` (no bundled SQLite).
- Table `favorite_movies`, primary key = TMDB `id`; one column per `Movie` field; `genreIds` as comma-separated string.
- `MovieLocalDataSource` is public, its impl `internal` (mirrors `MovieRemoteDataSource`).
- Koin annotations for every new class; new module classes are picked up by the existing `@ComponentScan`s.
- A DB error never crashes the app; the heart keeps its last known state.
- A movie with `id == null` shows no heart.

## Review Focus
1. Tablet split: opening movie B after movie A must show B's heart state, not A's (ViewModels are activity-scoped here: no Nav3 ViewModel entry decorator) → ViewModel `key` per movie id (Task 4) + manual check on the tablet (Task 5).
2. Movie with `genreIds = null` or empty list round-trips through the converter unchanged (Task 2 test).
3. Tapping the heart twice fast must end in the state of the second tap → toggle reads the current DB state, not UI state (Task 3 test `toggle removes when already saved`).
4. Process death / rotation on the detail screen: the key with `Movie` must restore (Task 1: serialization plugin on `:library:models`).
5. DB write throws → no crash, state unchanged (Task 4 test).

---

### Task 1: Carry `Movie` in the detail navigation key

**Files:**
- Modify: `library/models/build.gradle.kts` (add `kotlin("plugin.serialization")` — today `@Serializable` on `Movie` generates no serializer)
- Modify: `core/navigation/build.gradle.kts` (`api(project(":library:models"))`)
- Modify: `core/navigation/.../keys/movie/MovieNav.kt`
- Modify: the 4 key builders: `feature/home/.../UpcomingMoviesViewModel.kt`, `DiscoverMoviesViewModel.kt`, `NowPlayingMoviesViewModel.kt`, `feature/movie/.../list/presentation/viewmodel/MovieListViewModel.kt`
- Create: `feature/movie/.../list/presentation/MovieListItem.kt`
- Modify: `MovieList.kt`, `SearchList.kt`, `app/src/test/.../ListDetailPanesTest.kt`

**Interfaces:**
- Produces: `MovieNav.MovieDetail(title, rating, year, duration, synopsis, backdropUrl, movie: Movie)` (`movie` last, no default).
- Produces: `data class MovieListItem(val movie: Movie, val ui: SearchMovieUiModel)`; `MovieListViewModel.filteredMovies: Flow<PagingData<MovieListItem>>`; `handleMovieClick(item: MovieListItem)`. The search filter still matches `ui.title`; `SearchList` renders `item.ui` and keys on `item.ui.id`.

- [ ] Step 1: Make the changes above; home VMs pass their `movie`, the list VM passes `item.movie`; `ListDetailPanesTest.movie(title)` passes `Movie(id = title.hashCode(), title = title)`.
- [ ] Step 2: Run `./gradlew assembleDebug test` → BUILD SUCCESSFUL, existing tests pass.
- [ ] Step 3: Commit `refactor(navigation): carry the full movie in the detail key`.

### Task 2: Room database and `MovieLocalDataSource` in `:library:data-movie`

**Files:**
- Modify: `gradle/libs.versions.toml` — `room3 = "3.0.3"`; `androidx-room3-runtime`, `androidx-room3-compiler`, `androidx-room3-testing` (if published; otherwise in-memory builder only), plugin `androidx-room3 = { id = "androidx.room3" }`; `androidx-sqlite` driver artifact needed for `AndroidSQLiteDriver` (verify name with Context7 before adding).
- Modify: `library/data-movie/build.gradle.kts` — room plugin + `room3 { schemaDirectory("$projectDir/schemas") }`, `ksp(room3-compiler)`, coroutines; androidTest: `androidx.test` runner, coroutines-test.
- Create in `com.andura.data.movie.local`: `FavoriteMovieEntity.kt`, `GenreIdsConverter.kt`, `FavoriteMovieDao.kt`, `MovieDatabase.kt`, `FavoriteMovieMapper.kt` (`Movie.toEntity()`, `FavoriteMovieEntity.toMovie()`)
- Create: `com.andura.data.movie.repository.MovieLocalDataSource` + `MovieLocalDataSourceImpl` (internal, `@Factory`)
- Modify: `DataMovieModule` — `@Single internal fun provideMovieDatabase(context: Context): MovieDatabase` (`Room.databaseBuilder<MovieDatabase>(context, "movies.db").setDriver(AndroidSQLiteDriver()).build()`), `@Factory internal fun provideFavoriteMovieDao(db): FavoriteMovieDao`
- Commit: `library/data-movie/schemas/` (generated)
- Test: `library/data-movie/src/test/.../GenreIdsConverterTest.kt`, `library/data-movie/src/androidTest/.../MovieLocalDataSourceTest.kt`

**Interfaces:**
- Produces:
  ```kotlin
  interface MovieLocalDataSource {
      fun isFavorite(movieId: Int): Flow<Boolean>
      suspend fun saveFavorite(movie: Movie)      // requires movie.id != null, else IllegalArgumentException
      suspend fun removeFavorite(movieId: Int)
      fun favorites(): Flow<List<Movie>>          // for the future list
  }
  ```
- DAO: `@Query("SELECT EXISTS(SELECT 1 FROM favorite_movies WHERE id = :id)") fun observeIsFavorite(id: Int): Flow<Boolean>`, `@Insert(onConflict = REPLACE) suspend fun insert(e)`, `@Query("DELETE ... WHERE id = :id") suspend fun delete(id: Int)`, `observeAll(): Flow<List<FavoriteMovieEntity>>`.

- [ ] Step 1: Write `GenreIdsConverterTest`: `listOf(878, 28, 18)` ↔ `"878,28,18"`; `null` ↔ `null`; `emptyList()` round-trips to `emptyList()` (store `""`).
- [ ] Step 2: Write `MovieLocalDataSourceTest` (in-memory DB, `AndroidSQLiteDriver`): `isFavorite emits false for unknown id`; `save then isFavorite emits true`; `save then remove emits false`; `saved movie round-trips all fields` (`Movie.mock()` equals `favorites().first().single()`); `save twice keeps one row`.
- [ ] Step 3: Run `./gradlew :library:data-movie:testDebugUnitTest` → FAIL (classes missing).
- [ ] Step 4: Implement.
- [ ] Step 5: Run `./gradlew :library:data-movie:testDebugUnitTest :library:data-movie:connectedDebugAndroidTest` → PASS (emulator running).
- [ ] Step 6: Commit `feat(data-movie): add Room database for favorite movies`.

### Task 3: Favorites repository and use cases in `:feature:movie`

**Files:**
- Create: `feature/movie/.../domain/repository/FavoriteMovieRepository.kt`, `data/FavoriteMovieRepositoryImpl.kt` (`@Factory`, delegates to `MovieLocalDataSource`)
- Create: `domain/usecases/ObserveIsFavoriteUseCase.kt`, `ToggleFavoriteUseCase.kt` (`@Factory`, `operator fun invoke`)
- Modify: `feature/movie/build.gradle.kts` — testImplementation coroutines-test
- Test: `feature/movie/src/test/.../detail/ToggleFavoriteUseCaseTest.kt` (fake repository)

**Interfaces:**
- `interface FavoriteMovieRepository { fun isFavorite(movieId: Int): Flow<Boolean>; suspend fun save(movie: Movie); suspend fun remove(movieId: Int) }`
- `ObserveIsFavoriteUseCase(repo) { operator fun invoke(movieId: Int): Flow<Boolean> }`
- `ToggleFavoriteUseCase(repo) { suspend operator fun invoke(movie: Movie) }` — reads `repo.isFavorite(id).first()`; saved → remove, else save.

- [ ] Step 1: Tests: `toggle saves when not saved`; `toggle removes when already saved`; `two toggles leave it unsaved`.
- [ ] Step 2: Run `./gradlew :feature:movie:testDebugUnitTest` → FAIL.
- [ ] Step 3: Implement.
- [ ] Step 4: Run again → PASS.
- [ ] Step 5: Commit `feat(movie): add favorite movie use cases`.

### Task 4: `MovieDetailViewModel` and the heart

**Files:**
- Create: `feature/movie/.../detail/presentation/MovieDetailViewState.kt`, `MovieDetailViewAction.kt`, `viewmodel/MovieDetailViewModel.kt`
- Modify: `MovieDetail.kt` — new param `isFavorite: Boolean?` (null = hide heart) and `onFavoriteClick: () -> Unit`; remove `rememberSaveable` state; previews pass `false`/`true`.
- Modify: `app/.../MainActivity.kt` detail entry.
- Test: `feature/movie/src/test/.../detail/MovieDetailViewModelTest.kt`

**Interfaces:**
- `data class MovieDetailViewState(val isFavorite: Boolean? = null)`
- `sealed interface MovieDetailViewAction { data object FavoriteClicked }`
- `@KoinViewModel class MovieDetailViewModel(@InjectedParam movie: Movie, observeIsFavorite, toggleFavorite) { val state: StateFlow<MovieDetailViewState>; fun dispatchAction(action) }` — `state` = `flowOf(null)` when `movie.id == null`, else `observeIsFavorite(id)`, `.catch { emit(false) }`, `stateIn(WhileSubscribed(5_000), MovieDetailViewState())`. Toggle wrapped in try/catch (any `Exception` except `CancellationException`).
- In `MainActivity`: `koinViewModel<MovieDetailViewModel>(key = "movie-detail-${item.movie.id}") { parametersOf(item.movie) }`.

- [ ] Step 1: Tests (fake repository, `Dispatchers.setMain(UnconfinedTestDispatcher())`): `state is null until loaded then false`; `saved movie starts favorite`; `FavoriteClicked saves then removes`; `movie without id stays null and click does nothing`; `toggle failure keeps state and does not throw`.
- [ ] Step 2: Run `./gradlew :feature:movie:testDebugUnitTest` → FAIL.
- [ ] Step 3: Implement ViewModel, wire screen + MainActivity.
- [ ] Step 4: Run `./gradlew :feature:movie:testDebugUnitTest assembleDebug` → PASS.
- [ ] Step 5: Commit `feat(movie): save and remove favorite movies from the detail screen`.

### Task 5: Verify on device
- [ ] Phone: open a movie → heart empty; tap → filled; back + reopen → filled; tap → empty; reopen → empty. Kill the app (`adb shell am force-stop`), reopen a saved movie → filled.
- [ ] Tablet split: save movie A, open movie B in the pane → B empty; back to A → filled.
- [ ] `./gradlew test` all green.
