# Lost & Found (Android, Kotlin + Firebase)

An Android app where people report items they have lost or found. They can browse and search reports, save favourites and pin the place on a map. When a "found" report matches an earlier "lost" report, the app shows a notification.

This was my individual final project for a university Android development course. I wrote it in Kotlin with Android Studio. The repository contains the source as submitted, with only the secrets removed (see [Configuration](#configuration)).

## Features

| Area | What it does | Where |
|---|---|---|
| Accounts | Email and password sign-in and registration with Firebase Authentication; a Google Sign-In flow (needs your own OAuth client ID) | `MainActivity.kt`, `RegisterActivity.kt` |
| Reports | Create a lost or found report with title, description, category, date, location, contact and an optional image | `AddItemActivity.kt`, `LostFoundItem.kt` |
| Draft saving | The report form is saved to `SharedPreferences` and restored, so unfinished input survives leaving the screen | `AddItemActivity.kt` |
| Location | Google Maps picker that centres on the user's last known position (fused location provider); tap to drop a marker | `SelectLocationActivity.kt` |
| Browse and search | A live list from Firebase Realtime Database, filtered as you type | `HomeFragment.kt`, `ItemAdapter.kt` |
| Matching | On a new "found" report, the app looks for "lost" reports with the same category and location and posts a local "Match Found" notification | `AddItemActivity.kt` (`checkAndNotifyIfMatch`) |
| Favourites | Bookmark reports locally (`SharedPreferences`) and view them on their own screen | `FavoritesManager.kt`, `FavoritesActivity.kt` |
| Item details | A details screen where the owner can mark a report as resolved | `ItemDetailActivity.kt` |
| Profile | The signed-in user's own reports | `ProfileActivity.kt` |

**Stack:**
- Kotlin, View Binding and XML layouts with Material Components
- Firebase Authentication and Firebase Realtime Database
- Google Maps SDK and Play Services Location
- Glide (with kapt)
- Android Gradle Plugin 8.9, Kotlin 2.0.21 and Gradle 8.11.1, with `compileSdk 35` and `minSdk 27`

## Project layout

```
app/src/main/java/com/example/finalproject/   Activities, fragment, adapter, data model, favourites manager
app/src/main/res/layout/                     Screens and the list card
app/src/main/AndroidManifest.xml             Permissions and activities; Maps key comes from a placeholder
app/build.gradle.kts                         Reads MAPS_API_KEY from local.properties
gradle/libs.versions.toml                    Version catalog
```

## Configuration

Secrets and machine-specific files are **not** in this repository. To build it:

1. Create a Firebase project and add an Android app with the package name `com.example.finalproject`. Enable Email/Password authentication and Realtime Database.
2. Download your own `google-services.json` and put it in `app/`.
3. Create `local.properties` in the project root:
   ```properties
   sdk.dir=<path to your Android SDK>
   MAPS_API_KEY=<your Google Maps Android API key>
   ```
4. *(Optional, for Google Sign-In)* Replace `YOUR_WEB_CLIENT_ID_HERE` in `app/src/main/res/values/strings.xml` with the web client ID of your Firebase project.
5. Open the project in Android Studio and run it, or run `./gradlew assembleDebug`.

## Known limitations

I am documenting these honestly rather than changing the submitted code:

- **Images.** A report stores the image as a local `content://` URI rather than uploading it to Firebase Storage. The picture therefore only displays on the device that created the report. The Storage and Messaging dependencies are declared but not used.
- **Matching.** It is a simple exact match on category and location text, and it runs on the device that posts the report. A production version would use a backend function and push notifications.
- **Build file.** It declares some dependencies twice, both through the version catalog and as literal coordinates.
- **Package name.** It is still the Android Studio default (`com.example.finalproject`).
- **Missing pieces.** There are no automated tests beyond the Android Studio template stubs, and no screenshots.

## Verification for this upload

- Before publishing, the API key was taken out of the manifest and the Firebase configuration file was removed. A scan found no keys or credentials in the files.
- A local build of this cleaned copy got through manifest processing with the key placeholder. The full compile could not finish offline because one dependency (the Glide annotation processor) was not in the local Gradle cache. It has **not** been re-verified on a clean machine since the course.

## Licence

No licence is granted. All rights reserved. You may read the code; please ask before reusing it.
