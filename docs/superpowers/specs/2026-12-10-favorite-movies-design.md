# Favorite movies (save / remove) — design

## Intent
The heart button on the movie detail screen becomes a real "favorite". Tapping it saves the movie in a
local Room database; tapping it again removes it. Opening a movie that is already saved shows the heart
filled. A favorites list screen will come later, so the full movie is stored now.

## Goals
- Heart on the detail screen saves / removes the movie in Room.
- Heart reflects the saved state when the detail opens (also in the tablet list-detail split).
- Every `Movie` field is stored, so a future list can show favorites with the existing movie cards.

## Non-goals
- No favorites list screen, no entry point to it.
- No sync with TMDB account favorites.

## Anti-goals
- The heart must never show the wrong state (e.g. filled for a movie that isn't saved).
- A database error must not crash the app.

## Constraints
- Database lives in `:library:data-movie` (user's decision).
- Koin annotations, Clean Architecture, MVI, Compose (project rules).
- Room 3 (`androidx.room3`, current stable 3.0.3) with KSP; Room 3 requires a `SQLiteDriver`.

## Approaches
- **A. Carry the whole `Movie` in `MovieNav.MovieDetail` (chosen).** `Movie` is already `@Serializable`;
  `:core:navigation` starts depending on `:library:models` (dependency points inward, allowed by Clean
  Architecture). Saves the full movie with no extra network call.
- B. Add only `movieId` and save the displayed fields — rejected: no poster / raw values for the future list.
- C. Add only `movieId` and fetch the movie from TMDB on tap — rejected: needs network to save, extra API call.

## Design (decided)
- `MovieNav.MovieDetail` gains `movie: Movie`. The existing display fields stay (they are pre-formatted by
  the callers) so the detail screen's composable parameters don't change.
- `:library:data-movie`:
  - `FavoriteMovieEntity` (table `favorite_movies`, primary key = TMDB `id`), one column per `Movie` field;
    `genreIds` stored as a comma-separated string via a TypeConverter.
  - `FavoriteMovieDao`: `observeIsFavorite(id): Flow<Boolean>`, `insert(entity)` (REPLACE), `delete(id)`,
    plus `observeAll(): Flow<List<FavoriteMovieEntity>>` ready for the list.
  - `MovieDatabase` (version 1, schema exported), built as a Koin `@Single` with `AndroidSQLiteDriver`.
  - Public `MovieLocalDataSource` interface (impl `internal`), mirroring `MovieRemoteDataSource`:
    `isFavorite(id): Flow<Boolean>`, `saveFavorite(movie)`, `removeFavorite(id)`.
- `:feature:movie` detail:
  - Repository + use cases `ObserveIsFavoriteUseCase`, `ToggleFavoriteUseCase` (save or remove).
  - `MovieDetailViewModel(movie)` — Koin `@KoinViewModel` with the movie as a parameter; state
    `MovieDetailViewState(isFavorite: Boolean)` from the Flow; action `FavoriteClicked`.
  - The heart reads `isFavorite` from the ViewModel; `rememberSaveable` local state is removed.
  - DB errors are caught in the ViewModel (heart keeps the last known state).
- A movie with a null `id` can't be saved; the heart is hidden for it.

## Left to the builder
File/class layout inside the packages, test split (JVM ViewModel tests with fakes, instrumented DAO test
with an in-memory database).
