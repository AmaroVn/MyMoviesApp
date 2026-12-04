# Toolbar component: design

Date: 2026-12-04 · Status: approved · Size: small change

## Intent

The movie list screen ("See all") has no top bar, so there is no visible way back to Home and no indication of which section you're in. Add a reusable toolbar to the design system that matches the app's current look, works in light and dark mode, and use it first on the movie list screen.

## Goals

- `MovieToolbar` in `:core:designsystem` with three optional parts: a back button on the left, a centered title, and up to two icon buttons on the right. Any combination is valid.
- Visual style **A, circle buttons** (chosen from mockups): each button is a filled circle, like the detail screen's Back/Share buttons.
- Real dark mode: the toolbar reads only theme colors, and the theme gains actual dark values.
- Movie list screen shows the toolbar with **back + title only**.

## Non-goals

- Using the right-side actions on the list screen (filter, grid, …). They're supported by the component, but no screen uses them yet.
- Migrating the detail screen's floating Back/Share bar to the new component. It's a later pass.
- Scroll-collapse / scroll-elevation behavior.
- Fixing other components that hard-code light colors (e.g. `SearchMovieItem` uses `CardBackground` directly).

## Anti-goals

- Screens inventing their own toolbar buttons or styles. The component must not accept arbitrary composables in its slots.
- A title that drifts off-center when only one side has buttons.

## Approaches considered

1. **Custom composable (chosen).** Own layout in the design system with explicit parameters. Full control over the circle style, enforces "two actions max", true centering. Costs: we add status-bar padding ourselves and there's no built-in scroll behavior (not needed).
2. **Wrap Material 3 `CenterAlignedTopAppBar`.** Free insets and scroll behaviors, but Material's sizing, padding and color defaults fight style A, the app barely uses Material's color scheme, and it can't enforce the two-action limit.
3. **Generic slot API** (dropped). Too flexible; it works against having one consistent toolbar.

## Design

**Files** (package `com.andura.designsystem.toolbar`):

- `MovieCircleIconButton(icon: ImageVector, contentDescription: String?, onClick: () -> Unit, modifier)` is a 40dp circle filled with `colors.background`, with a 20dp icon tinted `colors.text`. It's public so the detail screen can adopt it later.
- `ToolbarAction(icon: ImageVector, contentDescription: String, onClick: () -> Unit)` is an `@Immutable` data class.
- `MovieToolbar(modifier, title: String? = null, onBackClick: (() -> Unit)? = null, actions: ImmutableList<ToolbarAction> = persistentListOf())`
  - Back button shown when `onBackClick != null` (auto-mirrored back arrow, content description "Back").
  - At most two actions. More than two fails a `require` (programmer error, caught in development).
  - Title: Suse bold, `fontSizeL`/`lineHeightL`, `colors.text`, one line, ellipsis.
  - **Centering:** a custom `Layout` measures the left and right groups, reserves `max(leftWidth, rightWidth)` on both sides, and gives the title the rest. The title is centered on the full bar width, whatever is shown.
  - Container: height 56dp + `statusBarsPadding()`, horizontal padding `spacing16`, background `colors.surface`, no divider or elevation.
- `@Preview`s: back + title, title only, back + title + 2 actions, long title, each in light and dark (`uiMode = UI_MODE_NIGHT_YES`).

**Theme** (`Color.kt`):

- Add `surface: Color` to `MovieColors` (screen and toolbar background).
- Light: `surface = #FFFFFF`; existing `background` `#F6F6F8`, `text` `#111111`, `textSecondary` `#8E8E93` unchanged.
- Dark (`DarkMovieColors`): `surface = #0E0E10`, `background = #1C1C1F`, `text = #F2F2F4`, `textSecondary = #8E8E93`.
- Set `background`/`surface` on `LightColorScheme`/`DarkColorScheme` to the same `surface` values so `Scaffold` backgrounds match the toolbar.

**Movie list screen** (`:feature:movie`):

- `MovieListScreen` gains `onBackClick: () -> Unit` and puts `MovieToolbar(title = …, onBackClick = onBackClick)` in the `Scaffold`'s `topBar`. The search bar stays below it.
- Titles come from string resources in `:feature:movie` via a small `FeatureName`-to-title mapping (Upcoming movies, Popular movies, Now playing, Discover). An unknown value falls back to "Popular movies", matching the paging fallback.
- `MainActivity`'s `entry<MovieNav.MovieList>` passes `onBackClick = { backStack.removeLastOrNull() }`.

## Left to the builder

- Exact title text style (a new `title01Style` in `MovieTypography` vs inline) as long as it matches the spec above.
- Whether `require` or a lint-friendly `check` enforces the two-action limit.
- The `Scaffold`'s window insets on the list screen. Since the toolbar applies `statusBarsPadding()`, avoid adding the status bar padding twice.
