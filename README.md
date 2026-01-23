# Movie Browser

Android mini-application for browsing movies using The Movie Database (TMDB) API.
The app allows users to view popular movies, see detailed information, and manage a list of favorite movies.

## Features
- Browse a list of popular movies
- View movie details (poster, description, release year)
- Add/remove movies to favorites
- Separate screen for favorite movies

## API
This project uses **The Movie Database (TMDB) API**.
Authentication is done via **API Read Access Token (Bearer token)**.
Add your TMDB Read Access Token to `~/.gradle/gradle.properties` or `local.properties`:
   ```properties
   TMDB_TOKEN=your_tmdb_read_access_token
