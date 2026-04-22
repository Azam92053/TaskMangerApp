# 📱 Task Manager App — Android

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white"/>
  <img src="https://img.shields.io/badge/Language-Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white"/>
  <img src="https://img.shields.io/badge/Architecture-MVVM-5C6BC0?style=for-the-badge"/>
  <img src="https://img.shields.io/badge/Database-Room%20%2F%20SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white"/>
  <img src="https://img.shields.io/badge/UI-Material%20Design%203-757DE8?style=for-the-badge&logo=materialdesign&logoColor=white"/>
  <img src="https://img.shields.io/badge/Min%20SDK-API%2026-brightgreen?style=for-the-badge"/>
</p>

> A clean, offline-first Android task management app that helps users create, organize, track, and complete daily tasks efficiently. Built with **Java**, **MVVM architecture**, **Room database**, and **Material Design 3**.

---

## 📸 Screenshots

| Home / Dashboard | Add Task | Filter & Search |
|:---:|:---:|:---:|
| Today's tasks with stats card | Full task form with date picker | Chip filters + search bar |

> Run the project on an emulator to see the full UI with Light & Dark mode support.

---

## ✨ Features

### 📋 Task Management
- ✅ Create, edit, and delete tasks
- ✅ Title, description, due date, priority, and category fields
- ✅ Mark tasks as complete with a checkbox (strikethrough animation)
- ✅ Swipe left to delete with **Undo** (Snackbar)

### 🗂️ Organization
- ✅ Priority levels — **Low / Medium / High** (colour-coded bar on each card)
- ✅ Categories — **Work / Personal / Study / Other**
- ✅ Filter tasks by category and priority using Material Chips
- ✅ Search tasks by keyword in real time

### 📊 Dashboard
- ✅ Stats card showing **Today / Pending / Done** counts
- ✅ Bottom navigation — **Today / Upcoming / All Tasks / Completed**
- ✅ Overdue tasks highlighted in red

### ⏰ Reminders & Notifications
- ✅ Set a reminder with date + time picker
- ✅ Local push notifications via **AlarmManager**
- ✅ Alarms rescheduled automatically after device reboot
- ✅ Recurring tasks — **Daily / Weekly** toggle

### 🌙 UI & Experience
- ✅ Light and Dark mode (auto follows system setting)
- ✅ Material Design 3 theming
- ✅ Smooth list animations with **DiffUtil**
- ✅ Fully offline — no internet required

---

## 🏗️ Architecture

This project follows the **MVVM (Model-View-ViewModel)** pattern recommended by Google for Android apps.

```
UI Layer (View)
    │   observes LiveData
    ▼
ViewModel Layer
    │   calls repository methods
    ▼
Repository Layer
    │   decides data source
    ▼
Data Layer (Room / SQLite)
```

### Data Flow
```
User Action → Activity → ViewModel → Repository → Room DAO → SQLite
                  ↑                                              │
                  └──────── LiveData (auto-update) ─────────────┘
```

---

## 📁 Project Structure

```
TaskManagerApp/
│
├── app/
│   ├── build.gradle                        # App dependencies & SDK config
│   ├── proguard-rules.pro                  # Release build obfuscation rules
│   │
│   └── src/main/
│       ├── AndroidManifest.xml             # Permissions, activities, receivers
│       │
│       ├── java/com/taskmanager/
│       │   │
│       │   ├── TaskManagerApp.java         # Application class (notification channel init)
│       │   │
│       │   ├── model/
│       │   │   └── Task.java               # Room @Entity — data model
│       │   │
│       │   ├── dao/
│       │   │   └── TaskDao.java            # Room @Dao — all SQL queries
│       │   │
│       │   ├── database/
│       │   │   └── TaskDatabase.java       # Room @Database — singleton
│       │   │
│       │   ├── repository/
│       │   │   └── TaskRepository.java     # Single source of truth
│       │   │
│       │   ├── viewmodel/
│       │   │   └── TaskViewModel.java      # Exposes LiveData to UI
│       │   │
│       │   ├── ui/
│       │   │   ├── activities/
│       │   │   │   ├── MainActivity.java           # Home screen
│       │   │   │   └── AddEditTaskActivity.java     # Create / Edit task form
│       │   │   │
│       │   │   └── adapters/
│       │   │       └── TaskAdapter.java    # RecyclerView ListAdapter + DiffUtil
│       │   │
│       │   ├── notification/
│       │   │   ├── NotificationHelper.java          # Schedule / show notifications
│       │   │   ├── ReminderBroadcastReceiver.java   # Fires when alarm triggers
│       │   │   └── BootReceiver.java                # Reschedules alarms after reboot
│       │   │
│       │   └── util/
│       │       └── DateUtils.java          # Date formatting, today range, overdue check
│       │
│       └── res/
│           ├── layout/
│           │   ├── activity_main.xml           # Main screen layout
│           │   ├── activity_add_edit_task.xml  # Task form layout
│           │   └── item_task.xml               # RecyclerView row layout
│           │
│           ├── menu/
│           │   └── bottom_nav_menu.xml         # Bottom navigation items
│           │
│           ├── drawable/
│           │   ├── ic_notification.xml         # Bell icon vector
│           │   ├── ic_launcher_foreground.xml  # App icon foreground
│           │   ├── ic_launcher_background.xml  # App icon background
│           │   ├── bg_search.xml               # Search bar background
│           │   ├── bg_spinner.xml              # Spinner border background
│           │   └── bg_chip_category.xml        # Category pill background
│           │
│           ├── values/
│           │   ├── colors.xml                  # App colour palette
│           │   ├── strings.xml                 # All string resources + arrays
│           │   ├── themes.xml                  # Light theme (Material 3)
│           │   └── dimens.xml                  # Dimension resources
│           │
│           └── values-night/
│               └── themes.xml                  # Dark theme (Material 3)
│
├── build.gradle                            # Project-level Gradle config
├── settings.gradle                         # Module inclusion
├── gradle.properties                       # Gradle JVM args & flags
├── gradle/wrapper/
│   └── gradle-wrapper.properties           # Gradle version
└── README.md
```

---

## 🛠️ Tech Stack

| Category | Technology |
|---|---|
| **Language** | Java 21 |
| **Architecture** | MVVM (Model-View-ViewModel) |
| **Database** | Room 2.6.1 (SQLite) |
| **Reactive Data** | LiveData + ViewModel (Lifecycle 2.8.6) |
| **UI** | XML Layouts + Material Design 3 |
| **Notifications** | AlarmManager + BroadcastReceiver |
| **Background Tasks** | ExecutorService |
| **Build System** | Gradle 8.9 + AGP 8.5.0 |
| **Min SDK** | API 26 (Android 8.0 Oreo) |
| **Target SDK** | API 35 (Android 15) |

---

## 📦 Dependencies

```groovy
// Material Design 3
implementation 'com.google.android.material:material:1.12.0'

// Room Database
implementation 'androidx.room:room-runtime:2.6.1'
annotationProcessor 'androidx.room:room-compiler:2.6.1'

// Lifecycle — ViewModel + LiveData
implementation 'androidx.lifecycle:lifecycle-viewmodel:2.8.6'
implementation 'androidx.lifecycle:lifecycle-livedata:2.8.6'

// RecyclerView
implementation 'androidx.recyclerview:recyclerview:1.3.2'

// AppCompat + Core
implementation 'androidx.appcompat:appcompat:1.7.0'
implementation 'androidx.core:core:1.13.1'

// CoordinatorLayout (FAB + AppBar behaviour)
implementation 'androidx.coordinatorlayout:coordinatorlayout:1.2.0'

// WorkManager (future recurring task enhancements)
implementation 'androidx.work:work-runtime:2.9.1'
```

---

## 🚀 Getting Started

### Prerequisites

| Tool | Version |
|---|---|
| Android Studio | Hedgehog (2023.1.1) or newer |
| JDK | 21.x (e.g. 21.0.8) |
| Android SDK | API 35 |
| Gradle | 8.9 (auto-downloaded by wrapper) |
| Device / Emulator | Android 8.0+ (API 26+) |

### Installation Steps

**Step 1 — Download & Extract**
```
Download TaskManagerApp.zip
Right-click → Extract All → TaskManagerApp/ folder will be created
```

**Step 2 — Open in Android Studio**
```
Android Studio → File → Open
→ Select the extracted TaskManagerApp/ folder
→ Click OK
```

**Step 3 — Set Gradle JDK to Java 21**
```
File → Settings → Build, Execution, Deployment → Build Tools → Gradle
→ Gradle JDK → select JDK 21.x
→ Click OK
```

**Step 4 — Update local.properties (if needed)**

Android Studio auto-generates this. If it shows an error, open `local.properties` and update:
```properties
# Windows example
sdk.dir=C\:\\Users\\YourName\\AppData\\Local\\Android\\Sdk

# Mac / Linux example
sdk.dir=/Users/YourName/Library/Android/sdk
```

**Step 5 — Sync & Run**
```
File → Sync Project with Gradle Files
→ Wait for sync to complete (first time: 2–5 min)
→ Select your device / emulator from the toolbar dropdown
→ Press ▶️ Run  (or Shift + F10)
```

---

## 🔧 Common Errors & Fixes

| Error Message | Cause | Fix |
|---|---|---|
| `Unable to start daemon process` | Inline `#` comment on a JVM args line in `gradle.properties` | Comments must be on their own line — never after a value |
| `SDK location not found` | `local.properties` missing or wrong path | Set `sdk.dir` to your actual Android SDK path |
| `Could not resolve dependencies` | No internet or proxy issue | Check connection → File → Sync Project with Gradle Files |
| `Minimum SDK version mismatch` | Device running Android < 8.0 | Use emulator or device with API 26+ |
| `R cannot be resolved` | Stale build cache | Build → Clean Project → then Rebuild Project |
| `JAVA_HOME not set` | JDK not configured in Studio | File → Settings → Gradle → Gradle JDK → pick JDK 21 |
| Emulator extremely slow | No hardware acceleration | AVD Manager → Edit device → Graphics: Hardware - GLES 2.0 |
| `ClassNotFoundException` in Gradle | Wrong JVM flag syntax | Remove inline comments from `gradle.properties` value lines |

---

## 🔑 Permissions

| Permission | Required On | Why |
|---|---|---|
| `POST_NOTIFICATIONS` | Android 13+ (API 33) | Display task reminder notifications |
| `SCHEDULE_EXACT_ALARM` | Android 12+ (API 31) | Fire reminders at exact scheduled time |
| `USE_EXACT_ALARM` | Android 13+ (API 33) | Alternative exact alarm permission |
| `RECEIVE_BOOT_COMPLETED` | All versions | Reschedule alarms wiped on device reboot |
| `VIBRATE` | All versions | Vibrate device on notification |
| `WAKE_LOCK` | All versions | Ensure alarm fires in low-power mode |

> ⚠️ `POST_NOTIFICATIONS` requires a **runtime permission request** on Android 13+. Add this to `MainActivity.onCreate()`:
> ```java
> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
>     ActivityCompat.requestPermissions(this,
>         new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
> }
> ```

---

## 🗄️ Database Schema

**Table: `tasks`**

| Column | Type | Description |
|---|---|---|
| `id` | INTEGER PK autoincrement | Unique task identifier |
| `title` | TEXT | Task title (required) |
| `description` | TEXT | Optional task description |
| `dueDate` | INTEGER | Due date in epoch milliseconds |
| `reminderTime` | INTEGER | Reminder time in epoch milliseconds (0 = none) |
| `priority` | INTEGER | 0 = Low · 1 = Medium · 2 = High |
| `category` | TEXT | "Work" · "Personal" · "Study" · "Other" |
| `completed` | INTEGER | 0 = pending · 1 = done |
| `recurring` | INTEGER | 0 = one-time · 1 = recurring |
| `recurrenceType` | TEXT | "daily" · "weekly" · null |
| `createdAt` | INTEGER | Creation timestamp in epoch milliseconds |

---

## ⚙️ Key Implementation Decisions

### Why MVVM?
Separates concerns cleanly. The Activity only handles UI. The ViewModel holds business logic and survives screen rotation. The Repository is the single source of truth.

### Why Room over raw SQLite?
Room provides compile-time SQL validation, eliminates boilerplate cursor code, and natively returns `LiveData` — so the UI automatically refreshes when data changes with zero manual polling.

### Why AlarmManager over WorkManager for notifications?
`AlarmManager` fires at exact times, which is critical for task reminders. `WorkManager` is designed for deferrable background work where exact timing is not required.

### Why ActivityResultLauncher over startActivityForResult()?
`startActivityForResult()` was deprecated in API 30. `ActivityResultLauncher` is lifecycle-safe, registered before the Activity starts, and eliminates the fragile `requestCode` integer pattern.

### Why a single Observer instance for LiveData?
Switching tabs or filters called `.observe()` repeatedly, stacking multiple anonymous observers on the same `LiveData`. Using a single named `Observer<List<Task>>` with `removeObserver()` before each switch prevents duplicate updates and memory leaks.

### Why ApplicationContext for notification calls?
Notification scheduling callbacks run on background threads after `finish()` is called. Using `Activity.this` at that point would be a context leak — the Activity is already destroyed. `getApplicationContext()` is safe from any thread at any lifecycle point.

---

## 📋 Functional Requirements Coverage

| ID | Requirement | Status |
|---|---|:---:|
| FR1 | User can create a task | ✅ |
| FR2 | User can edit / delete a task | ✅ |
| FR3 | User can mark task as complete | ✅ |
| FR4 | User can set reminders | ✅ |
| FR5 | App sends local notifications | ✅ |
| FR6 | User can categorize tasks | ✅ |
| FR7 | User can view tasks by date | ✅ |
| FR8 | Data stored locally (Room / SQLite) | ✅ |

---

## 📐 Non-Functional Requirements

| Requirement | Target | How Achieved |
|---|---|---|
| Performance | App loads < 2 seconds | Lightweight Room DB, no network calls, DiffUtil for smooth list updates |
| Reliability | No data loss | Room transactions, swipe-to-delete with Undo (Snackbar) |
| Compatibility | Android 8.0+ (API 26) | `minSdk = 26` enforced in `build.gradle` |
| Offline Support | Full functionality | Room SQLite — zero internet dependency |
| Code Quality | No deprecation warnings | All deprecated APIs replaced with modern equivalents |
| Security | ProGuard on release | `minifyEnabled true` + `shrinkResources true` in release build type |

---

## 🔮 Future Enhancements

- [ ] **Firebase Cloud Sync** — sync tasks across multiple devices
- [ ] **Google Sign-In** — user authentication and profile
- [ ] **Home Screen Widget** — quick task overview on launcher
- [ ] **Voice Input** — add tasks by speaking
- [ ] **AI Task Suggestions** — smart suggestions based on usage patterns
- [ ] **Shared / Collaborative Tasks** — assign tasks to other users
- [ ] **Task Statistics** — weekly/monthly productivity charts
- [ ] **Export to CSV** — backup and share tasks

---

## 🧪 Running Tests

```bash
# Unit tests (JVM)
./gradlew test

# Instrumented tests (requires connected device or running emulator)
./gradlew connectedAndroidTest
```

| Test Location | Type |
|---|---|
| `app/src/test/java/com/taskmanager/` | JVM Unit Tests |
| `app/src/androidTest/java/com/taskmanager/` | Android Instrumented Tests |

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch — `git checkout -b feature/your-feature-name`
3. Commit your changes — `git commit -m "Add: your feature description"`
4. Push to the branch — `git push origin feature/your-feature-name`
5. Open a Pull Request

---

## 👨‍💻 Author

Built as a comprehensive learning project based on a real-world PRD (Product Requirements Document).

**Stack:** Java 21 · Android · MVVM · Room · LiveData · AlarmManager · Material Design 3

---

## 📄 License

```
MIT License

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files, to deal in the Software
without restriction, including without limitation the rights to use, copy,
modify, merge, publish, distribute, sublicense, and/or sell copies of the
Software.
```
