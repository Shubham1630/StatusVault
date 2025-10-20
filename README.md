# WhatsApp Status Viewer

A minimal Android app to view WhatsApp statuses saved on your device, built with Kotlin and Jetpack Compose.

## Features
- View WhatsApp status images and videos from your device
- Grid layout for easy browsing
- Fullscreen preview on tap
- Dark theme UI
- Supports Android 10-14 with proper permission handling
- MVVM architecture

## Requirements
- Android Studio Arctic Fox or later
- Android SDK 34
- Minimum Android 6.0 (API 24)

## Setup
1. Clone this repository
2. Open the project in Android Studio
3. Update `local.properties` with your Android SDK path
4. Build and run the app on your device

## Permissions
The app requires storage permissions to access WhatsApp status files:
- Android 10 and below: READ_EXTERNAL_STORAGE
- Android 11+: MANAGE_EXTERNAL_STORAGE
- Android 13+: READ_MEDIA_IMAGES, READ_MEDIA_VIDEO

## Architecture
- **MVVM Pattern**: ViewModel → Repository → UI
- **Jetpack Compose**: Modern declarative UI
- **Kotlin Coroutines**: Asynchronous operations
- **Flow**: Reactive data streams

## Dependencies
- Jetpack Compose
- ViewModel & LiveData
- Accompanist Permissions
- Coil for image loading
- ExoPlayer for video playback
- Navigation Compose