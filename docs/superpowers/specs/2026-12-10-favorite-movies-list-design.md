# Favorite movies list — design

## Intent
Show the movies the user saved with the detail heart. Home gets a "My Favorites" row that is only there
when at least one movie is saved; its "See all" opens the same full list screen the TMDB rows use.

## Goals
- Home: "My Favorites" row at the top (above Upcoming), small poster cards (same component as Now Playing).
- Row hidden when there are no favorites; appears / disappears live as movies are saved or removed.
- "See all" opens the existing movie list screen (search, layout, tablet list-detail) with the favorites.
- Order: most recently saved first.

## Non-goals
- No new list UI, no editing/removing from the list itself (removal stays on the detail heart).
- No paging for favorites.

## Anti-goals
- The row or list must not show a stale set after the user saves/removes a movie and comes back.
- An empty favorites row must never be shown.

## Constraints
- Favorites stay in `:library:data-movie` Room 3 database (`favorite_movies`).
- Project rules: Compose, reuse design system components, Koin, Clean Architecture, MVI.

## Approaches
- **A. Reuse the list screen with `FeatureName.FAVORITE_MOVIES` (chosen).** The movie feature's repository
  returns `PagingData.from(favorites)` for that feature (live Flow from Room), TMDB paging for the rest.
- B. Room paging (`room3-paging`) for favorites — rejected: only pays off for thousands of rows; extra dependency.
- C. Separate favorites list screen — rejected: duplicates search/list/tablet behaviour.

## Design (decided)
- **Database:** `FavoriteMovieEntity.savedAt: Long` (epoch ms, `@ColumnInfo(defaultValue = "0")`), set when
  saved. Version 1 → 2 with `AutoMigration(from = 1, to = 2)`; rows saved before get 0 (end of list).
  `observeAll()` orders by `savedAt DESC, title ASC`. Saving an already saved movie refreshes `savedAt`.
- **Navigation:** new `FeatureName.FAVORITE_MOVIES`; list title "My Favorites".
- **List screen:** `FetchMoviesWithPaginationUseCase` path — the `:feature:movie` repository returns the local
  favorites flow for `FAVORITE_MOVIES`. Search filtering keeps working (it runs on the PagingData).
- **Home:** `FavoriteMoviesViewModel` in `:feature:home` collecting `MovieLocalDataSource.favorites()` through a
  use case; state is the list (`ImmutableList<Movie>`); the row renders only when it's not empty. Movie click
  and "See all" emit the same navigation events as the other rows.

## Left to the builder
Exact composable/file split in home, test layout (DAO ordering + migration on device, ViewModels on JVM).
