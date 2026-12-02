# My Movies App

This project is an app for learning/test new concepts and libraries about android development,
here we are using The Movie DB api to fetch data about movies and show to user the best movies,
upcoming movies and Now Playing movies, also you can search for movies by name and see the 
details about them.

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

## Principles used in this project
- SOLID
- Clean Architecture
- MVI
- Compose
- Offline First

## Modules

### :App
Main module, responsible for handle all the feature modules and the navigation. Using Single 
Activity approach and the Navigation 3 library.

### :Feature:Movie
Module responsible for implement the movies details and movie search. The data fetch is made by\
[Pagination 3](https://developer.android.com/topic/libraries/architecture/paging/v3-overview?hl=pt-br).
This module create a list of movies and the user can search by name. Also, the user can see the movie's 
details like description, rating, year and more.

### :Feature:Home

Module responsible for implement the home screen. Home screen is the main screen of the application
from there the user can access all the features.
- Implementation Home Screen in Compose.
- Create use cases to handle the data.

### :Core:Navigation

Module that implements the NavKeys (Navigation 3) used to navigate between screens.

### :Core:Network

Module responsible for the network connections, creating default configurations and interceptors.
Inside the module has a network connectivity check, to provide validation before made a internet call.

- The network connection is made using the library [Retrofit](https://github.com/lysine-dev/retrofit).
- The response is wrapped in a ResponseResult (Success or Fail).
- The interceptor is responsible for add the token to authentication in backend.

### :Core:DesignSystem

Module responsible for the design system. In thus module is defined the theme, dimens, typography and
colors used in the application, also is implemented composable components tha twill be used for all
the project.

### :Library:Models

Module is responsible for define the models that will be use in project

### :Library:Data-Movie

Module is responsible for define the movie data sources: Remote and Local. Through this module 
the features can access and save information about movies.

- The features just have access to the interface the provides the functions to save, delete and update the movies.
- For remote data is used Retrofit and local data Room.

## Sources
- [Shimmer Effect](https://proandroiddev.com/easiest-way-to-create-a-shimmer-effect-in-jetpack-compose-b56eae5e311e)

## Tools
- Gemini
- Claude Code