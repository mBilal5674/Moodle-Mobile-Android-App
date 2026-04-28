# Moodle LMS Android App (Jetpack Compose)

A native Android app built with Jetpack Compose that integrates with Moodle REST APIs and implements:

- Courses screen (`core_enrol_get_users_courses`)
- Course details screen (`core_course_get_contents`)
- Grades screen (`gradereport_user_get_grade_items`)

## Setup Instructions

1. Open the project in Android Studio / Cursor.
2. Ensure Android SDK is installed (compile SDK 36, min SDK 24).
3. Build and run:
   - macOS/Linux: `./gradlew assembleDebug`
4. Launch the app on emulator/device.

## API Configuration

Current credentials are configured in `app/src/main/java/com/moodle/lms/data/remote/AppConfig.kt`:

- Base URL: `https://moodle.itcorner.qzz.io`
- Token: pre-generated token from assignment
- User ID: `1003`

## Architecture Overview

The app follows MVVM with clear layers:

- `data/remote`: Retrofit API + network setup
- `data/model`: DTO models for Moodle responses
- `data/repository`: Repository maps DTOs to domain models
- `domain/model`: UI-facing models
- `ui/viewmodel`: Screen ViewModels with `StateFlow`
- `ui/screen`: Compose screens
- `ui/component`: Reusable loading/error/empty UI components
- `ui/navigation`: Compose navigation graph and bottom navigation

## Implementation Notes

- Loading, success, and error states are managed using `UiState` sealed interface.
- Course image URLs are tokenized with `wstoken` for authenticated access.
- Grades screen supports course selection via dropdown.
- UI uses Material 3 components and card-based layouts for consistency.

## Technical Decisions

- **MVVM + StateFlow** for reactive, testable UI state.
- **Retrofit + Gson** for stable Moodle REST integration.
- **Single-activity Compose Navigation** for clean screen transitions.
- **Repository mapping** to isolate API models from UI models.

## Future Improvements

- Move token/userId to secure local config and avoid hardcoded secrets.
- Add pagination/caching and offline support.
- Add unit tests for repository and ViewModels.
