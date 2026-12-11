# Installing MagicCut Pro on Android (Real APK & AAB Guide)

MagicCut Pro is a **native Android Kotlin + Jetpack Compose application** (`applicationId = com.aistudio.magiccutpro.zqfvmx`, `minSdk = 24`, `targetSdk = 36`, supporting Android phones and tablets across ARM & x86 ABIs). It runs independently on Android without opening Chrome.

> **Why `.run.app` browser links do not open this app:**
> Native Android projects in Google AI Studio stream in the **Android Emulator preview** rather than serving a website URL. To install MagicCut Pro directly on your physical Android phone or tablet, generate a real `.apk` or `.aab` package using Option 1 or Option 2 below.

---

## Option 1: Download Real APK or AAB from Google AI Studio (Web Toolbar)

1. In the **Google AI Studio web toolbar**, open **Settings** (or the **Build / Package** menu).
2. Choose **Generate APK** (to install directly on your Android phone) or **Generate AAB** (Android App Bundle for Google Play distribution).
3. Download the generated `.apk` file into your Android phone's **Downloads** folder (visible in the **Files** app).
4. Tap the downloaded `.apk` in **Files → Downloads**, approve installation from your browser/Files app if prompted, and launch **MagicCut Pro** directly from your home screen.
5. Re-installing updates over the same `applicationId` preserves your local Room projects, exported videos/photos, and DataStore studio preferences.

---

## Option 2: Build Signed APK & AAB with Gradle or Android Studio

### Build Commands (from project root)

- **Installable Debug APK (Universal ARM + x86):**
  ```bash
  ./gradlew :app:assembleDebug
  ```
  Output: `app/build/outputs/apk/debug/app-debug.apk`

- **Play Store / Debug App Bundle (`.aab`):**
  ```bash
  ./gradlew :app:bundleDebug
  ```
  Output: `app/build/outputs/bundle/debug/app-debug.aab`

- **Signed Release APK & Release AAB:**
  Set release keystore environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD` for alias `upload`):
  ```bash
  ./gradlew :app:assembleRelease
  ./gradlew :app:bundleRelease
  ```
  Outputs:
  - `app/build/outputs/apk/release/app-release.apk`
  - `app/build/outputs/bundle/release/app-release.aab`

### Installing in Android Studio
1. Open this root folder in **Android Studio**.
2. Use **Build → Build Bundle(s) / APK(s) → Build APK(s)** or **Build Bundle(s)**.
3. Or use **Build → Generate Signed App Bundle / APK…** to sign with your keystore.
4. Copy the generated `.apk` to your phone's **Downloads** folder (Files app) and tap to install.
