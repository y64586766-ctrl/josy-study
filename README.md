# 𝖏𝖔𝖘𝖞 𝖘𝖙𝖚𝖉𝖞

Grade 9 Android study companion for History, Geography and Citizenship.

## Features
- Amharic-first study interface with starter notes and practice questions
- Search lesson titles and note content
- Save/bookmark lessons on the phone
- Dark and light themes
- Open a PDF textbook from device storage
- Offline access: the app content is bundled inside the Android APK
- Responsive Android-friendly layout

## Build the Android APK
Every push to `main` starts the **Build Josy Study APK** GitHub Actions workflow.

1. Open the repository's **Actions** tab.
2. Select the latest successful **Build Josy Study APK** run.
3. Under **Artifacts**, download `josy-study-android-apk`.
4. Extract the ZIP and install `app-debug.apk` on your Android phone.

You can also start a build manually from **Actions → Build Josy Study APK → Run workflow**.

The APK is a debug build for testing and direct installation, not a Play Store release.

## Study content note
The built-in explanations and questions are starter study material, not a complete reproduction of the Grade 9 Ministry textbooks. Check your official student textbooks and teacher's guidance for full unit coverage. The PDF Reader lets you open your own textbook PDF.

## Project
- Android application ID: `com.josy.study`
- Minimum Android version: Android 6.0 (API 23)
- Main branch: `main`
