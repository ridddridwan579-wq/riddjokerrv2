# DEV RIDD JOKER V2

Android application project (Kotlin + Jetpack Compose).

## Build

The GitHub Actions workflow is at `.github/workflows/android.yml`. It builds a debug APK with `gradle assembleDebug` and uploads the APK artifact.

## Setup

1. Open the project in Android Studio or upload the repository contents to GitHub.
2. Run the `ANDROID APK BUILDER` workflow.
3. Install the debug APK on your Android device.
4. Add your own Gemini or OpenAI API key inside the app's API Settings screen. Do not commit API keys to GitHub.
5. Grant Display over other apps permission only if you want to use the visible floating assistant.

AI features are intended for learning, accessibility, and general productivity. The floating panel remains visible and user-controlled.
