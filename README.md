# Sifuu X Icon

- **App Name:** `Sifuu X Icon`
- **Package Name:** `com.sifuu.icon`
- **Stack:** Kotlin · Jetpack Compose · Material 3 (Dark Liquid Glass UI)

## What's Included
- **Clean Home Screen:** Only the top live Dark Liquid Glass preview showcase (no promo/app list below).
- **Removed Completely:** No `Apply` section and no `Request` section anywhere in the app.
- **`+` Custom App Logo Uploader:**
  1. Tap the floating **`+`** button.
  2. Pick any installed app from the searchable list (`<queries>` `MAIN`/`LAUNCHER`).
  3. Pick an image from the phone photo gallery (`PickVisualMedia` — no storage permission needed on Android 13+).
  4. Preview **Current → New Logo**, adjust frame (`Glass` / `Soft` / `Raw`), scale (`55%–120%`), and display label, then save locally (`filesDir/custom_icons/` + `custom_icons.json`).
- **Icons Tab:** Searchable grid with `All`, `Custom`, and `Built-in` filters, plus detail dialog to replace or delete custom icons.
- **Settings Tab:** Theme (`Dark` / `AMOLED` / `System`), `Material You` (Android 12+), default icon shape (`Squircle` / `Rounded` / `Circle`), default preview style, JSON export/share, and clear all custom icons.
- **Clean & Safe:** Zero mod code, zero ads, zero telemetry, zero copied copyrighted icons.

## How to Build APK

### Option 1: Directly on this phone (AntiGem)
1. Open **Settings → Android Development** and install **Kotlin / Java** (~1 GB).
2. Run:
   ```bash
   cd ~/AndroidProjects/sifuu-x-icon && adev gradle assembleDebug --console=plain
   ```
   *(If you generate the Gradle wrapper first with `adev gradle wrapper`, you can use `adev ./gradlew assembleDebug`.)*

### Option 2: GitHub Actions (No local SDK needed)
Push this folder to a GitHub repository — `.github/workflows/build-apk.yml` automatically builds and uploads **`Sifuu-X-Icon-debug-apk`** (`app-debug.apk`).

### Option 3: Android Studio
Open `/home/.../AndroidProjects/sifuu-x-icon` in Android Studio and press **Run / Build APK**.
