# Interval Alarm Clock App

## Project Structure
- Package name: com.cdsar.alarmclock
- Min SDK: 31 (Android 12)
- Target SDK: 35

## Build Commands
./gradlew assembleDebug       # build debug APK
./gradlew test                # run unit tests
./gradlew connectedAndroidTest # run instrumented tests

## Tech Stack
- Language: Kotlin
- UI: Jetpack Compose + Material 3
- Architecture: MVVM + Clean Architecture
- Dependency Injection: Hilt
- Database: Room (version 5)
- Async: Kotlin Coroutines + StateFlow
- Alarms: AlarmManager (setExactAndAllowWhileIdle)
- Persistence: DataStore Preferences (onboarding flag)

## Key Domain Concepts
- AlarmGroup: a labeled group of alarms with a start time, end time,
  increment (in minutes), day-of-week pattern, enabled/disabled state,
  and an optional ringtone URI
- DayPattern: which days of the week the group fires, stored as a bitmask
  (Mon=1, Tue=2, Wed=4, Thu=8, Fri=16, Sat=32, Sun=64)
- SnoozedAlarm: a one-time alarm derived from a fired alarm; stored in
  Room so the UI can show a snooze badge and allow cancellation
- Alarms are re-scheduled weekly by AlarmReceiver after each firing
- All alarms are re-scheduled on reboot via BootReceiver

## Conventions
- All UI in Jetpack Compose — no XML layouts
- ViewModels use StateFlow for UI state, never expose LiveData
- ViewModels must not reference Android framework classes directly
  (exception: GroupListViewModel injects @ApplicationContext for
  AlarmManager access needed by cancelSnooze)
- Alarm times stored as minutes-since-midnight in Room
- Each PendingIntent uses a unique request code: hash of (groupId + time + date)
- Use Hilt for all dependency injection — no manual DI

## Key Constraints
- Check canScheduleExactAlarms() before scheduling; redirect to settings if false
- Android limits ~500 PendingIntents per app — batch alarms if range/increment
  could produce large counts

## Features

- Alarm groups with label, start time, end time, increment, and
  day-of-week pattern (Sunday-first: S M T W T F S)
- Single alarm option with optional label (no group name required)
- Individual alarms visible and toggleable on the main screen
  under their group header, or standalone for single alarms
- Group creation with live preview of generated alarms before
  confirmation, with per-alarm time editing and toggling
- Group editing (label, times, increment, day pattern, ringtone)
- Auto-adjustment of End Time when Start Time changes to preserve
  the original duration
- Per-minute increment selector (1–60 minutes) for group alarms
- 12-hour AM/PM time pickers throughout the app
- Full-screen alarm firing experience that wakes the device from
  sleep, overrides the lock screen, plays loud alarm sound, and
  requires the user to tap Dismiss to stop
- Snooze functionality: 5/10/15 min options on the alarm firing screen;
  snoozed alarms show a cancellable badge on the main screen
- Next alarm indicator card at the top of the main screen showing the
  earliest upcoming alarm (regular or snoozed) with a relative time string
- Per-group ringtone selection via the system ringtone picker, with a
  2-second preview; stored as a URI string and used at firing time
- Material 3 color scheme (deep teal primary #006874) with disabled
  cards/rows rendered at 50% alpha
- Onboarding screen on first launch listing all required permissions
  with status icons; a single "Grant X" button walks through each
  ungranted permission in order; completion stored in DataStore so
  the screen is only shown once
- Alarms reschedule weekly automatically via AlarmReceiver
- Alarms survive device reboot via BootReceiver

## Key Decisions

- **DayPattern bitmask**: Mon=1, Tue=2, Wed=4, Thu=8, Fri=16, Sat=32, Sun=64 —
  stored as a single INTEGER in Room; arithmetic is done with DayOfWeek.value (1–7)
- **Alarm times as minutes-since-midnight**: avoids time zone complexity;
  LocalTime is reconstructed as LocalTime.of(minutes/60, minutes%60)
- **PendingIntent request codes**: stable hash of (groupId, timeMinutes, dayOfWeek.value) —
  using day-of-week (not the concrete date) keeps the same code week over week so
  FLAG_UPDATE_CURRENT naturally replaces each slot
- **AlarmFiringActivity over lock screen**: uses FLAG_SHOW_WHEN_LOCKED,
  FLAG_TURN_SCREEN_ON, FLAG_DISMISS_KEYGUARD, and TYPE_APPLICATION_OVERLAY
  to appear over lock screen
- **WakeLock handoff**: PARTIAL_WAKE_LOCK acquired in AlarmReceiver before
  launching AlarmFiringActivity, released once the activity window is shown
- **Notification**: built with PRIORITY_MAX, CATEGORY_ALARM, VISIBILITY_PUBLIC,
  and setFullScreenIntent(intent, true)
- **Per-alarm enabled states**: stored as a Long bitmask (enabled_alarms_mask) — bit N
  set means alarm index N is enabled; default -1L means all enabled
- **Per-alarm time overrides**: stored as comma-separated minutes-since-midnight in
  alarm_times_override TEXT column; non-empty value replaces the computed range in
  AlarmGroup.computeAlarmMinutes(); cleared when a group is edited via EditGroupScreen
- **Battery optimization exemption**: requested during onboarding to prevent AlarmManager
  from being throttled by Doze mode
- **All time display and input**: 12-hour AM/PM format via DateTimeFormatter("h:mm a")
- **Snooze PendingIntent request code**: derived from (snoozeUntilMillis / 1000).toInt()
  for sufficient uniqueness; stored in SnoozedAlarm so the UI can cancel it
- **Snooze alarms skip weekly reschedule**: AlarmReceiver checks EXTRA_IS_SNOOZE;
  if true, it deletes the SnoozedAlarm DB record and returns without scheduling
- **Onboarding via DataStore**: a boolean key "complete" in "onboarding" preferences
  file; AppNavHost reads it as a StateFlow before rendering so the start destination
  is always correct on first vs. subsequent launches
- **Next alarm computation**: GroupListViewModel.computeNextAlarm() iterates all
  enabled groups and active snoozed alarms, picking the minimum trigger time using
  the same nextTriggerMillis logic as AlarmSchedulerImpl
- **Ringtone URI propagation**: stored as TEXT in alarm_groups (default empty = system
  alarm); threaded through AlarmSchedulerImpl extras → AlarmReceiver → NotificationHelper
  → AlarmFiringActivity.EXTRA_RINGTONE_URI → startRingtone()
- **M3 color scheme**: deep teal seed (#006874); Color.kt defines the full tonal palette;
  disabled cards/rows use Modifier.alpha(0.5f) rather than color overrides
- **KeyboardArrowDown instead of ExpandMore**: material-icons-extended is not a project
  dependency; KeyboardArrowDown from the core set is used for the group chevron

## Required Permissions

- SYSTEM_ALERT_WINDOW (Display over other apps)
- USE_FULL_SCREEN_INTENT (API 34+)
- SCHEDULE_EXACT_ALARM / USE_EXACT_ALARM
- POST_NOTIFICATIONS (API 33+, requested at runtime)
- RECEIVE_BOOT_COMPLETED
- WAKE_LOCK
- REQUEST_IGNORE_BATTERY_OPTIMIZATIONS

## Permission Setup Flow

On first launch, OnboardingScreen walks the user through each permission in order.
The completion state is stored in DataStore; AppNavHost skips the onboarding screen
on all subsequent launches. The permission order is defined in PermissionHelper:
1. SYSTEM_ALERT_WINDOW
2. USE_FULL_SCREEN_INTENT (API 34+ only)
3. SCHEDULE_EXACT_ALARM (API 31+ only)
4. POST_NOTIFICATIONS (API 33+ only, requested via runtime dialog)
5. REQUEST_IGNORE_BATTERY_OPTIMIZATIONS

## Database Schema

Room database version 5. Migration history:
- v1→v2: ADD COLUMN enabled_alarms_mask INTEGER NOT NULL DEFAULT -1
- v2→v3: ADD COLUMN alarm_times_override TEXT NOT NULL DEFAULT ''
- v3→v4: ADD COLUMN is_single_alarm INTEGER NOT NULL DEFAULT 0
- v4→v5: CREATE TABLE snoozed_alarms (...);
         ALTER TABLE alarm_groups ADD COLUMN ringtone_uri TEXT NOT NULL DEFAULT ''

## Known Gaps

- `room-testing` dependency not yet added to build.gradle.kts
- No unit tests for DAO, repository, or scheduler logic
- No DB migration test strategy defined (e.g. MigrationTestHelper for v1→v2→v5)
- Emulator may not fully replicate lock screen override behavior;
  test on a physical device for alarm firing
- Next alarm card does not auto-refresh the relative time string while the
  screen is open (refreshes on DB change or screen return only)
- Ringtone preview in RingtoneRow does not stop if the user navigates away
  mid-preview (coroutine is scoped to the composable's rememberCoroutineScope)
