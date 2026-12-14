# Error states in the features — design

## Intent
When loading fails, show the user the design system's `MovieErrorScreen` instead of a loading
state that never ends. The home screen is more forgiving: a row that fails just disappears, and
the full error screen shows only when nothing on the home could load.

## Decisions (user)
- Use `MovieErrorScreen` (from `feat/error-screen`, PR #10) when a screen fails to load.
- Home: show the error screen only if **all** components failed. A single failed row (for
  example Discover) is hidden while the others show.
- The **My Favorites** row counts as a component that works. If saved favorites exist, the home
  shows only that row even when every network row failed. The error screen needs all network
  rows failed **and** no saved favorites.
- The design was approved as proposed, which includes the calls below.

## What happens today
- The home row ViewModels have an empty `onError { }`, so a failed row shimmers forever.
- `MovieRemoteDataSourceImpl` calls Retrofit without a try/catch. With no network,
  `IOException` escapes `viewModelScope.launch` and crashes the app.
- The movie list ignores Paging's `LoadState.Error`, so it spins or stays blank.

## Goals
1. **Network failures become `ResponseResult.Fail`.** Add `safeApiCall` to `:core:network`
   (`ResponseExt.kt`). It runs the Retrofit call, applies `handleResponse(mapper)`, and turns an
   `IOException` into `ResponseResult.Fail`. `MovieRemoteDataSourceImpl`'s four non-paged calls
   use it. The paging source already returns `LoadResult.Error`.
2. **Home** (`:feature:home`):
   - `HomeViewState` gains `data object Error`. The Upcoming, Now Playing, Discover and Best
     ViewModels set it in `onError`.
   - A row whose state is `Error` renders nothing.
   - `shouldShowHomeError(upcoming, nowPlaying, discover, favorites): Boolean` is a pure,
     unit-tested function. It is true only when all three states are `Error` and `favorites` is
     empty. Best Movies isn't loaded on the home today, so it is excluded.
   - When it's true, `HomeScreen` shows `MovieErrorScreen` with:
     - `toolbarTitle` = the app name;
     - `onRetryClick` = `loadData()` on the three row ViewModels (back to `Loading`, so the
       shimmer shows);
     - the Settings gear kept through a new `actions` parameter.
     There's no back button and no OK button.
3. **`MovieErrorScreen`** gains `actions: ImmutableList<ToolbarAction> = persistentListOf()`,
   passed straight to `MovieToolbar`.
4. **Movie list** (`:feature:movie`):
   - **First load fails:** if `loadState.refresh is LoadState.Error && itemCount == 0`,
     `MovieListScreen` shows `MovieErrorScreen` in place of its Scaffold, with:
     - `toolbarTitle` = the list's title;
     - `onBackClick`;
     - `onRetryClick = movies::retry`.
     This includes a failed search. The query is kept in the ViewModel, so retry repeats it.
   - **A later page fails:** if `loadState.append is LoadState.Error`, the list stays and its
     last item is a "Try again" row (a centered `TextButton` labelled with the design system's
     `error_retry` text) that calls `movies.retry()`.
   - The favorites list is local, so it never reaches either state.

## Non-goals
- Different messages per error type (offline vs server). The default texts cover both.
- An error UI on movie details or settings. Neither loads from the network.
- Re-enabling the Best Movies row.

## Approaches
1. **Row error state plus a pure "all failed" function in `HomeScreen` (chosen).** This is a
   small change that fits the existing one-ViewModel-per-row structure.
2. One home ViewModel that combines the rows. It would mean rewiring how `MainActivity` creates
   and passes the five ViewModels: a large change for one rule.
3. Exceptions from the repository. That bypasses the project's `ResponseResult` pattern.

## Verification
- Unit tests:
  - `safeApiCall` turns an `IOException` into `Fail` and passes a success through;
  - each row ViewModel ends in `Error` when its use case returns `Fail`;
  - `shouldShowHomeError` covers all failed with no favorites (true), all failed with
    favorites (false), one row failed (false), and still loading (false).
- `./gradlew test detekt assembleDebug` passes with no new detekt baseline entries.
- Emulator, with the network off:
  - fresh install with no favorites shows the home error screen, and with the network back on,
    "Try again" loads the rows;
  - with saved favorites, the home shows only My Favorites;
  - a See all list shows its error screen, back works, and retry with the network on loads the
    list.

## Left to the builder
The exact layout of the append "Try again" row, and where in `MovieList.kt` to branch.
