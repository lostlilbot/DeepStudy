# DeepStudy Browser

A free, open-source Android browser designed for private academic research and content evaluation on the deep web/dark web. Integrates the Tor network for anonymous access to .onion sites without requiring external apps like Orbot.

## Features

- **Tor Integration**: Built-in Tor client using Guardian Project's tor-android library
- **Anonymous Browsing**: All traffic routed through Tor SOCKS proxy (port 9050)
- **Deep Web Search**: Integrated search via Ahmia and other deep web search engines
- **Security Levels**: Three security levels (Standard, Safer, Safest) similar to Tor Browser
- **Bookmark Manager**: Save and manage .onion site bookmarks locally
- **Download Manager**: Download files with warning prompts
- **Tor Bridges**: Configure bridges for censored networks
- **Privacy-First**: No logging of user data, URLs, or browsing history
- **Minimal Permissions**: Only INTERNET and FOREGROUND_SERVICE permissions

## Requirements

- Android 8.0 (API 26) or higher
- Android Studio Arctic Fox or newer
- Gradle 8.x

## Building the APK

### Using Gradle (Command Line)

```bash
# Navigate to the android directory
cd android

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease
```

The APK will be generated at:
- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release: `app/build/outputs/apk/release/app-release.apk`

### Using Android Studio

1. Open the `android` folder in Android Studio
2. Wait for Gradle sync to complete
3. Build > Build APK(s) > Build Debug APK

## Project Structure

```
android/
├── app/
│   ├── build.gradle           # App dependencies
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/deepstudy/browser/
│       │   ├── DeepStudyApp.kt          # Application class
│       │   ├── service/
│       │   │   └── TorService.kt        # Tor integration
│       │   ├── ui/
│       │   │   ├── browser/              # Main browser UI
│       │   │   ├── search/               # Deep web search
│       │   │   ├── bookmarks/            # Bookmark manager
│       │   │   ├── downloads/            # Download manager
│       │   │   └── settings/             # Settings page
│       │   ├── data/
│       │   │   ├── local/                # Room database
│       │   │   ├── remote/               # API services
│       │   │   └── model/                # Data models
│       │   └── util/
│       │       └── PreferencesManager.kt
│       └── res/                          # Resources
├── build.gradle               # Root build file
├── settings.gradle           # Project settings
└── gradle.properties         # Gradle properties
```

## Key Dependencies

- **Tor**: `info.guardianproject:tor-android:0.4.9.5`
- **Room**: `androidx.room:room-runtime:2.6.1`
- **OkHttp**: `com.squareup.okhttp3:okhttp:4.12.0`
- **Retrofit**: `com.squareup.retrofit2:retrofit:2.9.0`
- **Coroutines**: `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3`

## Security Features

### Security Levels

1. **Standard**: All features enabled, JavaScript allowed
2. **Safer**: JavaScript disabled on .onion sites
3. **Safest**: JavaScript disabled everywhere, no media autoplay

### Privacy

- No browsing history logging
- Third-party cookies blocked by default
- HTTPS enforcement for surface web
- File access disabled in WebView

## App Store Description

> **DeepStudy Browser** is a secure, private browser for academic research on the deep web.
> 
> Access .onion sites anonymously through Tor routing. No external apps required.
> 
> Features:
> - Built-in Tor client
> - Deep web search via Ahmia
> - Secure bookmark storage
> - Configurable security levels
> - Bridge support for censored networks
> 
> **For legal, educational use only.**

## Ethical Notes

This application is designed for:
- Legal academic research
- Privacy-conscious browsing
- Educational purposes

Users are responsible for ensuring their activities comply with local laws and regulations.

## License

Open Source - MIT License
