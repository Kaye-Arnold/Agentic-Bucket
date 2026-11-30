# Cadence architecture and design notes

## Material 3 design decisions

The UI uses Material 3 semantic roles instead of scattered one-off colors. The light palette is based on a blue primary (`#465D91`), pale primary container (`#D9E2FF`), neutral cool surfaces (`#F5F6FC` / `#E8EAF3`), and a restrained tertiary accent (`#705A78`). Android uses dynamic Material You color schemes on Android 12+ and a semantic fallback palette otherwise. The UI relies on large type for the main action, short labels, clear status text, and a compact number of surface containers.

The marketing site uses the same semantic palette and Bebas Neue display / DM Sans body typography through Next.js font self-hosting. Android uses the device's local bold sans-serif family for display typography rather than downloading a font at runtime; this preserves the app's offline-first behavior and avoids bundling an unlicensed font file. Primary task controls are grouped close to the bottom of the interaction card for thumb reach. Spacing follows an 8-point rhythm with 4-point subdivisions. Motion is limited to small hover/focus transitions on the website and respects reduced-motion preferences.

## Offline boundary

- No `INTERNET` permission is present in the Android manifest.
- Android Auto Backup and device-transfer extraction are disabled for app data, so Room tasks/preferences are not copied through the OS backup system.
- Room is the source of truth for task state.
- Briefing generation is deterministic Kotlin code with no network/model calls.
- Exact and inexact reminders use `AlarmManager` and local broadcast receivers.
- Speech uses `SpeechRecognizer.createOnDeviceSpeechRecognizer`; if an on-device provider is unavailable or returns an error, the four-second coroutine completes with `null` so the visible text field remains usable.
- TTS selects a `Voice` where `isNetworkConnectionRequired == false`; no local voice, unsupported locale, focus denial, DND/silent state, or opt-out routes to the notification path.
- GitHub Releases API access exists only on the website; it is unrelated to the Android app's core loop.

## Task model

`TaskEntity.scheduledTime` stores an absolute epoch-millisecond instant; the UI renders that instant in the device's current time zone. Timezone and clock broadcasts re-register alarms using that stored instant. This means a timezone change does not reinterpret the task as a new wall-clock time; it preserves the chosen instant. The DAO's `transitionIfCurrent` is atomic with respect to the prior state and ensures UI race conditions cannot skip a state-machine check.

Timed states are holding states. Once their reminder appears, the user can start or skip. `SNOOZED` is only entered from `IN_PROGRESS` and is assigned `now + 10 minutes`. `RESCHEDULED` is only entered from `PENDING` and uses an explicit replacement time. Completed/skipped tasks can be reopened to pending tomorrow with the same local clock time.

## Alarm delivery guarantees

Exact scheduling is conditional on user-granted `SCHEDULE_EXACT_ALARM` access. The Android system may revoke that access, and the exact call is guarded by both a permission check and `SecurityException` fallback. The fallback uses `setAndAllowWhileIdle`, which is inexact and may be delayed by the OS. Notification delivery is separately contingent on notification permission and user channel settings. No code can promise delivery after force-stop, user-disabled notifications, all OEM background restrictions, or device shutdown before the reboot receiver is processed.

## Audio policy

The app offers optional Notification Policy Access so it can inspect DND without changing it. Without that access, or whenever the interruption filter is not `ALL`, ringer mode is not normal, media volume is zero, or audio focus is denied, TTS is suppressed. TTS also requires an offline voice. The fallback is a high-importance but silent `cadence_execution_prompts` notification with vibration enabled; Android/HiOS may still suppress or delay it based on user settings.
