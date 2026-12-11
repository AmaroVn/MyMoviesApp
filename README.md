# My Movies App

This project is an app for learning and testing new concepts and libraries in Android development.
It uses [The Movie DB (TMDB)](https://www.themoviedb.org/) API to fetch movies and shows the
upcoming, best, now playing and discover movies. You can search movies by name, see their details,
save your favorites and switch between a light and a dark theme.

## Screenshots

| | Home | Movie list | Movie details | Settings |
|---|---|---|---|---|
| **Light** | <img src="docs/images/home_light.jpg" width="180" alt="Home screen in light mode"/> | <img src="docs/images/list_light.jpg" width="180" alt="Movie list in light mode"/> | <img src="docs/images/detail_light.jpg" width="180" alt="Movie details in light mode"/> | <img src="docs/images/settings_light.jpg" width="180" alt="Settings in light mode"/> |
| **Dark** | <img src="docs/images/home_dark.jpg" width="180" alt="Home screen in dark mode"/> | <img src="docs/images/list_dark.jpg" width="180" alt="Movie list in dark mode"/> | <img src="docs/images/detail_dark.jpg" width="180" alt="Movie details in dark mode"/> | <img src="docs/images/settings_dark.jpg" width="180" alt="Settings in dark mode"/> |

## Features

- **Home:** rows of upcoming, best, now playing and discover movies, each with a **See all** list.
- **My Favorites:** tap the heart on a movie's details to save it on the device. Once at least one
  movie is saved, a **My Favorites** row shows first on the home screen (most recent first), with
  its own **See all** list.
- **Movie list:** paginated list with search by name.
- **Movie details:** backdrop, rating, release date, synopsis, share and favorite buttons.
- **Settings:** a dark mode switch (see [Settings](#settings)).
- **Wide screens:** on tablets and other wide windows the movie list and the details show side by
  side.

## Settings

Open **Settings** from the gear button at the top right of the home screen.

| Setting | What it does |
|---|---|
| **Dark mode** | Turns the dark theme on or off for the whole app. |

How the dark mode setting works:

- Until you touch the switch, the app **follows the phone's system theme**, and the switch shows
  the system's current state.
- The first time you flip it, your choice is **saved** (Jetpack DataStore) and the app stops
  following the system theme. The choice is kept across restarts.
- There's no "follow system" option yet. Clearing the app's data resets it to following the system.

Settings is built as a list of items, so new settings can be added as new rows. The storage lives
in `:library:data-settings` and the screen in `:feature:settings`.

## Setup: TMDB API token

The app needs a TMDB API Read Access Token to fetch movies. The token is not committed to the
repository; it is read from `local.properties` at build time.

1. Create a free account at [themoviedb.org](https://www.themoviedb.org/signup).
2. Go to **Settings > API** ([themoviedb.org/settings/api](https://www.themoviedb.org/settings/api))
   and copy the **API Read Access Token** (the long token starting with `eyJ`, not the short API Key).
3. Open `local.properties` in the project root (Android Studio creates it; create it if missing) and add:

   ```properties
   tmdb.api.token=YOUR_API_READ_ACCESS_TOKEN
   ```

4. Sync Gradle and run the app.

`local.properties` is listed in `.gitignore`, so the token stays on your machine. On CI you can set
the `TMDB_API_TOKEN` environment variable instead. If no token is found the app still builds, but
every API call returns `401 Unauthorized`.

## Build, test and check

Requirements: Android Studio with JDK 21 for Gradle. The app targets Android 10 (API 29) and up.

```bash
./gradlew assembleDebug          # build the app
./gradlew installDebug           # install on a connected device or emulator
./gradlew test                   # JVM unit tests
./gradlew connectedAndroidTest   # instrumented tests (needs a device)
./gradlew detekt                 # static analysis (detekt + Compose rules)
./gradlew lint                   # Android lint
```

Detekt uses the shared config in `config/detekt/detekt.yml`. Each module has a
`detekt-baseline.xml` for findings that existed before detekt was added; new code must pass
without new findings.

## Tech stack

- [Kotlin](https://kotlinlang.org/) and [Jetpack Compose](https://developer.android.com/compose) (Material 3)
- [Navigation 3](https://developer.android.com/guide/navigation/navigation-3) with a single activity
- [Koin](https://insert-koin.io/) with annotations and KSP for dependency injection
- [Retrofit](https://github.com/square/retrofit) and OkHttp for the network
- [Paging 3](https://developer.android.com/topic/libraries/architecture/paging/v3-overview) for paginated lists
- [Room](https://developer.android.com/training/data-storage/room) for favorite movies
- [DataStore Preferences](https://developer.android.com/topic/libraries/architecture/datastore) for settings
- [Coil](https://coil-kt.github.io/coil/) for images
- Kotlin Coroutines and Flow, kotlinx.serialization, kotlinx.collections.immutable
- [detekt](https://detekt.dev/) with [Compose Rules](https://mrmans0n.github.io/compose-rules/) for static analysis

## Principles used in this project
- SOLID
- Clean Architecture
- MVI
- Compose
- Offline First (favorites and settings are stored on the device; movie rows still come from the network)

## Modules

```
:app ──► :feature:home, :feature:movie, :feature:settings
            │
            ├─► :library:data-movie ────► :core:network, :library:models, :core:navigation
            ├─► :library:data-settings
            ├─► :core:designsystem   (theme, dimens, shared Compose components)
            ├─► :core:navigation     (Navigation 3 NavKeys)
            └─► :library:models      (domain models, e.g. Movie)
```

### :App
Main module, responsible for wiring all the feature modules and the navigation. It uses the
Single Activity approach and the Navigation 3 library, and applies the saved theme.

### :Feature:Home

Module responsible for the home screen, the main screen of the application. From there the user
can access all the features.
- Home screen in Compose, with one ViewModel per row (including My Favorites).
- Use cases to handle the data.

### :Feature:Movie
Module responsible for the movie list, search and movie details. The list is loaded with
[Paging 3](https://developer.android.com/topic/libraries/architecture/paging/v3-overview).
The user can search by name and see a movie's details like synopsis, rating and release date,
and save or remove it from favorites.

### :Feature:Settings

Module responsible for the settings screen: a list of settings items, starting with the dark mode
switch. It follows the same `data` / `domain` / `presentation` (MVI) split as the other features.

### :Core:Navigation

Module that implements the NavKeys (Navigation 3) used to navigate between screens.

### :Core:Network

Module responsible for the network connections, creating default configurations and interceptors.
It also has a network connectivity check, to validate the connection before making a call.

- The network connection is made using the library [Retrofit](https://github.com/square/retrofit).
- The response is wrapped in a ResponseResult (Success or Fail).
- The interceptor adds the authentication token to every request.

### :Core:DesignSystem

Module responsible for the design system. It defines the theme (light and dark), dimens,
typography and colors used in the application, and the Compose components shared by the whole
project (toolbar, movie cards, settings items, shimmer).

### :Library:Models

Module responsible for defining the models used in the project.

### :Library:Data-Movie

Module responsible for the movie data sources: Remote and Local. Through this module the features
can fetch movies and save their favorites.

- The features only have access to the interfaces that provide the functions to fetch, save and
  remove movies.
- Remote data uses Retrofit; local data (favorites) uses Room.

### :Library:Data-Settings

Module responsible for storing the user's settings with Jetpack DataStore Preferences. The
features only see the `SettingsLocalDataSource` interface.

## Sources
- [Shimmer Effect](https://proandroiddev.com/easiest-way-to-create-a-shimmer-effect-in-jetpack-compose-b56eae5e311e)

## Tools
- Gemini
- Claude Code
