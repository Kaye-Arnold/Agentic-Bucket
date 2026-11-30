# TECNO POP 7 / BF6 validation gate

**Target:** TECNO POP 7, model BF6, Android 12, HiOS V11.0.0, 2 GB physical RAM.

This document is a test protocol, not a claim that the tests have already passed. Run it on the exact device and firmware used for acceptance. Do not count emulator results as hardware evidence.

## Seven-day dogfooding gate

Run the complete daily loop for seven consecutive calendar days with mobile data and Wi-Fi disabled for the whole test window:

1. Create at least one scheduled task each morning and verify the task appears in Room-backed UI after force-closing and reopening the app.
2. Receive the local reminder at its scheduled time; record exact/inexact mode and observed delay.
3. Use at least one voice interaction when an offline recognizer is available; confirm the manual input field is available immediately when offline speech is unavailable or fails.
4. Exercise `Start`, `Done`, `Snooze +10m`, `Skip`, one-hour reschedule, and `Reopen tomorrow` at least once over the seven days.
5. Complete the evening wrap-up and verify counts match the current task states.
6. Reboot at least once, change the device clock, and change timezone (record before/after local time) to verify active alarms re-register.
7. Test notification denial, exact-alarm denial, DND, silent mode, and offline speech failure using the fallback matrix below.

### Acceptance criteria

- **Seven consecutive days** of the full daily loop on the target BF6.
- **Zero missed critical reminders** while app notifications are enabled, required permissions are granted, the phone is powered on, and the device is not force-stopped.
- No crash, task loss, illegal state transition, duplicate task alarm, or corrupted task state across reboot/time-change cases.
- Every permission-denial path degrades honestly and remains usable.
- `dumpsys meminfo dev.cadence.app` PSS stays under 90 MB during ordinary dashboard/task/reminder use.
- Cold-start time stays below 1.2 seconds over at least ten measured launches after one warm-up launch. Use the same measurement method for all runs.

The last two resource thresholds are acceptance targets, not guarantees. Record the measurement tool, Android build number, sample count, minimum, median, maximum, and PSS sample conditions.

## Fallback verification log

Record one row per test run. Attach screenshots or screen recordings where possible, plus `adb logcat` snippets and a timestamp. Redact personal task content before sharing evidence.

| Case | Setup | Expected behavior | Evidence to record | Result |
|---|---|---|---|---|
| Notifications denied | Deny Android notification permission / disable Cadence channel | TTS may still speak only when enabled and permitted; no notification is falsely reported as delivered. UI setup link remains available. | Permission state, channel state, alarm timestamp, observed audio | Pending |
| Exact alarm denied | Revoke “Alarms & reminders” special access | `canScheduleExactAlarms()` is false; `setAndAllowWhileIdle()` is used. UI does not promise exact-second delivery. | Settings screenshot, logcat, scheduler precision, delay | Pending |
| Exact alarm granted | Grant special access and schedule a near-future task | Exact scheduling path is selected and task prompt appears. | Settings screenshot, scheduled time, received time | Pending |
| Offline speech unavailable | Disable data/Wi-Fi and ensure no offline speech model/provider is available | `SpeechService` returns `null` no later than four seconds; manual input remains visible/usable. | Network toggles, UI recording, recognition result/time | Pending |
| Offline speech failure | Start recognition, then trigger cancellation/error | No blocking spinner; user can type and save a task. | Error code, elapsed time, UI recording | Pending |
| TTS opt-out | Turn off Spoken reminders | No spoken reminder; notification path is attempted. | Toggle state, notification state | Pending |
| DND / silent | Enable DND, then silent/vibrate mode | TTS is suppressed when detectable; notification obeys channel/DND policy. Cadence does not force audio. | DND/ringer settings, audio observation, notification state | Pending |
| Reboot | Schedule active pending/snoozed/rescheduled task, restart phone | Receiver reads Room and re-registers eligible alarms after boot. | Reboot time, logcat, alarm arrival | Pending |
| Clock/timezone | Change clock and timezone | Receiver re-registers alarms using persisted epoch time. | Before/after device zone, alarm schedule, observed delivery | Pending |
| HiOS background controls | Compare default settings with battery/Auto-start exemptions | Record whether HiOS delays or blocks reminders; document exact UI labels for V11.0.0. | Settings screenshots, timestamps | Pending |

## Suggested measurement commands

With USB debugging enabled:

```bash
adb shell dumpsys meminfo dev.cadence.app
adb shell am force-stop dev.cadence.app
adb shell am start -W -n dev.cadence.app/.MainActivity
adb logcat -d -s ActivityTaskManager AlarmManager Cadence
```

For cold-start timing, clear the process before each sample and record `TotalTime` / `WaitTime` from `am start -W`. Do not clear app data between every run unless separately testing first-run behavior. `dumpsys alarm` can help inspect registered alarms; exact internal output varies by Android build.

## Sign-off log

- Device model / build fingerprint:
- HiOS build:
- App version / APK SHA-256:
- Test start date:
- Test end date:
- Consecutive days completed:
- Critical reminders scheduled / received / missed:
- Median / max reminder delay:
- Median / max cold start:
- PSS min / median / max:
- Fallback matrix completed by:
- Final status: **NOT RUN**
