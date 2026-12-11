# Repository Guidelines

## Project Structure

The Android app follows MVVM. Kotlin sources live under `app/src/main/java/com/sberg413/rickandmorty/`. Keep Compose screens and ViewModels in `ui/`, use cases and domain models in `domain/`, and repositories, Room storage, and Retrofit clients in `data/`. Register Hilt bindings in `di/`.

Place Android resources in `app/src/main/res/` and documentation images in `screenshots/`. Use `shared-test/` for reusable test helpers. The `baselineProfile/` directory contains the `:baselineprofile` module for profile generation and performance benchmarks.

## Build, Run, and Check

Use JDK 17 to match CI. Run the Gradle wrapper from the repository root. These examples use PowerShell. On macOS or Linux, replace `.\gradlew.bat` with `./gradlew`.

- `.\gradlew.bat :app:assembleDebug` builds the debug APK.
- `.\gradlew.bat :app:installDebug` installs it on a connected device or emulator. Launch the app from the device launcher.
- `.\gradlew.bat :app:lintDebug :app:lintRelease` runs Android Lint for both variants.
- `.\gradlew.bat :app:testDebugUnitTest` runs local JVM tests.
- `.\gradlew.bat :app:connectedDebugAndroidTest` runs instrumentation tests on a device or emulator.
- `.\gradlew.bat :app:jacocoTestReport` runs debug unit tests and generates coverage reports.

## Kotlin Style and Naming

Indent with four spaces. Use PascalCase for classes and UI composables, and camelCase for variables and ordinary functions. Follow existing names such as `CharacterDetailScreen`, `DetailViewModel`, and `GetCharacterDetailUseCase`.

## Testing Guidelines

Mirror production packages under `app/src/test/java/`. Name test classes after the subject, such as `CharacterRemoteMediatorTest`. Use JUnit and Mockito for local tests and Robolectric for Android behavior on the JVM. Place device tests in `app/src/androidTest/java/`. Cover changed behavior and failure cases. The JaCoCo task defines no minimum coverage percentage.

## Commits and Pull Requests

Recent commits use both plain summaries and prefixes such as `chore:` for maintenance. Keep each summary concise and specific. In pull requests, describe the change, link related issues, list checks run, and attach screenshots for visible UI changes.