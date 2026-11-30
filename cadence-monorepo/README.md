# Cadence — Voice-First Daily Accountability

Cadence is an offline-first Android daily accountability app with a Next.js 15 release/download site. It is designed around a forgiving daily loop: **Plan → Prompt → Act → Report → Reflect**. It does not use streak penalties, accounts, a hosted database, paid APIs, or remote AI.

> **Build and device-validation status:** This repository has been assembled, but this execution environment did not have an Android SDK, Gradle installation, network access for dependency resolution, or access to the TECNO POP 7. The Android and Next.js builds and the seven-day hardware gate therefore remain **unverified** here. Do not describe this package as a device-certified production release until the documented gates pass.

## Monorepo

```text
cadence-monorepo/
├── android/                         # Kotlin 2.0, Compose Material 3, Room, AlarmManager
│   ├── app/src/main/                # Manifest, database, domain, receivers, services, UI
│   ├── app/src/test/                # State-machine and briefing unit tests
│   ├── gradle/wrapper/              # Pinned Gradle distribution configuration
│   └── gradlew                      # Small distribution bootstrap wrapper
├── web/                             # Next.js 15 App Router marketing/download site
├── .github/workflows/
│   └── release-apk.yml              # Tests, lint, APK build, tag-based GitHub Release
└── docs/
    ├── DEVICE_VALIDATION.md         # Seven-day dogfooding gate and fallback evidence log
    └── DESIGN_AND_ARCHITECTURE.md   # Tokens, state machine, offline and alarm decisions
```

## Android app

### Requirements

- JDK 17
- Android SDK Platform 35 and Build Tools 35.0.0
- Gradle 8.9 (the included `android/gradlew` / `android\gradlew.bat` download and cache this distribution on first run)
- Android Studio with Kotlin 2.0.21 support is recommended

### Build and test

From the repository root:

```bash
cd android
./gradlew testDebugUnitTest lintDebug
./gradlew assembleDebug
./gradlew assembleRelease
```

The debug APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`. The release APK is written to `android/app/build/outputs/apk/release/app-release.apk`.

The app has **no `INTERNET` permission** in its manifest, and Android cloud backup/device-transfer backup are disabled for app data. Tasks and status are stored in Room/SQLite. Morning and evening copy is generated locally and deterministically. Speech recognition is attempted only through Android's on-device recognizer and only when the OS reports that recognizer is available. TTS selects a voice marked as not requiring a network connection. It also requires optional Android Notification Policy Access to inspect DND state; without that access, or when DND/silent mode is active, it falls back to the silent local notification channel. Cadence never changes the DND policy. Android speech/TTS engines and their downloadable language models are device-provided dependencies, so their offline availability must be checked on the target phone.

### Task transitions

The requested edges are enforced by `TaskStateMachine` and applied with a Room compare-and-set update (`WHERE id = ? AND status = ?`) to prevent stale UI actions from changing a newer state.

| Current state | Allowed next state |
|---|---|
| `PENDING` | `IN_PROGRESS`, `SKIPPED`, `RESCHEDULED` |
| `IN_PROGRESS` | `COMPLETED`, `SNOOZED` (+10 min), `SKIPPED` |
| `COMPLETED` | `PENDING` (one tap: reopen tomorrow) |
| `SKIPPED` | `PENDING` (one tap: reopen tomorrow) |
| `SNOOZED` | `IN_PROGRESS`, `SKIPPED` |
| `RESCHEDULED` | `IN_PROGRESS`, `SKIPPED` |

The final two recovery rows are deliberate completion of an underspecified part of the supplied transition list: without an exit edge, a task entering `SNOOZED` or `RESCHEDULED` would become permanently stuck. No transition from either holding state directly to `COMPLETED` is allowed; the task must be started first. Reopening a completed/skipped task changes it to `PENDING` and moves it to tomorrow at the same device-local clock time.

### Reminder precision and background behavior

- `SCHEDULE_EXACT_ALARM` is declared and checked via `AlarmManager.canScheduleExactAlarms()` before every exact scheduling attempt.
- When access is absent or revoked, Cadence calls `setAndAllowWhileIdle()` as an **inexact** fallback. Delivery may be delayed or batched; second-level precision is never promised.
- The setup screen opens `Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM`, `Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`, and (optionally) `Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS` where supported.
- The boot/time receiver re-registers active `PENDING`, `SNOOZED`, and `RESCHEDULED` alarms after boot, device time changes, timezone changes, and exact-alarm permission grants.
- HiOS DuraSpeed and Auto-start are vendor-managed settings. The app can guide the user to Android battery settings but cannot reliably deep-link every HiOS firmware variant or override the manufacturer's policies.
- Notifications require user permission on Android 13+. Users can also disable or downgrade the channel in system settings.

## CI and GitHub Releases

`.github/workflows/release-apk.yml` runs on pushes to `main`, semantic tags matching `v*.*.*`, and manual dispatch. It executes:

```bash
./gradlew testDebugUnitTest lintDebug assembleRelease
```

When all four signing secrets exist, the job decodes `KEYSTORE_BASE64` and passes the signing properties to Gradle. If any secret is missing, Gradle uses Android's standard debug signing configuration so the APK build can proceed. A debug-signed APK is suitable for testing/sideloading only; it cannot be treated as a stable production signing identity, and replacing it later with a different signing key prevents in-place upgrades. Configure and back up the release keystore before distributing a production line.

A semantic tag publishes `cadence-android-latest.apk` as a GitHub Release asset. The download site reads the latest release directly from the GitHub Releases API and displays the tag and actual APK file size.

## Website / Vercel

The website lives in `/web` and is a Next.js 15 App Router project. It uses Material 3 semantic tonal roles for its surfaces and controls, Bebas Neue display typography and DM Sans body typography via `next/font`, responsive layouts, reduced-motion support, and a client-side GitHub Releases fetcher.

Local commands:

```bash
cd web
npm install
npm run lint
npm run typecheck
npm run build
npm run dev
```

Deploy to Vercel with **Root Directory = `web`**, Framework Preset = Next.js, and no database or environment variables required. The download panel is wired to:

`https://api.github.com/repos/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases/latest`

Before a release with an `.apk` asset exists, the site displays a safe link to the GitHub Releases page rather than inventing a download URL.

## Design source review

The required GitHub repositories were opened and their published README/skill guidance was inspected. The container's `git clone` command failed for all three because it could not resolve `github.com`; therefore the repositories were **not** locally cloned and no claim is made that local files were extracted. The inspected sources were [claude-frontend-skills](https://github.com/edkaydev/claude-frontend-skills), [material-design-3-ui-skill](https://github.com/edkaydev/material-design-3-ui-skill), and [mobile-app-ui-design](https://github.com/ceorkm/mobile-app-ui-design). The reviewed guidance was applied as design decisions: semantic Material 3 color roles, adaptive layouts and accessibility, purposeful containment instead of card-everything, distinctive display/body type pairing, restrained motion, a 4/8-point spacing rhythm, and thumb-reachable mobile actions. No source repository files are vendored in this project.

## Definition of done

A successful CI build and passing JVM tests are necessary but not sufficient. The TECNO POP 7 hardware gate in [`docs/DEVICE_VALIDATION.md`](docs/DEVICE_VALIDATION.md) must be completed for seven consecutive days, with zero missed critical reminders, before claiming device readiness. Memory/PSS and cold-start limits also require measurement on that exact 2 GB device; they cannot be inferred from source code or CI.
