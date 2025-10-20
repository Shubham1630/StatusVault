# Build Instructions

## Quick Start

1. **Open in Android Studio**
   ```bash
   # Open Android Studio and select "Open an Existing Project"
   # Navigate to this project directory
   ```

2. **Sync Gradle**
   - Android Studio will automatically prompt to sync Gradle
   - Wait for sync to complete

3. **Run the App**
   - Connect an Android device via USB (with USB debugging enabled) OR
   - Start an Android emulator
   - Click the "Run" button (green play icon) in Android Studio
   - Or use: `./gradlew installDebug`

## Manual Build

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Install on connected device
./gradlew installDebug

# Run tests
./gradlew test
```

The APK will be generated at:
- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release: `app/build/outputs/apk/release/app-release.apk`

## Testing on Device

### Prerequisites
1. Enable Developer Options on your Android device:
   - Go to Settings → About Phone
   - Tap "Build Number" 7 times

2. Enable USB Debugging:
   - Go to Settings → Developer Options
   - Enable "USB Debugging"

### Running
1. Connect your device via USB
2. Accept USB debugging prompt on device
3. Run: `./gradlew installDebug`
4. Open the app on your device

## Permissions Setup

When you first run the app:

1. **Initial Permission Request**
   - The app will ask for storage permissions
   - Tap "Grant Permission"

2. **For Android 11+ (All Files Access)**
   - You'll be redirected to Settings
   - Find "WhatsApp Status Viewer"
   - Enable "Allow access to manage all files"

3. **Return to App**
   - Press back or switch back to the app
   - The app will automatically load statuses

## Troubleshooting

### Gradle Sync Failed
```bash
# Clear Gradle cache
./gradlew clean

# Invalidate caches in Android Studio:
# File → Invalidate Caches / Restart → Invalidate and Restart
```

### Build Errors
```bash
# Update Gradle wrapper
./gradlew wrapper --gradle-version=8.5

# Check Java version (should be Java 17 or 11)
java -version
```

### Device Not Detected
```bash
# Check connected devices
adb devices

# Restart ADB if needed
adb kill-server
adb start-server
```

## Project Structure

```
app/
├── src/main/
│   ├── AndroidManifest.xml          # Permissions & app config
│   ├── java/.../
│   │   ├── MainActivity.kt          # Entry point
│   │   ├── data/
│   │   │   ├── StatusItem.kt        # Data model
│   │   │   └── StatusRepository.kt  # Fetches statuses
│   │   └── ui/
│   │       ├── StatusViewModel.kt   # Business logic
│   │       ├── StatusScreen.kt      # Main grid view
│   │       ├── FullscreenPreview.kt # Preview screen
│   │       ├── PermissionScreen.kt  # Permission UI
│   │       └── theme/               # Material3 theme
│   └── res/                         # Resources
└── build.gradle.kts                 # Dependencies
```

## Dependencies

All dependencies are managed through Gradle version catalogs in `gradle/libs.versions.toml`.

Main libraries:
- Jetpack Compose (UI)
- Material3 (Design)
- Coil (Image loading)
- ExoPlayer (Video playback)
- AndroidX Lifecycle (ViewModel)

## Next Steps

After successful build:
1. Install WhatsApp on your test device
2. View some WhatsApp statuses
3. Open this app and grant permissions
4. You should see the statuses in a grid!

## Notes

- The app requires Android 7.0 (API 24) or higher
- For best results, test on Android 11+ devices
- The app works with both WhatsApp and WhatsApp Business
