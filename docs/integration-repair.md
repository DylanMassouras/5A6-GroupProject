# Account/profile and Find integration repair

Branch: `Louis-FelixRDC-integration-fixes`, based on `user-connection-features` at `7085b75`
(including Dylan's shared backend from PR #22 and Amara's merge in PR #23).

## Why this change is needed

The integration branch lost the login/register routes and screens from PR #19, kept
profile validation referring to a removed model, and dropped the request-provider and
details routing from the original Find fix (`12418af`) during PR #21's branch merge.

The repair retains the shared bottom navigation, component organization, Game-based
interests, User-based friends, Friends tab and session screens. Create/edit now use
one validated form. Find and details share one RequestProvider; the navigation and
request state survive Android configuration changes through AppViewModel.

## Shared Supabase connection

Project: `pwajoxmmfqhodegjonxj`. The repair reuses Dylan's `AppModule` client and
Auth/Profile/Friendship repositories. Configure `supabase.local.properties` from
the example file, or set `SUPABASE_URL` and `SUPABASE_PUBLISHABLE_KEY` environment
variables (environment variables take precedence). The properties file is ignored;
CI uses the repository Actions variables. Only the public URL and publishable key
belong in the client, never a service-role key or account password.

`SharedAccountRepository` adapts the shared repositories to `AccountViewModel` and
the screen model. It creates no second Supabase client and makes no direct database
calls. The shared Profile repository now supports full-field creation in one insert,
MBTI persistence and batch profile reads for the Friends tab. The username-only
creation API remains available for existing callers. Existing avatar values and
additional platforms survive edits; `created_at` is left to the database on creation.

Supabase Auth manages registration, email confirmation, login,
local-device logout, persistent sessions and token refresh. The Auth UUID is the
profile `id`, and is available as `AccountState.userId` and `UserProfileData.userId`.

The app uses the existing `public.profiles` table and owner-only INSERT/UPDATE RLS
policies. Authenticated users can read profiles; anonymous profile reads are denied.
Creating an auth account does not imply a profile exists: users complete their
profile after confirming their email and signing in. Failed profile reads show a
retry state rather than overwriting unknown data. Saves update the UI only after
the database accepts them. Account switching/sign-out clears the previous profile.

| App field | Existing database column |
| --- | --- |
| userId | id (auth.users UUID) |
| username | username (unique ignoring case; 3–30 ASCII letters, digits, underscores) |
| interests | favourite_games (game names, text array) |
| platform / additionalPlatforms | platforms (primary displayed; other saved entries retained) |
| skillLevel | skill_level |
| playStyle | play_preferences |
| mbti | mbti (optional added column) |

The additive migration `supabase/migrations/20261115000000_profile_mbti.sql` was
applied through the project's SQL Editor on November 15, 2026. It is safe to rerun.
The original schema grants INSERT/UPDATE per column. The migration therefore also
grants INSERT/UPDATE on `mbti` to `authenticated`; without that grant, saves fail.
That grant was applied and verified on November 15. Existing row-level policies
still enforce ownership. Avatar values and creation timestamps are preserved.

Friends are loaded from accepted `friendships` rows using Auth UUIDs. Removal calls
the existing `remove_friend(p_friendship_id)` RPC instead of bypassing its permissions.
The legacy User model's password/email fields are not used for authentication or
filled from other users' accounts. Friend discovery/addition and requests/groups remain
the Connections owner's work; the unfinished add-friend control is disabled.

## Boundaries and handoff

- Session and connection repositories now share the exact same client/session as accounts.
  The Find screen still uses the existing in-memory sample session provider; this
  repair does not claim to implement Supabase session creation/search or join approval.
- Android and desktop use the SDK's platform session storage; browsers use its web
  storage. Stored sessions are credentials. Android shared preferences are excluded
  from cloud backups and device transfer. Passwords remain only in the form's memory.
- Email confirmation remains enabled. Confirm the email, then return to the app and
  log in; deep-link/email-link auto-login is not part of this change.
- Compilation and fake-repository unit tests do not prove live authentication or
  database authorization. Verify those with a test account before merging.

## Review and test checklist

- Build Android debug/release, lint, desktop packaging and JS/Wasm web targets.
- Run profile/credential validation, profile mapping and account-state tests on supported targets.
- Android: Find → details → Back; guest Profile restrictions; rotate while in details.
- Test account: register/confirm/login, invalid credentials, create profile, edit it,
  restart app and confirm session/profile restoration, log out and check access is blocked.
- Confirm a rejected save retains existing data, duplicate usernames show an error,
  and signed-in users cannot update another user's profile.
- Verify friend removal using disposable test friendships before claiming it verified live.

## Validation performed — November 15, 2026

- The complete local workflow command passed: JVM and Android host tests, JS and
  Wasm Chrome browser tests, Android debug/release lint and APKs, Windows MSI
  packaging, and both web production distributions. Logs: `backend-final-checks.log`.
- Each target ran 24 shared tests, including the real shared repositories against
  a mock HTTP server. Covered full-field insert/update, authenticated request headers,
  preserving avatar/platform/game/MBTI data, rejecting a different profile owner,
  confirmation without a session, local logout, batch friend profiles and removal RPC.
  Dylan's nine environment-gated JVM manual tests were not enabled for live execution.
- One JS incremental compiler cache error occurred after integration. Rebuilding
  JS tests with `-Pkotlin.incremental.js=false` succeeded, then the full command with
  normal settings succeeded. No persistent compiler override was added.
- Android emulator, live project: the user's existing profile draft saved after the
  MBTI column grant was added. Installing the combined APK over that app restored
  its signed-in session and saved profile. The Edit screen successfully saved the
  existing values through the shared backend. Find → details → Back worked; logout
  cleared account access and the Profile tab required login again.
- Fresh registration/email confirmation was not repeated live in the combined build.
  Live friend removal and cross-account database-policy tests remain unperformed;
  those operations were covered only by simulated responses/client-side checks.
- Windows packaging passed; macOS/Linux packaging requires those operating systems.
  Webpack emitted existing bundle-size/dynamic-import warnings and test-only Node
  module resolution messages, but the browser test reports confirm actual execution.

## AI assistance context for the eventual PR

The user requested repair of merge regressions while retaining teammates' layout,
navigation, profile and Friends work, followed by integration with the team's shared
Supabase project. AI assisted with tracing commits, adapting the model/form, connecting
the existing backend, adding tests and checking builds. The user subsequently asked
to preserve these repairs while reusing Dylan's shared backend and extending missing
fields/configuration. The main choices were to keep one client, reuse the existing
repositories/schema/RPCs, use Auth UUIDs as identity, retain the Kotlin SDK's
session lifecycle, and keep session/group features outside this repair. Reviewers should
inspect the combined behavior and the validation results; this document is not a claim
that the author or teammates have already reviewed or understood every change.

References: [Supabase Kotlin installation](https://supabase.com/docs/reference/kotlin/installing),
[registration](https://supabase.com/docs/reference/kotlin/auth-signup),
[row-level security](https://supabase.com/docs/guides/database/postgres/row-level-security).
