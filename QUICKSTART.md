# ⚡ Quick Start Guide

Get the WhatsApp Status Viewer app running in 5 minutes!

## Prerequisites ✓

- Android Studio installed
- Android device or emulator
- Android SDK 34

## Steps

### 1. Open Project (30 seconds)
```bash
# Open Android Studio
# File → Open → Select this folder
```

### 2. Configure SDK (1 minute)
Edit `local.properties`:
```properties
sdk.dir=/path/to/your/Android/sdk
```

Example paths:
- **macOS/Linux**: `/Users/yourname/Library/Android/sdk`
- **Windows**: `C:\\Users\\yourname\\AppData\\Local\\Android\\sdk`

### 3. Sync Gradle (2 minutes)
- Android Studio will auto-sync
- Wait for "Gradle sync finished" notification

### 4. Connect Device (1 minute)

**Option A: Physical Device**
```
1. Enable Developer Options (Settings → tap Build Number 7x)
2. Enable USB Debugging
3. Connect via USB
```

**Option B: Emulator**
```
1. Tools → Device Manager
2. Create Virtual Device (Pixel 6, API 34)
3. Click Play
```

### 5. Run App (30 seconds)
```
Click green Run button ▶️ in Android Studio
OR
./gradlew installDebug
```

### 6. Grant Permissions (30 seconds)
```
1. Tap "Grant Permission"
2. Allow storage access
3. For Android 11+: Enable "All files access" in Settings
4. Return to app
```

## Done! 🎉

The app should now display WhatsApp statuses in a grid.

---

## Troubleshooting

**"SDK location not found"**
→ Edit `local.properties` with your SDK path

**"No statuses found"**
→ Install WhatsApp and view some statuses first

**"Permission denied"**
→ Check Settings → Apps → Permissions

**Device not detected**
```bash
adb kill-server
adb start-server
adb devices
```

---

## Next Steps

- 📖 Read `README.md` for detailed documentation
- 🔧 Check `SETUP.md` for advanced configuration
- 🏗️ Review `PROJECT_SUMMARY.md` for architecture details

---

**Need more help?** See `SETUP.md` for comprehensive instructions.
