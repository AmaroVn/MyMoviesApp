# Settings feature module — design (short)

## Intent
The app will get a settings area for user configuration. The first step is the
module itself, set up the way the other feature modules are, with an empty screen
the user can reach. Real settings come later.

## Goals
- New Gradle module `:feature:settings` (package `com.andura.settings`) set up the way
  `:feature:home` is: Android library, Compose, KSP, Koin annotations.
- `SettingsModule` (`@Module @ComponentScan("com.andura.settings")`) registered in
  `MovieAppApplication.startKoin`.
- Route `SettingsNav.Settings` in `:core:navigation` (`com.andura.navigation.keys.settings`)
  and an `entry<SettingsNav.Settings>` in `MainActivity`.
- `SettingsScreen(onBackClick)`: a `Scaffold` with `MovieToolbar(title = "Settings", onBackClick)`
  and an empty body on the theme surface; light and dark previews.
- Entry point: a gear `ToolbarAction` on the Home toolbar that pushes `SettingsNav.Settings`.

## Non-goals
- Any actual setting, persistence (DataStore/Room), or ViewModel.
- Empty `data/` / `domain/` packages: they arrive with the first real setting.

## Anti-goals
- Changing Home, movie list or detail behaviour beyond the new toolbar icon.
- Settings taking part in the list–detail split: it's a regular full-screen entry.

## Constraints
- Reuse design-system components (`MovieToolbar`, `ToolbarAction`, `MovieAppTheme`).
- Strings in resources, not hard-coded.

## Approaches
- **Chosen:** a dedicated feature module, so settings can grow its own
  data/domain/presentation layers without touching other features.
- Rejected: a screen inside `:feature:home` or `:app`. That's less setup now but goes
  against the one-module-per-feature architecture.
