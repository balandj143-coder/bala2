# R.J Coaching Classes — Build, APK Distribution & Publishing Guide

**Brand:** R.J Coaching Classes (`Learn • Practice • Test • Succeed`)  
**Application ID:** `com.aistudio.rjcoaching.xkpmqz`  
**Owner Helpline:** `8934926614`  
**Bootstrapped Admin Account:** `balandj143@gmail.com`  
**Firebase Project:** `gen-lang-client-0098001696`  
**Firestore Database:** `ai-studio-android-rjcoachi-da9704bc-361e-4e1c-830a-5225d995f105`

---

## 1. Building Android APK & Signed App Bundle (AAB)

### Debug APK (Signed with `debug.keystore` for direct Android testing)
```bash
./gradlew :app:assembleDebug
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`

### Signed Release APK (Production distribution outside Play Store)
Set your upload keystore environment variables (configured in `app/build.gradle.kts` `signingConfigs.release`):
```bash
export KEYSTORE_PATH=/path/to/my-upload-key.jks
export STORE_PASSWORD="your-store-password"
export KEY_PASSWORD="your-key-password"
./gradlew :app:assembleRelease
```
Output Signed APK: `app/build/outputs/apk/release/app-release.apk`

### Signed Android App Bundle (AAB for Google Play Store)
```bash
./gradlew :app:bundleRelease
```
Output Signed AAB: `app/build/outputs/bundle/release/app-release.aab`

---

## 2. Hosting & Distributing the APK to Students

1. Copy the generated signed APK (`app-release.apk` or `app-debug.apk`) into `web-admin/downloads/rj-coaching-classes-release.apk` (or upload to Firebase Hosting / Firebase Storage / GitHub Releases).
2. In the **Admin Panel** (in-app or via `web-admin/index.html`) -> **APK Build & Release Center**:
   - Enter the new `versionName` (e.g., `1.0.1`), `versionCode` (`2`), exact file size, release date, What's New notes (Hindi + English), and the direct HTTPS download URL.
   - Check **Mark as Latest Student Update** and publish.
3. Students immediately see an **In-App Update Banner** on the Home Dashboard and can download the signed APK directly from the **Download App** screen or export/share the installed APK from any device.

---

## 3. APK Installation Instructions (For Students)

1. Tap **Download APK** on the **Download App** screen inside R.J Coaching Classes or on the Web Portal.
2. Once downloaded, tap the `rj-coaching-classes-release.apk` notification or open **Files / Downloads**.
3. If Android asks for permission, tap **Settings** -> enable **Allow from this source** for Chrome/Files.
4. Tap **Install** and open **R.J Coaching Classes**.
5. Sign in with your Google Account to sync your test scores, custom tests, timetable, and leaderboard rankings.

---

## 4. Publishing to Google Play Store

1. Open [Google Play Console](https://play.google.com/console) and create app **R.J Coaching Classes** (Category: **Education**, Primary Language: **Hindi**, Secondary: **English**).
2. Upload `app/build/outputs/bundle/release/app-release.aab` under **Production -> Create new release**.
3. Add store graphics, privacy policy URL, and Data Safety declarations (Google Sign-In + Firestore student profile/progress).
4. Submit for Play Store review.

---

## 5. Hosting the Responsive Web Admin Portal (`/web-admin`)

The `/web-admin` directory contains a responsive desktop/laptop/mobile admin console and public APK download page wired to your Firestore database and Google Authentication.

To host via Firebase Hosting:
1. Ensure a Web App is registered in Firebase Console for project `gen-lang-client-0098001696`, and add your hosting domain to **Authentication -> Settings -> Authorized domains**.
2. Deploy `web-admin/` alongside `firestore.rules` via Firebase CLI (`firebase deploy --only hosting,firestore:rules`).
