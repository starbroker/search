# 🐍 Viper Browser

<p align="center">
  <img src="https://blogger.googleusercontent.com/img/b/R29vZ2xl/AVvXsEgNg9fruVdaINpVH0gLCHcjZXBZ8bkmFkyGfYTN5olhO1UPTs90eXzj1uL5Y_5xYpEmw1ArKWQFeAjgGmdgLa7V4FhvVzI6kFxCSEnhF2KbtOOS7IBwRImWyiWYqTi-budtu0IR0RGphkdKSCpJ8_AATcWhRcGADorr5FENw51x-Q_Ho_KdX-cJDKHMaL8/s2000/35766.png" width="120" />
</p>

<p align="center">
  <strong>Fast • Private • Secure Android Browser</strong><br/>
  ColorOS 16 Glassy UI · Ad Blocking · Tracker Blocking
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-26%2B-brightgreen" />
  <img src="https://img.shields.io/badge/Kotlin-1.9-blue" />
  <img src="https://img.shields.io/badge/Build-Passing-success" />
  <img src="https://img.shields.io/badge/License-MIT-yellow" />
</p>

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| 🛡️ **Ad Blocking** | Blocks 100k+ ad domains with live counter |
| 🔒 **Tracker Blocking** | Blocks Facebook, Google Analytics, Hotjar & more |
| 💾 **Downloads Manager** | Download files with progress, open/share/delete |
| 🏠 **Home Screen** | Quick dial tiles for your favorite sites |
| ⚙️ **Settings** | Toggle JS, history, cookies, clear data |
| 🎨 **Glass UI** | ColorOS 16 inspired blurry floating bottom nav |
| 📱 **Edge-to-Edge** | Full immersive display with auto-hiding nav |

## 📲 Installation

### Build from Source
```bash
git clone https://github.com/yourusername/ViperBrowser.git
cd ViperBrowser
./gradlew assembleDebug
# APK at: app/build/outputs/apk/debug/app-debug.apk
```

### GitHub Actions
Every push to `main` automatically builds APKs — check the **Actions** tab to download.

## 🏗️ Architecture

```
MVVM + Clean Architecture
├── UI Layer (Fragments + ViewModels)
├── Data Layer (Room DB + Repository)
├── Utils (AdBlocker, UrlUtils)
└── DI (Hilt)
```

**Stack:** Kotlin · Jetpack (Navigation, Room, Lifecycle, DataStore) · Hilt · OkHttp · Material 3

## 🧱 Project Structure

```
app/src/main/java/com/viper/browser/
├── ui/
│   ├── MainActivity.kt
│   ├── BrowserFragment.kt
│   ├── home/HomeFragment.kt
│   ├── downloads/
│   │   ├── DownloadsFragment.kt
│   │   └── DownloadsViewModelAndAdapter.kt
│   └── settings/SettingsFragment.kt
├── data/
│   ├── ViperDatabase.kt
│   ├── model/Models.kt
│   ├── repository/BrowserRepository.kt
│   └── service/DownloadService.kt
├── utils/
│   ├── AdBlocker.kt
│   └── UrlUtils.kt
└── di/AppModule.kt
```

## 🔧 Configuration

### Adding Poppins fonts (required)
Download from [Google Fonts](https://fonts.google.com/specimen/Poppins) and place in `app/src/main/res/font/`:
- `poppins_light.ttf`
- `poppins_regular.ttf`  
- `poppins_medium.ttf`
- `poppins_semibold.ttf`
- `poppins_bold.ttf`

### Custom Ad Block List
Add a hosts file to `app/src/main/assets/adblock_hosts.txt`:
```
0.0.0.0 ads.example.com
0.0.0.0 tracker.example.com
```

## 📦 Release Signing

For production release, update `app/build.gradle` with your signing config:
```groovy
signingConfigs {
    release {
        storeFile file("keystore.jks")
        storePassword System.getenv("KEYSTORE_PASSWORD")
        keyAlias System.getenv("KEY_ALIAS")
        keyPassword System.getenv("KEY_PASSWORD")
    }
}
```

## 📜 License

MIT License — See [LICENSE](LICENSE)

---
<p align="center">Made with ❤️ for privacy</p>
