# hush — Design Spec

**Date:** 2026-08-14
**Status:** Draft for review
**License:** MIT

## What & Why

hush is an open source Android home launcher for people who want their phone to be calm. The home screen is typography on a plain background: a clock, a short list of favorite apps as plain text, and a subtle daily screen-time total. No app icons, no widgets, no folders, no wallpaper.

hush reduces mindless app-opening through three deliberate frictions:

1. **No browsable app drawer.** Apps are reached only by typing their name into a search screen. You can't scroll a grid looking for something to do.
2. **Pause-before-open.** Apps you flag as "distracting" show a full-screen pause with a countdown (default 10s) before launching, with a "skip it" option that returns you to home instead.
3. **Screen-time awareness.** Today's total usage sits quietly on the home screen (via UsageStats, optional).

Privacy stance: hush never requests the `INTERNET` permission. It cannot phone home, and the README says so.

## Scope (v1)

**In:** Home (clock + date + up to 8 text favorites + screen time), Search (swipe up, type-to-filter, tap or IME-Go to launch), Pause screen, Settings (favorites, distracting list, pause duration, clock format), Onboarding (intro, pick favorites, set-default-launcher role request, optional usage access), dark/light following system.

**Out (v2+):** work-profile apps, app renaming/hiding, gestures beyond swipe-up, notifications count, grayscale mode, widgets of any kind (never).

## Technical Foundation

- Kotlin + Jetpack Compose, single `:app` module, manual DI (an `AppContainer` on the `Application`; no Hilt).
- Preferences DataStore for all persistence (favorites as an ordered `;`-joined component-name string, distracting set, pause seconds, clock format, onboarding flag). No Room.
- minSdk 26, target/compile latest stable. Gradle Kotlin DSL + version catalog.
- Zero Google-services/proprietary dependencies; `dependenciesInfo` stripped from APK — F-Droid-ready.
- Application ID: `dev.hush.launcher`.

## Architecture

Single activity (`MainActivity`), navigation is a plain `MutableStateFlow<Screen>` with a sealed interface (`Home`, `Search`, `Pause(app)`, `Settings`) rendered by `AnimatedContent` — no Navigation-Compose. One back rule: everything goes home; back on Home is swallowed (a HOME activity must never `finish()`).

Packages under `dev.hush.launcher`:

- `data/apps` — `AppRepository` backed by `LauncherApps`: `StateFlow<List<AppInfo>>` (label-sorted via Collator), change tracking via `LauncherApps.registerCallback` (no manifest broadcast receivers), launches via `LauncherApps.startMainActivity(component, user, …)`. App identity is `ComponentName.flattenToString()` — component, not package, so multi-activity apps behave.
- `data/settings` — `SettingsRepository` over Preferences DataStore; enforces the 8-favorite cap; exposes `Flow<HushSettings>` plus suspend mutators.
- `data/usage` — `UsageStatsRepository`: permission check via AppOps; screen time computed by `queryEvents` from local midnight summed over foreground intervals (not the misleading `queryUsageStats` daily buckets). Returns `null` without permission → Home omits the line and shows a dismissable one-time hint.
- `domain` — pure, framework-free functions: `AppSearch` (ranked filter: prefix > word-boundary > substring, diacritic/case-insensitive), `ScreenTimeFormatter` (millis → "2h 14m"), `sumForegroundMillis` (event-interval summation).
- `ui/{home,search,pause,settings,onboarding,theme}` — one ViewModel per screen taking repos + dispatcher via constructor.

## Launcher-specific behavior

- Manifest: `MAIN` + `HOME` + `DEFAULT` + `LAUNCHER` categories, `launchMode="singleTask"`, `stateNotNeeded`, `excludeFromRecents`, `clearTaskOnLaunch`. HOME press while alive routes through `onNewIntent` → reset to Home and clear transient state.
- Default-launcher flow: `RoleManager.createRequestRoleIntent(ROLE_HOME)` on API 29+, `Settings.ACTION_HOME_SETTINGS` fallback on 26–28. Never nags if declined.
- Pause countdown uses `SystemClock.elapsedRealtime()` (wall-clock changes can't skip it) and cancels if the activity stops mid-countdown — no background launches.
- Clock ticks on minute boundaries only; no seconds on a calm launcher.
- Edge-to-edge, opaque black/white background (no wallpaper window), bar icon contrast per theme.

## Error handling

- Launch failure (app uninstalled between refresh and tap): catch, refresh repository, show a plain-text notice.
- Favorite/distracting entries whose component no longer exists: filtered from display, lazily pruned on next edit.
- Package removed while its Pause screen is showing: pop to Home.
- Usage permission revoked mid-session: screen-time line disappears, no crash.

## Testing

- **JVM unit tests (TDD core):** search ranking, screen-time formatting, usage-event summation, settings round-trip + favorites cap (real DataStore against a temp dir), pause countdown with virtual time, ViewModel routing (distracting → Pause vs direct launch) with fake repos.
- **Instrumented (minimal):** launch smoke test, search flow with an injected fake container.
- **Manual on-device checklist** (`docs/manual-test-checklist.md`): default-launcher flows across API 26/29/34+, HOME/back behavior, live install/uninstall updates, pause-screen edge cases, TalkBack pass.

## Repo & release

MIT `LICENSE`, README (manifesto, screenshots, build steps, permission/privacy explanation), Android `.gitignore`, GitHub Actions CI (`lint testDebugUnitTest assembleDebug`, APK artifact), fastlane metadata structure for F-Droid, tagged releases (`v0.1.0`), keystore kept out of repo.

## Milestones

- **M0 Scaffold** — buildable APK selectable as HOME showing a calm blank screen; CI green.
- **M1 Domain core** — pure functions + settings repository, fully TDD, no UI.
- **M2 Apps + Home** — app repository, home screen, launching, HOME/back handling.
- **M3 Search** — swipe-up search, keyboard auto-focus, IME-Go top hit.
- **M4 Settings** — favorites (up/down reorder), distracting toggles, pause duration, clock format; long-press home opens Settings.
- **M5 Pause + screen time** — full product loop.
- **M6 Onboarding + polish + release** — role request, TalkBack pass, fastlane, `v0.1.0`.
