# Lost & Found (Android, Kotlin + Firebase)

An Android app where people report items they have lost or found. Users browse and search reports, save favourites and pin the place on a map. When a "found" report matches an earlier "lost" report, the app notifies the user.

Final project for a university Android development course, developed collaboratively with Ahmad Magdy Rashad using Kotlin and Android Studio.

## Features

| Area | What it does | Where |
|---|---|---|
| Accounts | Email and password sign-in and registration with Firebase Authentication, plus a Google Sign-In flow | `MainActivity.kt`, `RegisterActivity.kt` |
| Reports | Create a lost or found report with title, description, category, date, location, contact and an optional image | `AddItemActivity.kt`, `LostFoundItem.kt` |
| Draft saving | The report form is saved to `SharedPreferences` and restored, so unfinished input survives leaving the screen | `AddItemActivity.kt` |
| Location | A Google Maps picker that centres on the user's last known position (fused location provider); tap to drop a marker | `SelectLocationActivity.kt` |
| Browse and search | A live list backed by Firebase Realtime Database, filtered as you type | `HomeFragment.kt`, `ItemAdapter.kt` |
| Matching | When a "found" report is posted, the app searches for "lost" reports with the same category and location and raises a "Match Found" notification | `AddItemActivity.kt` (`checkAndNotifyIfMatch`) |
| Favourites | Bookmark reports locally and view them on their own screen | `FavoritesManager.kt`, `FavoritesActivity.kt` |
| Item details | A details screen where the owner can mark a report as resolved | `ItemDetailActivity.kt` |
| Profile | The signed-in user's own reports | `ProfileActivity.kt` |

## Architecture and technology

- **UI:** activities and a fragment with View Binding, XML layouts and Material Components; a `RecyclerView` adapter with Glide for images.
- **Data:** Firebase Realtime Database holds the reports; the list listens for changes, so new reports appear without a refresh. Favourites and drafts are stored locally in `SharedPreferences`.
- **Identity:** Firebase Authentication (email/password and Google).
- **Location:** Google Maps SDK and Play Services Location.
- **Notifications:** a notification channel and local notifications for matches.
- **Build:** Android Gradle Plugin 8.9, Kotlin 2.0.21, Gradle 8.11.1, `compileSdk 35`, `minSdk 27`, with a Gradle version catalog.

## Project layout

```
app/src/main/java/com/example/finalproject/   Activities, fragment, adapter, data model, favourites manager
app/src/main/res/layout/                     Screens and the list card
app/src/main/AndroidManifest.xml             Permissions and activities
app/build.gradle.kts                         Module build; reads MAPS_API_KEY from local.properties
gradle/libs.versions.toml                    Version catalog
```

## Build and run

Firebase configuration and API keys are supplied locally and are not part of the repository.

1. Create a Firebase project and add an Android app with the package name `com.example.finalproject`. Enable Email/Password authentication and Realtime Database.
2. Download the project's `google-services.json` into `app/`.
3. Create `local.properties` in the project root:
   ```properties
   sdk.dir=<path to your Android SDK>
   MAPS_API_KEY=<your Google Maps Android API key>
   ```
4. *(Optional, for Google Sign-In)* Replace `YOUR_WEB_CLIENT_ID_HERE` in `app/src/main/res/values/strings.xml` with the web client ID of your Firebase project.
5. Open the project in Android Studio and run it, or run `./gradlew assembleDebug`.

## Contributors

- **Marwan Mshati** – Co-developer
- **Ahmad Magdy Rashad** – Co-developer

This project was developed collaboratively as part of a university Android development course.


## Licence

All rights reserved; no open-source licence is granted. Please ask before reusing the code.
