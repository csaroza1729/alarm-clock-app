# Alarm Clock App

Android alarm app (min SDK 31, target 35) that lets users create groups of equally-spaced alarms firing on selected days, plus single one-off alarms. Alarms fire full-screen over the lock screen, support snooze, survive reboot, and are fully managed via AlarmManager exact alarms.

Package: `com.cdsar.alarmclock`

## Build and Run Commands

```
./gradlew assembleDebug              # build debug APK
./gradlew installDebug               # build + install to connected device
./gradlew test                       # unit tests
./gradlew connectedAndroidTest       # instrumented tests (device/emulator required)
```

## Architecture

- **Language / UI**: Kotlin, Jetpack Compose + Material 3 (core icons only — no extended)
- **Pattern**: MVVM + Clean Architecture (domain → data → ui layers)
- **DI**: Hilt (`SingletonComponent` for all modules)
- **Database**: Room v6, file `alarm_clock.db`; two entities: `alarm_groups`, `snoozed_alarms`
- **Async**: Kotlin Coroutines + `StateFlow` (never `LiveData`)
- **Persistence**: DataStore Preferences — `"onboarding"` file (OnboardingStore), `"settings"` file (ThemeRepository)
- **Alarms**: `AlarmManager.setExactAndAllowWhileIdle`, max 70 PendingIntents per group (7 days × 10 alarms)
- **Theme**: `AppTheme` enum (10 palettes) + `ThemeMode` enum (LIGHT/DARK/SYSTEM); `MainActivity` and `AlarmFiringActivity` both inject `ThemeRepository`, resolve dark/light from `ThemeMode`, and pass the correct `ColorScheme` to `AlarmClockTheme`

## Key Domain Concepts

- **AlarmGroup** (`domain/model/AlarmGroup.kt`): label, startTime, endTime, incrementMinutes, dayPattern, isEnabled, enabledAlarmsMask (Long bitmask), alarmTimesOverride (List\<Int\>), isSingleAlarm, ringtoneUri, isSnoozedForToday, resumeAtMidnight
- **DayPattern** (`domain/model/DayPattern.kt`): bitmask — Mon=1, Tue=2, Wed=4, Thu=8, Fri=16, Sat=32, Sun=64; stored as INTEGER in Room
- **Alarm times**: stored as minutes-since-midnight (0–1439); reconstruct with `LocalTime.of(minutes/60, minutes%60)`
- **enabledAlarmsMask**: Long bitmask; bit N set = alarm slot N enabled; default `-1L` = all enabled
- **alarmTimesOverride**: non-empty list overrides the computed start→end range; cleared on group edit
- **PendingIntent request code**: `requestCode(groupId, timeMinutes, dayOfWeek)` in `AlarmSchedulerImpl.kt` — stable hash, same week-over-week so `FLAG_UPDATE_CURRENT` naturally replaces slots
- **SnoozedAlarm** (`domain/model/SnoozedAlarm.kt`): stored in Room; holds `requestCode` so UI can cancel; `AlarmReceiver` deletes it on fire and skips weekly reschedule
- **Today-snooze**: `isSnoozedForToday=true` on an AlarmGroup means today's PendingIntents are cancelled while `isEnabled` stays `true`. A midnight `AlarmManager` job (`MidnightResetReceiver`) clears this flag and reschedules normally. `AlarmScheduler.schedule()` skips today's day when `isSnoozedForToday=true`. UI shows a "Resumes tomorrow" badge with a cancel (×) to re-enable today immediately.
- **AppTheme** (`ui/theme/AppTheme.kt`): enum of 10 palettes; each entry declares explicit hex values for both `lightScheme` and `darkScheme` (13 color roles per mode) — no computed blending
- **ThemeMode** (`ui/theme/ThemeMode.kt`): enum with three values — `LIGHT`, `DARK`, `SYSTEM`; persisted to DataStore under key `"theme_mode"` in ThemeRepository; `SYSTEM` is the default and delegates to `isSystemInDarkTheme()`

## Coding Conventions

- Always use `StateFlow` for ViewModel UI state; never `LiveData`
- ViewModels must not import Android framework classes — **exception**: `GroupListViewModel` uses `@ApplicationContext` for `AlarmManager` (snooze cancel only)
- All UI in Compose — no XML layouts
- Use Hilt for all DI — no manual instantiation
- Disabled cards/rows use `Modifier.alpha(0.5f)`, not color overrides
- All time display: 12-hour AM/PM via `UiExt.kt:asAmPm()` (`LocalTime.asAmPm()`)
- Material icons: core set only. Use `Canvas` to draw shapes when no core icon exists (see `SelectionIcon` in `GroupListScreen.kt` for the partial-selection dash)
- `buildConfig = true` is enabled in `buildFeatures`; use `BuildConfig.VERSION_NAME` for version display
- Each `preferencesDataStore` extension must be `private` and declared in the same file as the class that uses it

## File Map

| File | Purpose |
|------|---------|
| `ui/AppNavHost.kt` | Nav graph + `AppViewModel` (onboarding gate) |
| `ui/Screen.kt` | All route constants and `ARG_GROUP_ID` |
| `ui/grouplist/GroupListScreen.kt` | Main screen; multi-select UI, cards, dialogs |
| `ui/grouplist/GroupListViewModel.kt` | Main VM; `MultiSelectState`, bulk alarm ops |
| `ui/theme/AppTheme.kt` | 10-palette enum + color scheme builders |
| `ui/theme/Theme.kt` | `AlarmClockTheme(colorScheme)` composable |
| `data/AppDatabase.kt` | Room DB, version, all migrations |
| `data/DataModule.kt` | `@Provides` for DB, DAOs |
| `data/RepositoryModule.kt` | `@Binds` for repository interfaces |
| `scheduler/AlarmSchedulerImpl.kt` | Schedules/cancels PendingIntents; `requestCode()`; `midnightRequestCode()` |
| `scheduler/AlarmReceiver.kt` | Fires alarms, triggers notification + activity |
| `scheduler/MidnightResetReceiver.kt` | Clears `isSnoozedForToday` flag at midnight and reschedules the group |
| `MainActivity.kt` | Injects `ThemeRepository`, applies theme |
| `OnboardingStore.kt` | DataStore "onboarding" file |
| `data/ThemeRepository.kt` | DataStore "settings" file; persists `AppTheme` (`theme_name`) and `ThemeMode` (`theme_mode`) |
| `ui/theme/ThemeMode.kt` | `ThemeMode` enum: LIGHT, DARK, SYSTEM — persisted via ThemeRepository |

## Features Implemented

- Alarm groups: label, start/end time, increment (1–60 min), day-of-week pattern, per-alarm toggle
- Single alarm mode (no group name, one time slot)
- Group creation with live alarm preview and per-alarm time editing
- Group editing (label, times, increment, day pattern, ringtone)
- Multi-select on main screen: long-press to enter; contextual action bar with Delete, Move, New Group
- Full-screen alarm firing: wakes device, overrides lock screen, plays ringtone
- Snooze: 5/10/15 min; snoozed alarms show cancellable badge on main screen
- Next alarm indicator card (earliest upcoming alarm, relative time)
- Per-group ringtone via system picker with 2-second preview
- Settings screen: 10 selectable color palettes, live re-theme; display mode toggle (Light/System/Dark) via `SingleChoiceSegmentedButtonRow`; Canvas-drawn sun/phone/moon icons
- Onboarding: permission walkthrough on first launch, stored in DataStore
- Weekly auto-reschedule after each alarm fires; reboot recovery via `BootReceiver`
- "Turn off for today only" — bottom sheet when toggling off a recurring alarm: skips today, shows "Resumes tomorrow" badge, auto-resumes at midnight via `MidnightResetReceiver`

## Known Gaps and TODOs

- No unit tests for DAO, repository, or scheduler logic; `room-testing` not added to `build.gradle.kts`
- No DB migration test strategy (`MigrationTestHelper`)
- Lock screen override behavior not fully testable on emulator — test on physical device
- Next alarm card relative-time string does not auto-refresh while screen is open
- Ringtone preview in `RingtoneRow` does not stop on mid-preview navigation

## Common Patterns

**Adding a new screen**
1. Create `ui/screenname/ScreenNameScreen.kt` + `ScreenNameViewModel.kt`
2. Add `object ScreenName : Screen("screen_name")` in `Screen.kt`
3. Add `composable(Screen.ScreenName.route) { ScreenNameScreen(...) }` in `AppNavHost.kt`
4. Pass nav callbacks as lambdas from the calling screen (never pass `NavController` directly)
> Read `AppNavHost.kt` and `Screen.kt` before adding any screen.

**Adding a DataStore preference**
1. Declare `private val Context.xxxDataStore by preferencesDataStore(name = "file")` at top of repository file
2. Add `val key = xxxPreferencesKey("key_name")` in the repository
3. Expose as `Flow<T>` via `context.xxxDataStore.data.map { prefs -> prefs[key] ?: default }`
4. In ViewModel: `.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), default)`

**Adding a Room entity + DAO**
1. Create `data/XxxEntity.kt` (`@Entity(tableName = "xxx")`) and `data/XxxDao.kt` (`@Dao`)
2. Add both to `AppDatabase`: add to `entities = [...]`, add abstract `fun xxxDao(): XxxDao`
3. Bump `version`, add `MIGRATION_N_(N+1)` object in `AppDatabase.Companion`, register in `DataModule` builder
4. Add `@Provides @Singleton fun provideXxxDao(db: AppDatabase): XxxDao = db.xxxDao()` in `DataModule`
> Read `AppDatabase.kt` and `DataModule.kt` before adding any entity.

**Adding a Hilt binding**
- Concrete object (`@Provides`): add to `DataModule` (`object`, `@InstallIn(SingletonComponent::class)`)
- Interface → impl (`@Binds`): add to `RepositoryModule` or `SchedulerModule` (`abstract class`)

**Calling AlarmScheduler after alarm data changes**
```kotlin
scheduler.cancel(group)                        // always cancel first
if (group.isEnabled) scheduler.schedule(group) // then reschedule if enabled
```
For bulk operations (move/create): use `repository.reorganizeAlarms(...)` (`@Transaction`) then cancel originals and schedule updated groups. See `GroupListViewModel.deleteSelected()` for the pattern.

## CLAUDE.md Maintenance Rules

### When to update
- New screen added
- New data model or database table added
- New architectural pattern introduced
- Major feature completed
- Coding convention established or changed

### When NOT to update
- Bug fixes, UI tweaks, single field additions, style/color changes

### How to update
- Modify only the relevant section — do not rewrite the entire file
- Keep total length under 150 lines
- Run a full rewrite using the master rewrite prompt every 4–5 major features
