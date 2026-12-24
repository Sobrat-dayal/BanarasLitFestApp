# Banaras Lit Fest Android App (`BanarasLitFestApp`)

Native Android application for **Banaras Lit Fest** (`https://banaraslitfest.org/`) built with **Kotlin**, **Jetpack Compose**, and **Material 3** (Min SDK 24, Target/Compile SDK 35).

## Features
- **Always Live-Synced:** Loads live content from `https://banaraslitfest.org/` on every startup (`LOAD_NO_CACHE`) with pull-to-refresh while preserving login cookies.
- **Native Material 3 UI:** Edge-to-edge layout with no top URL bar, a slim top loading progress indicator, and a compact floating pill bottom dock (**Home**, **Events**, **Speakers**, **Contact**, **More**).
- **More Navigation Sheet:** Quick access to Programme, Speakers 2027, About BLF, Advisors, BLF Team, Vatayan Series, Archive 2026, plus live Refresh and Share actions.
- **Official BLF Branding:** Uses the official Banaras Lit Fest logo for adaptive launcher icons and the native Android 12+ splash screen.
- **Full Native Integrations:** Persistent cookies & DOM storage, Android `DownloadManager` downloads, native file upload picker (`onShowFileChooser`), deep-link handoff (`tel:`, `mailto:`, `whatsapp:`, external apps), hardware back navigation with double-tap exit, and a native offline error screen with Retry.

## Build Instructions
Open the project in Android Studio or run from the project root:

```bash
./gradlew assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
