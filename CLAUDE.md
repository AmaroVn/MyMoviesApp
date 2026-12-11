# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Android learning app that consumes The Movie DB (TMDB) v3 API: home screen with upcoming / popular ("best") / now-playing / discover movie rows, a paginated + searchable movie list, and a movie detail screen. Stated principles (README): SOLID, Clean Architecture, MVI, Jetpack Compose, offline first. Note: the README mentions Room for local data, but no Room/local data source exists yet; everything is remote.

## Build & test

Gradle Kotlin DSL with a version catalog (`gradle/libs.versions.toml`). AGP 9.x (Kotlin is built in, so modules don't apply `kotlin-android`), Kotlin 2.4, Gradle daemon JVM 21, Java 11 bytecode, minSdk 29, compileSdk 37. Configuration cache is on.

```bash
./gradlew assembleDebug                      # build the app
./gradlew installDebug                       # install on a connected device/emulator
./gradlew test                               # all JVM unit tests
./gradlew :feature:movie:testDebugUnitTest   # one module's unit tests
./gradlew :feature:movie:testDebugUnitTest --tests "com.andura.movie.ExampleUnitTest"   # single test class (append .methodName for one method)
./gradlew connectedAndroidTest               # instrumented tests (needs a device)
./gradlew lint
./gradlew detekt                             # static analysis, all modules (also runs as part of `check`)
./gradlew :feature:movie:detekt              # one module
```

**Detekt.** Applied to every module from the root `build.gradle.kts` (detekt 2.x + Compose Rules). Shared config: `config/detekt/detekt.yml` (only overrides on top of detekt's defaults). Each module has a `detekt-baseline.xml` holding pre-existing findings; new code must pass without new findings. Fix findings rather than adding them to the baseline; regenerate with `./gradlew detektBaseline` only to deliberately accept the current state (e.g. after cleaning up baselined issues). Reports: `<module>/build/reports/detekt/`.

Tests are currently only the Android Studio `Example*Test` placeholders.

## Module graph

```
:app ──► :feature:home, :feature:movie
            │
            ├─► :library:data-movie ──► :core:network, :library:models, :core:navigation
            ├─► :core:designsystem   (theme, dimens, shared Compose components, shimmer)
            ├─► :core:navigation     (Navigation 3 NavKeys)
            └─► :library:models      (domain models, e.g. Movie)
```

Package root is `com.andura.*` (`com.andura.mymoviesapp`, `com.andura.home`, `com.andura.movie`, `com.andura.data.movie`, `com.andura.network`, ...).

## Architecture

**Navigation (Navigation 3, single activity).** All routes are `@Serializable` `NavKey`s in `:core:navigation` (`HomeNav`, `MovieNav.MovieList(feature)`, `MovieNav.MovieDetail(...)`). The back stack and `entryProvider` live in `app/.../presentation/MainActivity.kt` (`StartNavigation`). Feature screens never navigate themselves: they receive an `onNavigate: (NavKey) -> Unit` callback and the app pushes onto the back stack. Adding a screen = add a NavKey + add an `entry<...>` in `MainActivity`.

**DI (Koin with annotations + KSP).** Each module has a `@Module @ComponentScan("<package>")` class (`NetworkModule`, `DataMovieModule`, `HomeModule`, `MovieModule`); classes are registered with `@Single` / `@Factory` / `@KoinViewModel` and picked up by the scan. The generated `.module` extensions are wired in `MovieAppApplication.startKoin`. A new Gradle module with DI needs its own `@Module` class, `ksp(libs.koin.ksp.compiler)`, and an entry in `startKoin`. ViewModels are obtained in composables via `koinViewModel()`.

**Data layer (`:library:data-movie`).** `MovieAPI` (Retrofit) → `MovieRemoteDataSource` (the public interface features depend on; impl is `internal`) → maps `*Response` DTOs to `com.andura.models.Movie` via `MoviesResponseExt`, building poster/backdrop URLs from `URLByEnvironment`. Non-paged calls return `ResponseResult<T>`; paged calls return `Flow<PagingData<Movie>>` from a `Pager` over `MoviePagingSource`.

**Network (`:core:network`).** Provides the `Retrofit`/`OkHttpClient` singletons, `HeaderInterceptor` (adds TMDB bearer token + accept header; the token comes from `BuildConfig.TMDB_API_TOKEN`, generated in `core/network/build.gradle.kts` from `tmdb.api.token` in `local.properties` or the `TMDB_API_TOKEN` env var; never hard-code it), logging interceptor (enabled because `isProduction` is hard-coded `false`), `URLByEnvironment` (base/image URLs), `CoroutinesDispatcherProvider` (use its `io` instead of `Dispatchers.IO` directly), and `ConnectivityChecker`. Responses are converted with `Response<T>.handleResponse(mapper)` into the `ResponseResult.Success/Fail` sealed class; consume with the `onSuccess { } / onError { }` extensions.

**Features (Clean Architecture + MVI).** Each feature is split into `data/` (repository impl), `domain/` (repository interface + use cases with `operator fun invoke`), `presentation/` (Compose screens, ViewModels). MVI pieces per screen: `*ViewState` (sealed, exposed as `StateFlow`), `*ViewAction` (user intents), `*ViewEvent` (one-shot effects like `Navigate(navKey)`, exposed as `SharedFlow`). Lists in state use `kotlinx.collections.immutable` (`ImmutableList`) for Compose stability.
- `:feature:home` uses one ViewModel per home row (`UpcomingMoviesViewModel`, `BestMoviesViewModel`, `NowPlayingMoviesViewModel`, `DiscoverMoviesViewModel`), all created in `MainActivity` and passed into `HomeScreen`.
- `:feature:movie` contains both the list (`list/`) and detail (`detail/`) screens. `MovieListViewModel` combines feature name + debounced search query + reload trigger with `flatMapLatest` into a cached `PagingData` flow.

**Feature-name routing gotcha.** "See all" passes a feature string through `MovieNav.MovieList(feature)` down to `MoviePagingSource`, which picks the TMDB endpoint by comparing against `FeatureName.X.name` (the enum constant name, e.g. `"BEST_MOVIES"`, not the lowercase constructor argument, which is unused). Unknown values fall back to popular movies.
