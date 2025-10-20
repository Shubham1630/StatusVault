# Setup Guide - WhatsApp Status Viewer

## Prerequisites

Before you start, ensure you have:

1. **Android Studio** (Hedgehog 2023.1.1 or later)
   - Download from: https://developer.android.com/studio

2. **JDK 17** or JDK 11
   - Usually bundled with Android Studio
   - Verify: `java -version`

3. **Android SDK** with:
   - Android 14 (API 34) - for compilation
   - Android 7.0 (API 24) - minimum supported version

## Step 1: Setup Android Studio

1. **Install Android Studio**
   - Download and install from the official website
   - Follow the installation wizard
   - Install Android SDK during setup

2. **Configure SDK**
   - Open Android Studio
   - Go to: `Settings/Preferences` → `Appearance & Behavior` → `System Settings` → `Android SDK`
   - Ensure Android 14 (API 34) is installed
   - Note your SDK location (e.g., `/Users/username/Library/Android/sdk`)

3. **Update local.properties** (if needed)
   - Create/edit `local.properties` in project root
   - Add: `sdk.dir=/path/to/your/android/sdk`
   - Example:
     ```properties
     sdk.dir=/Users/yourname/Library/Android/sdk
     ```

## Step 2: Open the Project

1. **Open Android Studio**

2. **Open Existing Project**
   - File → Open
   - Navigate to this project folder
   - Click "Open"

3. **Wait for Gradle Sync**
   - Android Studio will automatically sync Gradle
   - This may take a few minutes on first run
   - Progress shown in bottom status bar

4. **Trust the Project**
   - If prompted, click "Trust Project"

## Step 3: Resolve Dependencies

If Gradle sync fails:

1. **Check Internet Connection**
   - Dependencies are downloaded from Maven Central

2. **Invalidate Caches**
   - File → Invalidate Caches / Restart
   - Select "Invalidate and Restart"

3. **Update Gradle**
   ```bash
   ./gradlew wrapper --gradle-version=8.11.1
   ```

4. **Check JDK Version**
   - File → Project Structure → SDK Location
   - Ensure JDK 17 or 11 is selected

## Step 4: Setup Test Device

### Option A: Physical Device

1. **Enable Developer Options**
   - Settings → About Phone
   - Tap "Build Number" 7 times
   - Developer Options now appears in Settings

2. **Enable USB Debugging**
   - Settings → Developer Options
   - Toggle "USB Debugging" ON

3. **Connect Device**
   - Connect via USB cable
   - Accept "Allow USB Debugging" prompt on device

4. **Verify Connection**
   ```bash
   adb devices
   # Should show your device
   ```

### Option B: Emulator

1. **Open AVD Manager**
   - Tools → Device Manager (or AVD Manager)

2. **Create Virtual Device**
   - Click "Create Device"
   - Select: Pixel 6 or similar
   - System Image: Android 14 (API 34) or higher
   - Click Finish

3. **Start Emulator**
   - Click Play icon next to your virtual device
   - Wait for emulator to boot

## Step 5: Build & Run

### Using Android Studio

1. **Select Device**
   - Top toolbar: Select your device from dropdown

2. **Click Run**
   - Green play button (▶️) or
   - Shift + F10 (Windows/Linux)
   - Control + R (macOS)

3. **Wait for Build**
   - First build takes longer
   - Progress shown in Build window

4. **App Launches**
   - App installs and launches automatically

### Using Command Line

```bash
# Make gradlew executable
chmod +x gradlew

# Build and install debug APK
./gradlew installDebug

# Or just build
./gradlew assembleDebug
```

APK location: `app/build/outputs/apk/debug/app-debug.apk`

## Step 6: Grant Permissions

When the app launches:

1. **Initial Screen**
   - You'll see "Storage Permission Required"
   - Click "Grant Permission"

2. **System Permission Dialog**
   - Select "Allow" or "While using the app"

3. **Android 11+ Only: All Files Access**
   - You'll be taken to Settings
   - Find "WhatsApp Status Viewer"
   - Toggle "Allow access to manage all files" ON

4. **Return to App**
   - Press back button or switch back to app
   - Statuses will load automatically

## Step 7: Test the App

1. **Prerequisites for Testing**
   - Install WhatsApp on the device/emulator
   - View some WhatsApp statuses from friends

2. **Expected Behavior**
   - App loads statuses in a grid
   - Tap any status to view fullscreen
   - Videos play with controls
   - Pull to refresh works

3. **If No Statuses Show**
   - Verify WhatsApp has active statuses
   - Check permissions are granted
   - Try the refresh button

## Troubleshooting

### Gradle Sync Issues

```bash
# Clear Gradle cache
./gradlew clean
rm -rf .gradle/
rm -rf build/
```

### Build Errors

**"SDK location not found"**
- Create `local.properties` with your SDK path
- Or set ANDROID_HOME environment variable

**"Incompatible Gradle JDK"**
- File → Settings → Build Tools → Gradle
- Set Gradle JDK to JDK 17

**"Dependency resolution failed"**
- Check internet connection
- Try: File → Invalidate Caches

### Runtime Issues

**"Permission Denied"**
- Ensure all permissions are granted in Settings
- For Android 11+, verify "All files access" is ON

**"No statuses found"**
- Verify WhatsApp is installed
- Check if WhatsApp has active statuses
- Try viewing a status in WhatsApp first

**"App crashes on launch"**
- Check Logcat in Android Studio
- Verify device API level ≥ 24

### Device Issues

**"Device not found"**
```bash
# Restart ADB
adb kill-server
adb start-server
adb devices
```

**"Unauthorized device"**
- Disconnect and reconnect USB
- Check for authorization prompt on device

## Project Structure Overview

```
WhatsAppStatusSaver/
├── app/
│   ├── build.gradle.kts           # App dependencies
│   └── src/main/
│       ├── AndroidManifest.xml     # Permissions
│       ├── java/                   # Source code
│       └── res/                    # Resources
├── gradle/
│   └── libs.versions.toml          # Version catalog
├── build.gradle.kts                # Root build
├── settings.gradle.kts             # Project settings
└── local.properties                # SDK location (create this)
```

## Quick Commands Reference

```bash
# Build
./gradlew assembleDebug              # Build debug APK
./gradlew assembleRelease            # Build release APK

# Install
./gradlew installDebug               # Install debug on device
./gradlew uninstallDebug             # Uninstall from device

# Clean
./gradlew clean                      # Clean build

# List devices
adb devices                          # Show connected devices

# Logs
adb logcat | grep WhatsApp           # View app logs
```

## Next Steps

After successful setup:

1. ✅ Build completes without errors
2. ✅ App installs on device/emulator
3. ✅ Permissions are granted
4. ✅ Statuses load and display
5. ✅ Tap to view fullscreen works
6. ✅ Videos play correctly

🎉 **You're all set! The app is working.**

## Need Help?

Common resources:
- Android Developer Docs: https://developer.android.com
- Kotlin Documentation: https://kotlinlang.org/docs
- Jetpack Compose: https://developer.android.com/jetpack/compose

## Development Tips

1. **Enable Auto-Import**
   - Settings → Editor → General → Auto Import
   - Enable "Add unambiguous imports on the fly"

2. **Use Logcat**
   - View → Tool Windows → Logcat
   - Filter by package name

3. **Hot Reload**
   - Compose Preview updates automatically
   - Use `@Preview` annotations

4. **Debugging**
   - Set breakpoints by clicking line numbers
   - Run → Debug 'app'

Happy coding! 🚀
