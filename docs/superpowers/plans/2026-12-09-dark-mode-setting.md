# Dark Mode Setting Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a saved dark mode switch as the first item on Settings. The whole app follows it, and until the user chooses, the app follows the system.

**Architecture:**
- A new `:library:data-settings` module holds a DataStore-backed `SettingsLocalDataSource`.
- `:feature:settings` adds domain, data and MVI presentation layers on top of it and shows a list built from a new design-system `SettingsSwitchItem`.
- `:app` reads the same data source through an `AppThemeViewModel` to theme the app and its system bars.

**Tech Stack:** Kotlin, Compose (material3), Jetpack DataStore Preferences 1.3.0, Koin annotations with KSP, kotlinx-coroutines-test.

**Spec:** `docs/superpowers/specs/2026-12-09-dark-mode-setting-design.md`

## Global Constraints

- **Saved value:** DataStore file `settings`, boolean key `dark_mode`. When the key is absent (`null`), follow the system.
- **Resolution:** the effective theme is `saved ?: isSystemInDarkTheme()`, resolved in composition so it follows the system live while nothing is saved.
- **Copy:** title "Dark mode"; description "Use a dark theme across the app". Both go in string resources.
- **Dependencies:** new ones go in `gradle/libs.versions.toml`. Modules use minSdk 29, compileSdk 37 and Java 11, and are wired with Koin `@Module @ComponentScan`.
- **DataStore instance:** exactly one `DataStore<Preferences>` per process, provided as a Koin `@Single`.

## Review Focus

1. **Forced dark on a light phone** (and the reverse): status and navigation bar icons stay readable. Checked by hand in Task 4.
2. **Cold start with a saved choice that differs from the system:** the first app frame already uses the saved theme. Checked by hand in Task 4, plus the `AppThemeViewModel` loading-state test in Task 4.
3. **Nothing saved, then the system mode changes while the app is open:** the app and the switch follow the system. Checked by hand in Task 4.
4. **Fast repeated toggling:** the last flip wins and is what's saved. Covered by `lastWriteWins` in Task 1.
5. **Movie detail in full screen still forces light status icons** over its dark backdrop after a theme flip. Checked by hand in Task 4.

---

### Task 1: `:library:data-settings`

**Files:**
- Modify: `settings.gradle.kts` (add `include(":library:data-settings")`).
- Modify: `gradle/libs.versions.toml`:
  - `datastore = "1.3.0"`;
  - `androidx-datastore-preferences` (`androidx.datastore:datastore-preferences`);
  - `kotlinx-coroutines-test` (`org.jetbrains.kotlinx:kotlinx-coroutines-test`), at the coroutines version already on the classpath.
- Create: `library/data-settings/build.gradle.kts`, set up like `:library:data-movie`:
  - main: koin android, koin annotations, KSP, datastore-preferences;
  - test: junit, coroutines-test.
- Create: `library/data-settings/src/main/java/com/andura/data/settings/SettingsLocalDataSource.kt`, the public interface.
- Create: `library/data-settings/src/main/java/com/andura/data/settings/SettingsLocalDataSourceImpl.kt`, an `internal` implementation that takes a `DataStore<Preferences>`.
- Create: `library/data-settings/src/main/java/com/andura/data/settings/di/DataSettingsModule.kt`.
- Test: `library/data-settings/src/test/java/com/andura/data/settings/SettingsLocalDataSourceImplTest.kt`.

**Interfaces:**
- Produces:
  - `interface SettingsLocalDataSource { val darkMode: Flow<Boolean?>; suspend fun setDarkMode(enabled: Boolean) }`
  - `@Module @ComponentScan("com.andura.data.settings") class DataSettingsModule`, which contains `@Single fun provideSettingsDataStore(context: Context): DataStore<Preferences>`, built with `PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("settings") }`.
  - The implementation is annotated `@Single` and binds to `SettingsLocalDataSource`.

- [ ] **Step 1: Write the failing JVM tests.**
  - The DataStore is created with `PreferenceDataStoreFactory.create(scope = backgroundScope, produceFile = { File(tmp.root, "settings.preferences_pb") })` inside `runTest`.
  - `isNullWhenNothingSaved`: `assertNull(source.darkMode.first())`.
  - `savesTrueAndFalse`:
    - `setDarkMode(true)` → `assertEquals(true, darkMode.first())`;
    - `setDarkMode(false)` → `assertEquals(false, darkMode.first())`.
  - `lastWriteWins`: `setDarkMode(true)`, then `setDarkMode(false)`, then `setDarkMode(true)` → `assertEquals(true, darkMode.first())`.
- [ ] **Step 2:** Run `./gradlew :library:data-settings:testDebugUnitTest`. Expected: compile FAIL.
- [ ] **Step 3: Implement.**
  - Key: `booleanPreferencesKey("dark_mode")`.
  - `darkMode`: `data.map { it[key] }`.
  - `setDarkMode`: `edit { it[key] = enabled }`.
- [ ] **Step 4:** Re-run the step 2 command. Expected: 3 tests PASS.
- [ ] **Step 5:** Commit: `feat(data-settings): add DataStore-backed settings data source`.

### Task 2: `SettingsSwitchItem` in `:core:designsystem`

**Files:**
- Create: `core/designsystem/src/main/java/com/andura/designsystem/settings/SettingsSwitchItem.kt`
- Test: `core/designsystem/src/androidTest/java/com/andura/designsystem/settings/SettingsSwitchItemTest.kt`

**Interfaces:**
- Produces: `@Composable fun SettingsSwitchItem(title: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier)`

**Layout:**
- A `Row`:
  - Left: a `Column` with `weight(1f)` holding the title (`typography.title01Style`, `colors.text`) and below it the description (`typography.bodyText02Style`, `colors.textSecondary`).
  - Right: a Material 3 `Switch(checked, onCheckedChange = null)`.
- The whole row is `toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)`.
- Padding is `dimens.spacing16` horizontally and vertically, with `dimens.spacing16` between the text and the switch.
- Switch colours: `checkedTrackColor = colors.secondary` (the app accent used by "See all"). Otherwise use the material defaults.
- Previews: on and off, each in light and dark.

- [ ] **Step 1: Write the failing UI tests.**
  - `showsTitleAndDescription`: both texts are displayed.
  - `tappingRowTogglesFromOffToOn`: with `checked = false`, click the node with text "Dark mode" → callback receives `true`.
  - `rowIsASwitchWithState`: `onNode(isToggleable()).assertIsOff()` when `checked = false`, and `assertIsOn()` when `checked = true`.
- [ ] **Step 2:** Run `./gradlew :core:designsystem:connectedDebugAndroidTest`. Expected: compile FAIL.
- [ ] **Step 3:** Implement as described under Layout.
- [ ] **Step 4:** Re-run the step 2 command. Expected: PASS.
- [ ] **Step 5:** Commit: `feat(designsystem): add settings switch row`.

### Task 3: Dark mode item in `:feature:settings`

**Files** (all under `feature/settings/src/main/java/com/andura/settings/`):
- Modify: `feature/settings/build.gradle.kts`:
  - main: add `project(":library:data-settings")`;
  - test: junit and coroutines-test.
- Create: `domain/repository/SettingsRepository.kt`
- Create: `domain/usecases/ObserveDarkModeUseCase.kt`
- Create: `domain/usecases/SetDarkModeUseCase.kt`
- Create: `data/repository/SettingsRepositoryImpl.kt`
- Create: `presentation/SettingsViewState.kt`
- Create: `presentation/SettingsViewAction.kt`
- Create: `presentation/SettingsViewModel.kt`
- Modify: `presentation/SettingsScreen.kt`
- Modify: `feature/settings/src/main/res/values/strings.xml`:
  - `settings_dark_mode_title` = "Dark mode";
  - `settings_dark_mode_description` = "Use a dark theme across the app".
- Test: `feature/settings/src/test/java/com/andura/settings/presentation/SettingsViewModelTest.kt`
- Modify: `feature/settings/src/androidTest/.../SettingsScreenTest.kt`

**Interfaces:**
- Consumes: `SettingsLocalDataSource` (Task 1) and `SettingsSwitchItem` (Task 2).
- Produces:
  - `interface SettingsRepository { val darkMode: Flow<Boolean?>; suspend fun setDarkMode(enabled: Boolean) }`
  - `@Factory internal class SettingsRepositoryImpl(dataSource: SettingsLocalDataSource) : SettingsRepository`
  - `class ObserveDarkModeUseCase(repo) { operator fun invoke(): Flow<Boolean?> }` and `class SetDarkModeUseCase(repo) { suspend operator fun invoke(enabled: Boolean) }`, both `@Factory`.
  - `data class SettingsViewState(val darkMode: Boolean? = null)`
  - `sealed interface SettingsViewAction { data class DarkModeToggled(val enabled: Boolean) : SettingsViewAction }`
  - `@KoinViewModel class SettingsViewModel(observe, set)` with:
    - `val viewState: StateFlow<SettingsViewState>`, built from `observe().map(::SettingsViewState).stateIn(viewModelScope, WhileSubscribed(5_000), SettingsViewState())`;
    - `fun dispatchAction(action: SettingsViewAction)`.
  - `SettingsScreen(onBackClick: () -> Unit, modifier: Modifier = Modifier, viewModel: SettingsViewModel = koinViewModel())` delegates to a stateless `SettingsContent(state: SettingsViewState, onAction: (SettingsViewAction) -> Unit, onBackClick: () -> Unit, modifier: Modifier = Modifier)`.

The screen is the existing toolbar plus a `LazyColumn` with one item, a `SettingsSwitchItem` whose `checked = state.darkMode ?: isSystemInDarkTheme()`.

- [ ] **Step 1: Write the failing ViewModel tests.** Use a fake repository backed by `MutableStateFlow<Boolean?>`, with `Dispatchers.setMain(UnconfinedTestDispatcher())`.
  - `startsWithNothingSaved`: `viewState.value.darkMode == null` while collected.
  - `reflectsSavedChoice`: set the fake to `true` → `darkMode == true`.
  - `toggleSavesChoice`: `dispatchAction(DarkModeToggled(false))` → the fake's value is `false` and the state is `false`.
- [ ] **Step 2:** Run `./gradlew :feature:settings:testDebugUnitTest`. Expected: compile FAIL.
- [ ] **Step 3:** Implement the domain, data and presentation pieces listed above.
- [ ] **Step 4:** Re-run the step 2 command. Expected: 3 PASS.
- [ ] **Step 5: Update the UI tests** to use `SettingsContent`:
  - keep `showsSettingsTitle` and `backButtonCallsOnBackClick`;
  - `showsDarkModeItem`: the title and description are displayed;
  - `togglingDarkModeSendsAction`: with `state = SettingsViewState(darkMode = false)`, clicking "Dark mode" emits `DarkModeToggled(true)`.
- [ ] **Step 6:** Run `./gradlew :feature:settings:connectedDebugAndroidTest`. Expected: PASS.
- [ ] **Step 7:** Commit: `feat(settings): add dark mode item backed by saved preference`.

### Task 4: App theme and system bars follow the setting

**Files:**
- Modify: `app/build.gradle.kts`:
  - main: `project(":library:data-settings")`;
  - test: coroutines-test.
- Modify: `MovieAppApplication.kt`: add `DataSettingsModule().module`.
- Create: `app/src/main/java/com/andura/mymoviesapp/presentation/theme/AppThemeViewModel.kt`
- Modify: `MainActivity.kt`
- Test: `app/src/test/java/com/andura/mymoviesapp/presentation/theme/AppThemeViewModelTest.kt`

**Interfaces:**
- Consumes: `SettingsLocalDataSource` (Task 1).
- Produces:
  - `sealed interface AppThemeState { data object Loading; data class Ready(val darkMode: Boolean?) }`
  - `@KoinViewModel class AppThemeViewModel(dataSource: SettingsLocalDataSource)` with `val state: StateFlow<AppThemeState>`. It starts as `Loading` and uses `stateIn(viewModelScope, Eagerly, Loading)`.

**MainActivity changes:**
- `setContent` collects `state`. While it's `Loading`, draw nothing.
- On `Ready`, compute `dark = darkMode ?: isSystemInDarkTheme()` and call `MovieAppTheme(darkTheme = dark)`.
- Add `DisposableEffect(dark)`. It calls `enableEdgeToEdge(statusBarStyle = SystemBarStyle.auto(TRANSPARENT, TRANSPARENT) { dark }, navigationBarStyle = SystemBarStyle.auto(LightScrim, DarkScrim) { dark })`.
  - `LightScrim` is `0xe6FFFFFF` and `DarkScrim` is `0x801b1b1b`, the AndroidX defaults.
  - The initial `enableEdgeToEdge()` in `onCreate` stays.

**As built (deviations):**
- **Bar icons.** `SystemBarIcons(dark)` sets `WindowInsetsControllerCompat.isAppearanceLightStatusBars/NavigationBars`. It replaces `enableEdgeToEdge(SystemBarStyle…)`, which is deprecated as of activity 1.14 (Context7). It's the same mechanism the movie detail already uses.
- **First-frame hold.** Drawing nothing still showed the white window background for ~300 ms on a cold start. An `OnPreDrawListener` on `android.R.id.content` now holds the first draw until `state` is `Ready`, so the system launch screen stays up instead.
- **`AppModule`.** `:app` had no Koin module, so `AppModule` (`@ComponentScan("com.andura.mymoviesapp")`) is added and registered.

- [ ] **Step 1: Write the failing ViewModel tests.**
  - `startsLoadingThenReady`: with a fake source that hasn't emitted yet, `state.value == Loading`. After it emits `null`, the state is `Ready(null)`.
  - `readyCarriesSavedChoice`: source emits `true` → `Ready(true)`.
- [ ] **Step 2:** Run `./gradlew :app:testDebugUnitTest`. Expected: compile FAIL.
- [ ] **Step 3:** Implement the ViewModel, MainActivity and Koin changes.
- [ ] **Step 4:** Run `./gradlew assembleDebug test`. Expected: BUILD SUCCESSFUL, all tests PASS.
- [ ] **Step 5: Manual check** on the phone (emulator-5554) and the tablet (emulator-5556):
  1. On a fresh install, the switch matches the system. Flipping the system mode while nothing is saved updates the app and the switch.
  2. Flipping the switch re-themes Settings, then Home, the movie list and the split, immediately.
  3. Forced dark on a light system, and forced light on a dark system: the bar icons are readable.
  4. Kill and relaunch with a choice that differs from the system: no wrong-theme frame, and the choice persists.
  5. A movie detail opened full screen still has light status icons over its backdrop.
- [ ] **Step 6:** Commit: `feat(app): apply saved dark mode setting to theme and system bars`.
