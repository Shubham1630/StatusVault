# WhatsApp Status Viewer

A minimal Android app built with Kotlin and Jetpack Compose that allows users to view WhatsApp statuses (images and videos) from their device.

## Features

- 📱 **Android 10-14 Support**: Handles storage permissions correctly across all modern Android versions
- 🔍 **Status Detection**: Automatically finds WhatsApp statuses from local device storage
- 🎨 **Clean UI**: Simple, modern interface with dark theme support
- 📷 **Media Support**: Displays both images and videos with fullscreen preview
- 🎬 **Video Playback**: Built-in video player using ExoPlayer
- 🏗️ **MVVM Architecture**: Clean architecture with ViewModel, Repository, and UI layers

## Requirements

- Android API 24+ (Android 7.0)
- WhatsApp installed on the device
- Storage permissions granted

## Permissions

The app requests the following permissions:
- `READ_EXTERNAL_STORAGE` (Android 10 and below)
- `READ_MEDIA_IMAGES` (Android 13+)
- `READ_MEDIA_VIDEO` (Android 13+)
- `MANAGE_EXTERNAL_STORAGE` (Android 11+ for accessing WhatsApp status directory)

## How it works

1. **Permission Check**: App first checks and requests necessary storage permissions
2. **Status Discovery**: Scans common WhatsApp status directories:
   - `/Android/media/com.whatsapp/WhatsApp/Media/.Statuses`
   - `/Android/media/com.whatsapp.w4b/WhatsApp Business/Media/.Statuses`
   - Legacy paths for older WhatsApp versions
3. **Display**: Shows found statuses in a grid layout
4. **Preview**: Tap any status for fullscreen preview with video playback support

## Tech Stack

- **Kotlin**: Primary programming language
- **Jetpack Compose**: Modern UI toolkit
- **Material 3**: Design system
- **ViewModel**: State management
- **Coroutines**: Asynchronous operations
- **Coil**: Image loading
- **ExoPlayer**: Video playback
- **Accompanist Permissions**: Permission handling

## Building

1. Clone the repository
2. Open in Android Studio
3. Build and run on an Android device (not emulator for file access)

## Note

This app is for educational purposes. Make sure you have proper permissions to access WhatsApp status files on your device.