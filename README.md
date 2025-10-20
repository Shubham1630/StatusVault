# WhatsApp Status Viewer

A minimal Android app built with Kotlin and Jetpack Compose that allows you to view WhatsApp statuses (images and videos) from your local device.

## Features

- ✅ Fetch WhatsApp statuses from local storage
- ✅ Support for both WhatsApp and WhatsApp Business
- ✅ Display statuses in a clean grid layout
- ✅ Fullscreen preview for images
- ✅ Video playback with controls
- ✅ Proper permission handling for Android 10-14
- ✅ Dark theme UI
- ✅ MVVM architecture

## Requirements

- Android Studio Hedgehog or later
- Android SDK 34
- Minimum Android API 24 (Android 7.0)
- Target Android API 34 (Android 14)

## Architecture

The app follows MVVM (Model-View-ViewModel) architecture:

```
├── data/
│   ├── StatusItem.kt         # Data model
│   └── StatusRepository.kt   # Fetches statuses from storage
├── ui/
│   ├── StatusViewModel.kt    # Handles permissions and state
│   ├── StatusScreen.kt       # Main grid view
│   ├── FullscreenPreview.kt  # Image/video preview
│   ├── PermissionScreen.kt   # Permission request UI
│   └── theme/                # Material3 theme
└── MainActivity.kt           # Entry point
```

## Permissions

The app requires storage permissions to access WhatsApp statuses:

### Android 13+ (API 33+)
- `READ_MEDIA_IMAGES`
- `READ_MEDIA_VIDEO`

### Android 11-12 (API 30-32)
- `READ_EXTERNAL_STORAGE`
- `MANAGE_EXTERNAL_STORAGE` (for accessing WhatsApp directory)

### Android 10 and below (API 29-)
- `READ_EXTERNAL_STORAGE`
- `WRITE_EXTERNAL_STORAGE`

## WhatsApp Status Paths

The app checks the following paths for WhatsApp statuses:

1. `/Android/media/com.whatsapp/WhatsApp/Media/.Statuses` (Android 11+)
2. `/Android/media/com.whatsapp.w4b/WhatsApp Business/Media/.Statuses` (WhatsApp Business, Android 11+)
3. `/WhatsApp/Media/.Statuses` (Android 10 and below)
4. `/WhatsApp Business/Media/.Statuses` (WhatsApp Business, Android 10 and below)

## Dependencies

```kotlin
// Core
androidx.core:core-ktx:1.12.0
androidx.lifecycle:lifecycle-runtime-ktx:2.7.0
androidx.activity:activity-compose:1.8.2

// Compose
androidx.compose:compose-bom:2024.02.00
androidx.compose.ui:ui
androidx.compose.material3:material3
androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0

// Image loading
io.coil-kt:coil-compose:2.5.0

// Video playback
androidx.media3:media3-exoplayer:1.8.0
androidx.media3:media3-ui:1.8.0
```

## Build & Run

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Connect an Android device or start an emulator
5. Run the app

```bash
./gradlew assembleDebug
```

## Usage

1. Launch the app
2. Grant required storage permissions
3. For Android 11+, grant "All files access" permission
4. The app will automatically scan for WhatsApp statuses
5. Tap on any status to view in fullscreen
6. For videos, use playback controls
7. Tap the close button or swipe to exit fullscreen

## Notes

- The app only reads statuses; it does not save or modify them
- Statuses are displayed in reverse chronological order (newest first)
- Both images and videos are supported
- The app uses dark theme by default

## Troubleshooting

**No statuses found?**
- Make sure WhatsApp is installed
- Ensure there are active statuses to view
- Check that storage permissions are granted
- For Android 11+, verify "All files access" permission is granted

**Permission denied errors?**
- Go to Settings → Apps → WhatsApp Status Viewer → Permissions
- Enable all storage permissions
- For Android 11+, enable "All files access"

## License

This project is for educational purposes only.
