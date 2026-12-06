# Lost Lib

Lost Lib is an Android application for organizing and tracking your personal library of anime, manga, and games.

Keep your collection in one place, track your progress, rate titles, and discover anime and manga through AniList.

## Features

- **Media library:** Manage anime, manga, and games in a single collection.
- **Progress tracking:** Organize titles using six statuses:
    - Planned
    - In Progress
    - Completed
    - Dropped
    - On Hold
    - Waiting
- **Ratings:** Rate titles from 1 to 5 stars.
- **Aliases:** Store alternative titles for easier identification.
- **Search and filters:** Search your library with full-text and fuzzy matching, and filter by media type, status, rating, or unrated items.
- **AniList integration:** Search for anime and manga using AniList and add results to your library.
- **Local storage:** Keep your library stored locally on your device.

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose and Material 3
- **Database:** Room with SQLite FTS4
- **Networking:** OkHttp
- **Image loading:** Coil 3
- **Asynchronous operations:** Kotlin Coroutines
- **Build system:** Gradle

## Requirements

- Android 8.0 (API 26) or later.
- Podman.
- Git.

The project uses a containerized Android build environment, so the Android SDK and JDK do not need to be installed on the host machine.

## Development Setup

Clone the repository:

```bash
git clone https://github.com/ldev1996/lost-lib.git
cd lost-lib
```

Build the development container image:

```bash
podman build \
  -t localhost/lost-lib-android:1 \
  -f Containerfile .
```

The `dev` script runs Gradle inside the container and keeps the Android SDK, Gradle cache, and Android configuration in persistent directories under `~/.cache/lost-lib`.

Make the script executable if necessary:

```bash
chmod +x dev
```

Accept the Android SDK licenses:

```bash
./dev sdkmanager --licenses
```

Install the required SDK packages:

```bash
./dev sdkmanager \
  "platform-tools" \
  "platforms;android-37.2" \
  "build-tools;36.0.0"
```

## Building

Build the debug APK:

```bash
./dev ./gradlew assembleDebug
```

The generated APK is located at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Build a release APK:

```bash
./dev ./gradlew assembleRelease
```

Build an Android App Bundle:

```bash
./dev ./gradlew bundleRelease
```

Release signing is not configured yet. The generated release APK is unsigned.

## Project Structure

The application follows a layered architecture:

```text
app/src/main/java/com/lostlib/
├── data/
│   ├── database/
│   ├── provider/
│   └── repository/
├── domain/
│   ├── model/
│   ├── provider/
│   └── repository/
└── ui/
    ├── components/
    ├── extensions/
    └── ...
```

- **Data:** Database, external providers, and repository implementations.
- **Domain:** Core models, provider contracts, and repository interfaces.
- **UI:** Compose screens, components, and presentation extensions.

## AniList

Lost Lib uses the [AniList GraphQL API](https://anilist.co/graphiql) to search for anime and manga.

AniList is an external service. Its availability and API behavior may affect search functionality.
