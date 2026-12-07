# DailyDiary 📔✨

**DailyDiary** is a feature-rich, privacy-focused, and modern Android application designed for personal journaling, note-taking, and secure private diary management.

---

## 🚀 Features

- **Personal Journal & Notes**: Seamlessly create, edit, organize, and search your daily diary entries and notes.
- **Private Vault & Security**: Secure private diary entries and confidential media with secret passphrase encryption and biometric authentication.
- **Notebook Management**: Organize notes into custom notebooks with personalized icons and theme colors.
- **Customizable Themes & Typography**: Support for custom app themes, note background colors, dark/light mode, and font options.
- **Media Attachments**: Attach photos to notes locally within the app's secure internal storage.
- **Recycle Bin & Backup**: Soft-delete notes with full restore options and recycle bin management.

---

## 🛠️ Architecture & Tech Stack

DailyDiary is built adhering to modern Android development practices, **Clean Architecture**, and **MVI / MVVM** pattern.

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose & Material 3
- **Dependency Injection**: Dagger Hilt
- **Database & Persistence**: Room Database & Jetpack DataStore Preferences
- **Asynchronous & Flow**: Kotlin Coroutines & StateFlow / SharedFlow
- **Navigation**: Jetpack Navigation Compose
- **Security & Encryption**: AndroidX Biometric & Passphrase Hashing

---

## 📋 Requirements

- **Android Studio**: Ladybug / Jellyfish or newer
- **JDK**: Java 17+
- **Min SDK**: API 26 (Android 8.0)
- **Target SDK**: API 35 (Android 15)

---

## ⚙️ Build & Setup Instructions

1. **Clone the Repository**:
   ```bash
   git clone <repository-url>
   cd DailyDiary
   ```

2. **Open in Android Studio**:
   Open Android Studio, select **Open**, and navigate to the project root directory.

3. **Build the Project**:
   ```bash
   ./gradlew assembleDebug
   ```

4. **Run Unit Tests**:
   ```bash
   ./gradlew test
   ```

---

## 📄 License

```text
Copyright (c) 2025 DailyDiary
All rights reserved.
```
