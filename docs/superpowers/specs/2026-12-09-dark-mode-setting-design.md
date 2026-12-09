# Dark mode setting — design

## Intent
The first real user setting. Settings turns into a list of items. The first item lets the
user turn dark mode on or off for the whole app. The choice is saved, and until the user
makes one, the app follows the phone's system setting.

## Decisions (user)
- The Settings screen is a **list of items**. The dark mode item shows a **title**
  (the function's name), a **short description** below it, and a **switch on the right**.
- The choice is **saved in preferences**.
- **No saved choice means follow the system.** The switch then shows the system's
  current state.
- **Switch only (option A).** The first flip saves an explicit choice, and from then on the
  app ignores the system setting. The app has no "back to system" option; clearing the
  app's data resets it.
- **Storage goes in a new library module, `:library:data-settings`** (approach 2), next
  to `:library:data-movie`. Both `:feature:settings` and `:app` depend on it.

## Goals
1. `:library:data-settings` (package `com.andura.data.settings`) owns the storage. It uses
   Jetpack DataStore Preferences in a file named `settings`, with one boolean key
   `dark_mode`. The public interface follows `MovieRemoteDataSource`, with an `internal`
   implementation:
   - `interface SettingsLocalDataSource { val darkMode: Flow<Boolean?>; suspend fun setDarkMode(enabled: Boolean) }`
   - `null` means the user never chose.
   - A `DataMovieModule`-style `DataSettingsModule` (`@Module @ComponentScan`) provides a
     single `DataStore<Preferences>` and the data source, and is registered in `startKoin`.
2. `:feature:settings` gains the full feature structure:
   - **domain:** a `SettingsRepository` interface, plus `ObserveDarkModeUseCase`
     (`Flow<Boolean?>`) and `SetDarkModeUseCase(enabled)`.
   - **data:** `SettingsRepositoryImpl`, which delegates to `SettingsLocalDataSource`.
   - **presentation (MVI):**
     - `SettingsViewModel` (`@KoinViewModel`) exposes `viewState: StateFlow<SettingsViewState>`.
     - `SettingsViewState(darkMode: Boolean?)` holds the saved choice. The screen resolves
       `null` to `isSystemInDarkTheme()`.
     - `SettingsViewAction.DarkModeToggled(enabled: Boolean)` saves the choice.
     - There's no one-shot event yet.
3. `SettingsScreen` shows a vertical list (`LazyColumn`) under the existing toolbar. Its first
   and only item is the dark mode row:
   - title "Dark mode";
   - description "Use a dark theme across the app";
   - the switch shows `darkMode ?: isSystemInDarkTheme()`.
4. A reusable row component goes in `:core:designsystem`:
   - `SettingsSwitchItem(title, description, checked, onCheckedChange, modifier)`.
   - Title in the theme's primary text style, description in a secondary style below it,
     and a Material 3 `Switch` on the right, all using `MovieAppTheme` colours.
   - Tapping anywhere on the row toggles the switch, and the row reads as a single switch
     for TalkBack (`toggleable` with `Role.Switch`).
   - Light and dark previews.
5. The whole app follows the setting:
   - `MainActivity` reads `SettingsLocalDataSource.darkMode` through a small
     `AppThemeViewModel` in `:app` and passes `darkTheme = saved ?: isSystemInDarkTheme()`
     to `MovieAppTheme`.
   - Flipping the switch re-themes every screen immediately, with no restart.
6. Status bar and navigation bar icons follow the app's theme, not only the system's.
   Example: forced dark on a light phone gives light icons. The movie detail screen's
   existing forced light icons still win while it's full screen.

## Non-goals
- Any setting other than dark mode.
- A "follow system" option, or resetting to it.
- Fixing the movie detail body staying white in dark mode (known, pre-existing).
- Migrating any other storage.

## Anti-goals
- A flash of the wrong theme at launch when the saved choice differs from the system.
- Status bar icons that become unreadable after the switch is flipped.
- Disk access from `:core:designsystem` or from composables.
- Breaking the list–detail split, Home, or existing navigation.

## Constraints
- Koin annotations with KSP, Navigation 3, Compose, minSdk 29, Java 11, as in the other modules.
- Copy goes in string resources.
- New dependencies go through `gradle/libs.versions.toml`.
- DataStore must be a single instance per file (Koin `@Single`).

## Approaches
1. **Data inside `:feature:settings`.** Simplest, and `:app` would use the feature's use case.
   Not picked.
2. **New `:library:data-settings` module (picked by the user).** It's a cleaner home for
   preferences if other features need them later. It costs one more module.
3. **Store it in `:core:designsystem`.** Ruled out: it puts disk access in the UI kit,
   against Clean Architecture.

## Builder's calls
- **Following the system while nothing is saved happens live (my call).** The `null` is
  resolved in composition with `isSystemInDarkTheme()`. If the phone's mode changes while
  the app is open and the user never chose, the app follows it.
- **No wrong-theme flash at launch (my call).** `AppThemeViewModel` exposes a loading state,
  and `MainActivity` draws nothing until the first DataStore read returns (milliseconds).
  This needs no splash-screen dependency. The system launch window still uses the
  DayNight XML theme, which follows the system. That's accepted: it's the OS splash, shown
  before any app UI.
- **How the bar icons follow the theme.** Recommended: call `enableEdgeToEdge` again with
  light or dark `SystemBarStyle`s whenever the resolved theme changes.
- **Tests:**
  - data source round-trip on the JVM against a temporary-file DataStore;
  - ViewModel unit tests;
  - UI tests for `SettingsSwitchItem` (displays text, toggles on row tap) and for `SettingsScreen`.
