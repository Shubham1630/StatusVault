# WhatsApp Status Viewer

A minimal Android app built with Kotlin and Jetpack Compose that allows users to view WhatsApp statuses (images and videos) from their local device.

## Features

- **Storage Permissions**: Handles storage permissions correctly for Android 10-14
- **Status Fetching**: Automatically fetches WhatsApp statuses from local device storage
- **Grid Display**: Shows statuses in a clean LazyVerticalGrid layout
- **Fullscreen Preview**: Tap any status to view it in fullscreen
- **Dark Theme**: Clean, modern dark theme UI
- **MVVM Architecture**: Follows MVVM pattern with Repository pattern

## Requirements

- Android 10 (API 29) or higher
- WhatsApp installed on device
- Storage permissions granted

## Project Structure

```
app/
├── src/main/java/com/whatsappstatusviewer/
│   ├── data/
│   │   └── StatusRepository.kt          # Repository for fetching statuses
│   ├── domain/
│   │   └── StatusItem.kt               # Data model for status items
│   ├── ui/
│   │   ├── StatusViewModel.kt          # ViewModel for status management
│   │   ├── StatusGridScreen.kt         # Main grid UI
│   │   ├── FullscreenPreviewScreen.kt  # Fullscreen preview dialog
│   │   └── PermissionHandler.kt        # Permission management
│   └── MainActivity.kt                 # Main activity
├── src/main/res/
│   ├── values/
│   │   ├── strings.xml                 # String resources
│   │   ├── colors.xml                  # Color definitions
│   │   └── themes.xml                  # Theme definitions
│   └── AndroidManifest.xml             # App manifest with permissions
└── build.gradle.kts                    # App-level build configuration
```

## Key Components

### Data Layer
- **StatusItem**: Data class representing a status with file, type, and metadata
- **StatusRepository**: Handles file system access to WhatsApp status directory

### UI Layer
- **StatusViewModel**: Manages UI state and business logic
- **StatusGridScreen**: Main screen with LazyVerticalGrid
- **FullscreenPreviewScreen**: Dialog for fullscreen media viewing
- **PermissionHandler**: Manages storage permissions for different Android versions

### Permissions
The app requests appropriate permissions based on Android version:
- Android 13+: `READ_MEDIA_IMAGES` and `READ_MEDIA_VIDEO`
- Android 10-12: `READ_EXTERNAL_STORAGE`

## How to Build

1. Open the project in Android Studio
2. Sync Gradle files
3. Build and run on an Android device (API 29+)

## Usage

1. Launch the app
2. Grant storage permissions when prompted
3. View your WhatsApp statuses in the grid
4. Tap any status to view it in fullscreen
5. Tap outside or use back button to close fullscreen view

## Technical Details

- **Minimum SDK**: 29 (Android 10)
- **Target SDK**: 34 (Android 14)
- **UI Framework**: Jetpack Compose
- **Image Loading**: Coil
- **Architecture**: MVVM with Repository pattern
- **Permissions**: Runtime permission handling for all Android versions

## Notes

- The app only reads WhatsApp statuses, it doesn't modify or save them
- Video preview shows a play button overlay (actual video playback would require ExoPlayer)
- Statuses are sorted by last modified date (newest first)
- The app follows Material Design 3 guidelines with a dark theme
