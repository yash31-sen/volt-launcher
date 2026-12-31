# Volt Launcher (Android 15 / Samsung One UI 7)

A custom Android 15 home screen launcher built with Kotlin and Jetpack Compose that replaces the default home screen with a fully customizable battery percentage display.

## Features
- **Custom Battery Percentage Display**:
  - **Styles**: `Minimal`, `Pill`, `Bar`, and `Ring`.
  - **Typography**: Choose font family (`Sans`, `Mono`, `Serif`, `Cursive`), font weight (`Light` to `ExtraBold`), and size (`18sp`–`68sp`).
  - **Colors**: Dynamic battery-level coloring (green/amber/red/charging) or custom color swatches.
  - **Charging Indicators**: Animated bolt icon, pulsing dot, charging source label (`AC`, `USB`, `Wireless`), or none, plus optional battery temperature.
  - **Hide System Status Bar**: Optional toggle to hide Samsung's top status bar on the home screen so only your custom battery percentage is shown.
- **Full Launcher**:
  - Transparent wallpaper-aware home screen (uses your Samsung wallpaper).
  - Swipe up (or tap the Apps icon) for a searchable 4-column App Drawer.
  - Long-press any app in the drawer to pin/unpin it to the bottom dock (up to 5 apps).

## How to Build & Install on Your Samsung Phone

1. **Open in Android Studio**:
   - Install [Android Studio](https://developer.android.com/studio) (includes JDK 17 and Android SDK 35).
   - Open this folder (`c:\Users\yashs\OneDrive\Desktop\New folder`) in Android Studio and let Gradle sync.
2. **Connect Your Samsung Phone**:
   - On your phone: **Settings > About phone > Software information** → tap **Build number** 7 times to enable Developer options.
   - Go to **Settings > Developer options** → enable **USB debugging**.
   - Connect your phone to your PC via USB and accept the debugging prompt.
3. **Run**:
   - Click **Run ▶** in Android Studio to install **Volt Launcher** on your phone.
4. **Set as Default Launcher**:
   - Tap the battery widget (or the top-right tune icon) → scroll down → tap **Set as Default Home Launcher**, and select **Volt Launcher**.
