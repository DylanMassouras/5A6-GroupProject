# DuoFinder

The 5A6 group project migrated to Kotlin/Compose Multiplatform: Android, desktop (JVM), and web (JavaScript and WebAssembly).

The original game browser and search history, player entry/list, profile, interests, friends, and user models live in `shared/src/commonMain`. This preserves the original prototype: players and profiles are local UI state, and friends/games are sample data. No backend or authentication service has been added.

## Run

Use JDK 21 and Android SDK 37. Open this folder in Android Studio. On Windows, use `gradlew.bat` instead of `./gradlew`.

- Android: `./gradlew :androidApp:assembleDebug`
- Desktop: `./gradlew :desktopApp:run`
- Web: `./gradlew :webApp:wasmJsBrowserDevelopmentRun` (or `jsBrowserDevelopmentRun`)

## Verify

`./gradlew :shared:jvmTest :shared:testAndroidHostTest :shared:jsBrowserTest :shared:wasmJsBrowserTest :androidApp:lintDebug :androidApp:lintRelease :androidApp:assembleDebug :androidApp:assembleRelease :desktopApp:packageDistributionForCurrentOS :webApp:jsBrowserDistribution :webApp:wasmJsBrowserDistribution`

Browser tests use Chrome Headless; set `CHROME_BIN` if Chrome is not detected.

## CI/CD

Pull requests and pushes to main run shared tests, Android lint, Android builds, desktop packaging, and both production web builds. Reports and build outputs are retained as workflow artifacts.

The release workflow checks all targets before publishing an automatically versioned GitHub release on main, retaining the existing semantic-version calculation. Releases include a debug APK, an unsigned release APK, a Linux desktop archive, and separate JS/Wasm web archives. Release APKs still require your signing key for distribution, just as in the original project. Desktop installers for Windows/macOS can be built on their respective operating systems.

The GitHub repository remains `DylanMassouras/5A6-GroupProject`; DuoFinder replaces its application code while preserving history. Android retains the original `com.example.emptyactivity` application ID for update compatibility.

Original project documentation and mockups are under `docs/`. Team agreements and GitHub issue/PR templates are retained.
