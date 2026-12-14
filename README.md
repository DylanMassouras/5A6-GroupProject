# DuoFinder - Web Link: https://duofinder-appdev2.netlify.app/

## Goal
This app simplifies the process of finding teammates to play video games with by pairing users with each other based on what game they want to play, the compatibility of their personalities, and other attributes such as in-game level.

## Run

Use JDK 21 and Android SDK 37. Open this folder in Android Studio. On Windows, use `gradlew.bat` instead of `./gradlew`.

- Android: `./gradlew :androidApp:assembleDebug`
- Desktop: `./gradlew :desktopApp:run` or visit the [website](https://duofinder-appdev2.netlify.app/)
- Web: `./gradlew :webApp:wasmJsBrowserDevelopmentRun` (or `jsBrowserDevelopmentRun`)

## Local configuration

Copy [supabase.local.properties.example](supabase.local.properties.example) to `supabase.local.properties` in the repository root.
Set `SUPABASE_URL` and `SUPABASE_PUBLISHABLE_KEY` for your project before building.
Keep the RAWG key on the server. The app sends search queries to the `search-games` Edge Function.

## Where to make changes

Shared features live in [commonMain](shared/src/commonMain/kotlin/com/example/duofinder).
The Android, desktop and browser projects start the same Compose app.

| Task | Start here | What to check |
| --- | --- | --- |
| Add a screen | `ui/screens`, `navigation/Navigation.kt`, `ui/layouts/DuoNavHost.kt` | Define a route and its destination. For a top-level screen, update the destinations in `MainApp.kt` and check both navigation layouts. |
| Change a reusable control | `ui/components`, `ui/theme` | Put each named composable in its own file. Pass state and events through parameters when the parent owns the action. |
| Change game discovery | `data/game/FeaturedGames.kt`, `viewmodels/GameBrowserViewModel.kt` | Preserve stable game IDs. Clearing a search restores featured games. A submitted search displays up to ten results. |
| Change session capacity | `models/GroupRequest.kt`, `data/RequestProvider.kt`, `data/session` | Count the host once. An unknown roster count is different from a full lobby. Expired sessions stay accessible to their participants. |
| Change accounts or social features | `data/AccountRepository.kt`, `viewmodels`, `di/AppModule.kt` | Keep database calls in repositories. Refresh affected lists after changes and stop user-specific listeners on sign-out. |
| Change platform behavior | `shared/src/androidMain`, `jvmMain`, `jsMain`, `wasmJsMain` | Check the shared declaration and corresponding platform implementations for links, results and notifications. |

### Follow a session through the app

1. `GameBrowserScreen` passes the selected game name to `DuoNavHost`. The Find screen uses it as the initial filter.
2. `FindPlayersScreen` reads the shared request list. `SessionRow` displays the supplied session and reports taps to the parent.
3. Hosts and existing members open the lobby. Other players see `RequestDetailsScreen` with the host summary, roster and join controls.
4. When membership changes, `DuoNavHost` replaces the active details route with the lobby. The lobby delegates player placement to `LobbyRoster` and host controls to `LobbyActions`.
5. `SessionEditDialog` keeps the draft and save operation together. `SessionEditFields` reports edits without writing to the database.

For a quick check, open a featured game while signed out and confirm the game filter and sign-in prompt.
Then use two accounts to create a session, request a spot, approve it, and leave. Verify the count on both devices after each change.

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
