# Paytm for Business — Android Studio & APK Build Guide

> **Notice:** Native Android project built with Kotlin, Jetpack Compose, Material 3, Room SQLite, MVVM, and Navigation Compose, featuring the **Paytm for Business** branding, launcher icons, splash screen, animated five-dot loader, and local persistence.

## Requirements
- **Android Studio**: Ladybug (2024.2.1) or newer
- **JDK**: Java 17 (bundled with Android Studio)
- **Android SDK**: Compile SDK 35, Minimum SDK 26 (Android 8.0 Oreo)

## Project Structure
- `app/src/main/res/` — `Paytm for Business` label (`values/strings.xml`), mipmap launcher icons (`ic_launcher.png`, `ic_launcher_round.png`, adaptive icons), and `drawable/paytm_business_logo.png`
- `app/src/main/java/com/demo/merchantdashboard/`
  - `MainActivity.kt` & `MerchantDemoApplication.kt`
  - `data/local/entity/` — `OwnerProfileEntity`, `PaymentEntity`, `DisputeEntity` (ForeignKey `paymentId` -> `PaymentEntity.id` with `CASCADE`), `Relations.kt`
  - `data/local/dao/MerchantDao.kt` — Reactive `Flow` queries + CRUD + atomic restore
  - `data/local/MerchantDatabase.kt` — Room SQLite database
  - `data/backup/BackupManager.kt` — Local JSON backup & restore
  - `data/repository/MerchantRepository.kt`
  - `ui/viewmodel/MerchantViewModel.kt` — MVVM state + filters
  - `ui/components/FiveDotLoader.kt` — Native animated 5-dot loader + Paytm for Business branding overlay
  - `ui/screens/` — `SplashScreen`, Screens 1–6 (`PaymentDetailsScreen`, `PaymentInformationScreen`, `PaymentDisputedScreen`, `MerchantPaymentHistoryScreen`, `MerchantDashboardScreen` + Dispute Popup, and `ManualEntryForms`)
  - `ui/navigation/MerchantNavGraph.kt` — Navigation Compose routes & SAF document pickers
  - `util/Formatters.kt` — Indian Rupee formatting & Rupees-in-words converter

## Option A: Automatic APK Build via GitHub Actions
1. Push this project to a GitHub repository (`main` or `master` branch) — `.github/workflows/android-build.yml` is already included.
2. Open the repository's **Actions** tab on GitHub (or click **Run workflow** manually via `workflow_dispatch`).
3. The workflow sets up **JDK 17**, **Android SDK 35** (`build-tools;35.0.0`), and runs `./gradlew :app:assembleDebug`.
4. Download the compiled APK from the **Artifacts** section as **`PaytmForBusiness-debug-apk`** (`app-debug.apk`).

## Option B: Open & Build APK Locally in Android Studio / CLI
1. Extract `PaytmForBusiness-Android.zip` (`android-app/`).
2. Open **Android Studio** -> **File** -> **Open...** -> select the extracted folder (or run `./gradlew :app:assembleDebug` from terminal with JDK 17 + Android SDK 35).
3. Wait for Gradle Sync to finish automatically (uses the bundled Gradle 8.9 wrapper: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`).
4. To run on an Android 8.0+ phone or emulator:
   - Connect your device with USB Debugging enabled (or select an AVD emulator).
   - Click **Run ▶** (`Shift + F10`).
5. Output Debug APK path:
   - `app/build/outputs/apk/debug/app-debug.apk`
6. To build a signed **Release APK**:
   - **Build** -> **Generate Signed Bundle / APK...** -> select **APK** -> create/choose your keystore -> select `release`.
   - Output APK path: `app/build/outputs/apk/release/app-release.apk`
