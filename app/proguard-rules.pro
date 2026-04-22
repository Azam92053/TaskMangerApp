# ── Room ──────────────────────────────────────────────────────────────────────
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *
-keepclassmembers class * extends androidx.room.RoomDatabase {
    abstract *;
}

# ── App model ─────────────────────────────────────────────────────────────────
-keep class com.taskmanager.model.** { *; }

# ── Lifecycle ─────────────────────────────────────────────────────────────────
-keep class * extends androidx.lifecycle.ViewModel
-keep class * extends androidx.lifecycle.AndroidViewModel

# ── Notification / BroadcastReceiver ─────────────────────────────────────────
-keep class com.taskmanager.notification.** { *; }

# ── General Android ───────────────────────────────────────────────────────────
-keepattributes *Annotation*
-dontwarn kotlin.**
