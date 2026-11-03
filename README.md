# DuoFinder

## Goal
This app simplifies the process of finding teammates to play video games with by pairing users with each other based on what game they want to play, the compatibility of their personalities, and other attributes such as in-game level.

## Run

Use JDK 21 and Android SDK 37. Open this folder in Android Studio. On Windows, use `gradlew.bat` instead of `./gradlew`.

- Android: `./gradlew :androidApp:assembleDebug`
- Desktop: `./gradlew :desktopApp:run`
- Web: `./gradlew :webApp:wasmJsBrowserDevelopmentRun` (or `jsBrowserDevelopmentRun`)

## Verify

`./gradlew :shared:jvmTest :shared:testAndroidHostTest :shared:jsBrowserTest :shared:wasmJsBrowserTest :androidApp:lintDebug :androidApp:lintRelease :androidApp:assembleDebug :androidApp:assembleRelease :desktopApp:packageDistributionForCurrentOS :webApp:jsBrowserDistribution :webApp:wasmJsBrowserDistribution`

Browser tests use Chrome Headless; set `CHROME_BIN` if Chrome is not detected.

## Screenshots of application
- (by Sprint 1): Screenshots from each of the main screens of your application.

> ![Draft - Duofinder: Game Selection page](PairInit_pageStandard.png)
> ![Draft - Duofinder: Game Selection page (Large Display)](PairInit_pageWide.png)
> ![Draft - Duofinder: Profile page](Profile_pageStandard.png)
> ![Draft - Duofinder: Profile page (Large Display)](Profile_pageWide.png)
> ![Draft - Duofinder: Pair Search page](Pairsearch_pageStandard.png)
> ![Draft - Duofinder: Pair Search page (Large Display)](PairSearch_pageWide.png)

## Team members
List each person's name and email address.
- Amarachukwu Kalu-Awa - kaluawaa@gmail.com
- Dylan Massouras - dylan.massouras@gmail.com
- Louis-Félix Del-Castillo - finnisop@gmail.com