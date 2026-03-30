# 🌙 Sleep Tracker — Android App

A complete Android Studio sleep tracking app built with Kotlin.

---

## Features
- **Real-time Chronometer** — counts elapsed sleep time
- **Sleep Stage Detection** — Falling Asleep → Light Sleep → Deep Sleep → REM (auto-detected by duration)
- **Goal Progress Bar** — visual fill showing % of nightly sleep goal met
- **Bedtime Goal Setting** — TimePicker lets users set a target bedtime
- **Target Duration** — SeekBar to set 4–12 hour sleep goal (0.5h steps)
- **SharedPreferences Persistence** — up to 30 rolling daily records saved
- **History Screen** — RecyclerView with all records + analytics (avg, best night, session count)
- **Error Handling** — Stop blocked before Start; reset confirm dialog; invalid-input toasts
- **Night-friendly UI** — deep dark color palette (#0D0F1A background)

---

## Project Structure

```
SleepTracker/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/sleeptracker/
│       │   ├── MainActivity.kt          ← Core tracking logic
│       │   ├── SleepHistoryActivity.kt  ← History + analytics
│       │   ├── SettingsActivity.kt      ← Bedtime & duration goals
│       │   └── SleepRecord.kt           ← Data class
│       └── res/
│           ├── layout/
│           │   ├── activity_main.xml
│           │   ├── activity_sleep_history.xml
│           │   ├── activity_settings.xml
│           │   └── item_sleep_record.xml
│           ├── values/
│           │   ├── colors.xml
│           │   ├── strings.xml
│           │   └── themes.xml
│           ├── drawable/
│           │   ├── stage_bg.xml
│           │   └── progress_bar_drawable.xml
│           └── menu/
│               └── main_menu.xml
├── build.gradle
├── settings.gradle
└── gradle.properties
```

---

## Setup in Android Studio

1. **Open Android Studio** → File → New → Import Project
2. Select the `SleepTracker/` folder
3. Let Gradle sync (it will download all dependencies automatically)
4. Run on an emulator (API 24+) or a physical device

### Minimum SDK
- `minSdk 24` (Android 7.0 Nougat)
- `targetSdk 34` (Android 14)

---

## Dependencies (app/build.gradle)

```groovy
implementation 'androidx.core:core-ktx:1.12.0'
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.11.0'
implementation 'androidx.cardview:cardview:1.0.0'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'com.google.code.gson:gson:2.10.1'
```

---

## Sleep Stage Logic

| Elapsed Time     | Stage           | Color     |
|------------------|-----------------|-----------|
| 0 – 15 min       | Falling Asleep  | Blue      |
| 15 – 30 min      | Light Sleep 💤  | Indigo    |
| 30 – 90 min      | Deep Sleep 🌙   | Purple    |
| 90 – 120 min     | REM Sleep 🌀    | Teal      |
| 120 – 180 min    | Deep Sleep 🌙   | Purple    |
| 180+ min         | Light Sleep 💤  | Indigo    |

---

## Color Palette

| Token            | Hex       | Usage                    |
|------------------|-----------|--------------------------|
| bg_primary       | #0D0F1A   | App background           |
| bg_card          | #161829   | Card surfaces            |
| text_primary     | #E8EAFF   | Main text                |
| text_secondary   | #7B82B8   | Labels / hints           |
| accent_blue      | #5B8DFC   | Timer, progress, CTA     |
| btn_start        | #4F7BED   | Start/Sleep button       |
| btn_stop         | #EF4444   | Stop/Wake Up button      |

---

## Data Persistence

Sleep records are stored in `SharedPreferences` as a JSON array (via Gson):

```json
[
  {
    "date": "2026-03-18",
    "durationMinutes": 487,
    "startTimeMillis": 1742250000000,
    "endTimeMillis": 1742279220000
  }
]
```

Up to **30 records** are kept (rolling window). All analytics (average, best) are computed live from the stored list.

---

## Screens

### MainActivity
- Chronometer (large blue font)
- Sleep Stage badge (color-coded, rounded)
- Progress bar toward nightly goal
- Start / Wake Up / Reset buttons
- Navigation to History and Settings

### SleepHistoryActivity
- Analytics card: Average Sleep, Best Night, Total Sessions
- RecyclerView list of all records with date, time range, duration and quality emoji

### SettingsActivity
- TimePicker for bedtime goal
- SeekBar for target duration (4h–12h, 0.5h steps)
- Save and Clear History buttons
