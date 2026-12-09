# Settings Module Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a `:feature:settings` module with an empty Settings screen reachable from a gear icon on Home.

**Architecture:** New Android library module set up like `:feature:home` (Compose + KSP + Koin annotations), exposing `SettingsScreen`. Route `SettingsNav.Settings` lives in `:core:navigation`; `:app` wires the entry and the Koin module; Home gets a gear `ToolbarAction`.

**Tech Stack:** Kotlin 2.4, AGP 9, Jetpack Compose (material3), Navigation 3, Koin annotations/KSP.

**Spec:** `docs/superpowers/specs/2026-12-09-settings-module-design.md`

## Global Constraints

- Package root `com.andura.settings`; namespace `com.andura.settings`; minSdk 29, compileSdk 37, Java 11.
- Reuse `MovieToolbar`, `ToolbarAction`, `MovieAppTheme` from `:core:designsystem`.
- User-facing strings in `strings.xml`.
- No ViewModel, data or domain layer yet.

## Review Focus

1. Back from Settings (toolbar button and system back) returns to Home without popping the root, even on a fast double tap. Existing `popBackStack` guard; verified manually.
2. Settings on a wide tablet window is full screen, not shown in the list–detail split. It has no pane metadata; verified manually on the tablet.
3. Dark mode: the screen body uses `colors.surface`, never a hard-coded color. Previews in light and dark.
4. The gear icon has a content description, so TalkBack can announce it. Covered by the UI test, which finds the button by that description.
5. Koin start-up does not crash with the new module registered. Verified by launching the app.

---

### Task 1: `:feature:settings` module with `SettingsScreen`

**Files:**
- Modify: `settings.gradle.kts` (add `include(":feature:settings")`)
- Create: `feature/settings/build.gradle.kts`, `.gitignore`, `consumer-rules.keep`, `src/main/keepRules/rules.keep`, `src/main/AndroidManifest.xml` (copied from `:feature:home`)
- Create: `feature/settings/src/main/java/com/andura/settings/di/SettingsModule.kt`
- Create: `feature/settings/src/main/java/com/andura/settings/presentation/SettingsScreen.kt`
- Create: `feature/settings/src/main/res/values/strings.xml`: `settings_title` = "Settings"
- Test: `feature/settings/src/androidTest/java/com/andura/settings/presentation/SettingsScreenTest.kt`

**Interfaces:**
- Produces: `@Composable fun SettingsScreen(onBackClick: () -> Unit, modifier: Modifier = Modifier)`; `@Module @ComponentScan("com.andura.settings") class SettingsModule`.

Dependencies:
- **main:** `:core:designsystem`, `libs.compose.material`, `libs.androidx.runtime`, `libs.androidx.ui.tooling.preview`, `libs.koin.annotations`, `ksp(libs.koin.ksp.compiler)`, `libs.kotlinx.collections`.
- **debug:** `debugImplementation(libs.androidx.ui.tooling)` and `debugImplementation(libs.androidx.ui.test.manifest)`.
- **test:** `libs.junit`.
- **androidTest:** `libs.androidx.junit`, `libs.androidx.espresso.core`, `libs.androidx.ui.test.junit4`.

- [ ] **Step 1: Write the failing UI test.** Wrap the screen in `MovieAppTheme`. Tests:
  - `showsSettingsTitle`: the node with text "Settings" is displayed.
  - `backButtonCallsOnBackClick`: clicking the toolbar's back button sets a flag to true. Find the button by the content description `MovieToolbar` uses.
- [ ] **Step 2:** Run `./gradlew :feature:settings:connectedDebugAndroidTest`. Expected: compile failure, because `SettingsScreen` is not defined yet.
- [ ] **Step 3: Implement `SettingsScreen`.**
  - A `Scaffold` with `containerColor = MovieAppTheme.colors.surface`.
  - `topBar = MovieToolbar(title = stringResource(R.string.settings_title), onBackClick = onBackClick)`.
  - An empty `Box(Modifier.padding(padding).fillMaxSize())`.
  - Add light and dark `@Preview`s.
- [ ] **Step 4:** Re-run the step 2 command. Expected: 2 tests PASS.
- [ ] **Step 5:** Commit with the commit skill: `feat(settings): add settings feature module with empty screen`.

### Task 2: Navigation, DI and Home entry point

**Files:**
- Create: `core/navigation/src/main/java/com/andura/navigation/keys/settings/SettingsNav.kt`: `@Serializable sealed interface SettingsNav : NavKey { @Serializable data object Settings : SettingsNav }`
- Modify: `app/build.gradle.kts`: add `implementation(project(":feature:settings"))`
- Modify: `MovieAppApplication.kt`: add `SettingsModule().module` to `modules(...)`
- Modify: `MainActivity.kt`: add `entry<SettingsNav.Settings> { SettingsScreen(onBackClick = popBackStack) }`, with no pane metadata
- Modify: `HomeScreen.kt`: pass `actions = persistentListOf(ToolbarAction(Icons.Default.Settings, stringResource(R.string.home_settings), onClick = { onNavigate(SettingsNav.Settings) }))` to the Home `MovieToolbar`
- Create: `feature/home/src/main/res/values/strings.xml`: `home_settings` = "Settings"
- Modify: `feature/home/build.gradle.kts`: add `implementation(libs.material.icon)`

**Interfaces:**
- Consumes: `SettingsScreen` and `SettingsModule` from Task 1.
- Produces: `SettingsNav.Settings`.

- [ ] **Step 1:** Make the changes above.
- [ ] **Step 2:** Run `./gradlew assembleDebug test`. Expected: BUILD SUCCESSFUL, all unit tests pass.
- [ ] **Step 3: Manual check.** Install on the phone (emulator-5554) and the tablet (emulator-5556), in light and dark mode, and confirm:
  - The gear opens Settings.
  - The toolbar back and system back both return to Home.
  - A fast double back stays on Home.
  - On the tablet in landscape, Settings is full screen.
- [ ] **Step 4:** Commit with the commit skill: `feat(app): open settings from the home toolbar`.
