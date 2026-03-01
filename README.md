# DeepStudy Browser

A privacy-focused Android web browser with Tor integration, built with modern Android technologies.

## 🌐 Web Version

The web version is built with Next.js 16, React 19, and Tailwind CSS 4.

### Features

- Modern responsive design
- Dark mode support
- Fast page loading
- SEO optimized

### Tech Stack

- **Framework**: Next.js 16 (App Router)
- **UI Library**: React 19
- **Styling**: Tailwind CSS 4
- **Language**: TypeScript

### Development

```bash
# Install dependencies
bun install

# Start development server
bun dev

# Build for production
bun run build

# Run linter
bun run lint

# Type checking
bun run typecheck
```

## 📱 Android App

The Android application provides a full private browsing experience with Tor network support.

### Features

- 🔒 Tor network integration for anonymous browsing
- 📚 Bookmark management
- ⬇️ Download manager
- 🔍 Private search with Ahmia
- 🌙 Dark mode support

### Tech Stack

- **Language**: Kotlin
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 34 (Android 14)
- **Architecture**: MVVM with Clean Architecture
- **Database**: Room
- **Networking**: OkHttp + Retrofit

### Building the APK

The Android app is located in the `android/` directory. To build:

```bash
cd android
gradle assembleDebug
```

The APK will be generated at `android/app/build/outputs/apk/debug/app-debug.apk`

### Project Structure

```
android/
├── app/
│   ├── src/main/
│   │   ├── java/com/deepstudy/browser/
│   │   │   ├── data/           # Data layer
│   │   │   │   ├── local/     # Room database
│   │   │   │   ├── model/     # Data models
│   │   │   │   └── remote/    # API services
│   │   │   ├── service/       # Background services
│   │   │   ├── ui/            # Activities and UI
│   │   │   └── util/          # Utilities
│   │   └── res/               # Resources
│   └── build.gradle
├── build.gradle
└── settings.gradle
```

## 📄 Documentation

- [Android README](android/README.md) - Detailed Android app documentation

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## � License

This project is for educational purposes.
