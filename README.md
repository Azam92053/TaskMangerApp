# 📱 Task Manager App — Android

A clean, offline-first task management app built with **Java + MVVM + Room + Material Design 3**.

---

## 🏗️ Architecture

```
MVVM  (Model → Repository → ViewModel → UI)
│
├── model/          Task.java          (Room @Entity)
├── dao/            TaskDao.java       (Room @Dao — all SQL queries)
├── database/       TaskDatabase.java  (Room singleton)
├── repository/     TaskRepository.java
├── viewmodel/      TaskViewModel.java
├── ui/
│   ├── activities/ MainActivity.java
│   │               AddEditTaskActivity.java
│   └── adapters/   TaskAdapter.java   (ListAdapter + DiffUtil)
├── notification/   NotificationHelper.java
│                   ReminderBroadcastReceiver.java
│                   BootReceiver.java
└── util/           DateUtils.java
```

---

## ✅ Features Implemented

| Feature | Status |
|---|---|
| Create / Edit / Delete tasks | ✅ |
| Title, description, due date, priority, category | ✅ |
| Mark task as complete (checkbox + strikethrough) | ✅ |
| Priority levels — Low / Medium / High (colour coded) | ✅ |
| Categories — Work / Personal / Study | ✅ |
| Dashboard stats — Today / Pending / Done | ✅ |
| Bottom navigation — Today / Upcoming / All / Completed | ✅ |
| Search tasks by keyword | ✅ |
| Filter by category and priority (Chips) | ✅ |
| Local notifications via AlarmManager | ✅ |
| Reminders with Date + Time picker | ✅ |
| Recurring tasks — Daily / Weekly toggle | ✅ |
| Alarm rescheduled after device reboot | ✅ |
| Swipe-to-delete with Undo (Snackbar) | ✅ |
| Offline-first — Room (SQLite) | ✅ |
| Light & Dark mode | ✅ |
| Material Design 3 theming | ✅ |
| MVVM + LiveData — no memory leaks | ✅ |
| DiffUtil — efficient RecyclerView updates | ✅ |
| ProGuard rules for release builds | ✅ |

---

## 🚀 Getting Started

### Requirements
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 8+
- Android SDK 34
- Minimum device: Android 8.0 (API 26)

### Steps

1. **Clone / copy** this project into Android Studio
2. Open `build.gradle` at the project root and let Gradle sync
3. Run on emulator or physical device (API 26+)

---

## 📦 Dependencies

| Library | Purpose |
|---|---|
| `androidx.room:room-runtime:2.6.1` | Local SQLite database |
| `androidx.lifecycle:lifecycle-viewmodel:2.8.6` | MVVM ViewModel |
| `androidx.lifecycle:lifecycle-livedata:2.8.6` | Reactive LiveData |
| `com.google.android.material:material:1.12.0` | Material Design 3 UI |
| `androidx.recyclerview:recyclerview:1.3.2` | Task list |
| `androidx.work:work-runtime:2.9.1` | WorkManager (future recurring) |
| `androidx.coordinatorlayout` | FAB + AppBar scroll behaviour |

---

## 🗂️ Project File Map

```
TaskManagerApp/
├── app/
│   ├── build.gradle
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/taskmanager/
│       │   ├── TaskManagerApp.java
│       │   ├── model/Task.java
│       │   ├── dao/TaskDao.java
│       │   ├── database/TaskDatabase.java
│       │   ├── repository/TaskRepository.java
│       │   ├── viewmodel/TaskViewModel.java
│       │   ├── ui/
│       │   │   ├── activities/
│       │   │   │   ├── MainActivity.java
│       │   │   │   └── AddEditTaskActivity.java
│       │   │   └── adapters/
│       │   │       └── TaskAdapter.java
│       │   ├── notification/
│       │   │   ├── NotificationHelper.java
│       │   │   ├── ReminderBroadcastReceiver.java
│       │   │   └── BootReceiver.java
│       │   └── util/
│       │       └── DateUtils.java
│       └── res/
│           ├── layout/
│           │   ├── activity_main.xml
│           │   ├── activity_add_edit_task.xml
│           │   └── item_task.xml
│           ├── menu/
│           │   └── bottom_nav_menu.xml
│           ├── drawable/
│           │   ├── ic_notification.xml
│           │   ├── bg_search.xml
│           │   ├── bg_spinner.xml
│           │   └── bg_chip_category.xml
│           └── values/
│               ├── colors.xml
│               ├── strings.xml
│               ├── themes.xml
│               ├── dimens.xml
│               └── [values-night/themes.xml]
├── build.gradle
└── settings.gradle
```

---

## 🔮 Future Enhancements (from PRD)

- Firebase cloud sync
- Google Sign-In
- Voice input for tasks
- AI-based task suggestions
- Home screen widget
- Shared / collaborative tasks

---

## ⚠️ Notes

- **Notification permission**: On Android 13+ (API 33), the app must request
  `POST_NOTIFICATIONS` at runtime. Add a permission-request dialog in `MainActivity`
  using `ActivityCompat.requestPermissions()`.
- **Exact alarm permission**: On Android 12+ (API 31), users may need to grant
  "Allow setting alarms and reminders" in system settings. The app gracefully
  falls back to inexact alarms if not granted.
- **Boot receiver**: Alarms are cleared on reboot by Android. `BootReceiver`
  automatically reschedules all pending reminders on device boot.
