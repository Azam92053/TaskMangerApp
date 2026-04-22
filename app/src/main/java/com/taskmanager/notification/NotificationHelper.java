package com.taskmanager.notification;

import android.app.*;
import android.content.*;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.taskmanager.R;
import com.taskmanager.model.Task;

public class NotificationHelper {

    public static final String CHANNEL_ID   = "task_reminders";
    public static final String CHANNEL_NAME = "Task Reminders";
    public static final String EXTRA_TITLE  = "task_title";
    public static final String EXTRA_DESC   = "task_description";
    public static final String EXTRA_ID     = "task_id";

    // ── Create notification channel (call once in Application/MainActivity) ──

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Reminders for your tasks");
            channel.enableVibration(true);
            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    // ── Schedule a reminder via AlarmManager ─────────────────────────────────

    public static void scheduleReminder(Context context, Task task) {
        if (task.getReminderTime() <= 0) return;

        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarm == null) return;

        Intent intent = new Intent(context, ReminderBroadcastReceiver.class);
        intent.putExtra(EXTRA_TITLE, task.getTitle());
        intent.putExtra(EXTRA_DESC,  task.getDescription());
        intent.putExtra(EXTRA_ID,    task.getId());

        PendingIntent pi = PendingIntent.getBroadcast(
                context,
                task.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarm.canScheduleExactAlarms()) {
            alarm.set(AlarmManager.RTC_WAKEUP, task.getReminderTime(), pi);
        } else {
            alarm.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, task.getReminderTime(), pi);
        }
    }

    // ── Cancel a scheduled reminder ───────────────────────────────────────────

    public static void cancelReminder(Context context, int taskId) {
        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarm == null) return;

        Intent intent = new Intent(context, ReminderBroadcastReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(
                context,
                taskId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarm.cancel(pi);
    }

    // ── Show the notification (called from BroadcastReceiver) ─────────────────

    public static void showNotification(Context context, int taskId,
                                         String title, String description) {
        Intent mainIntent = context.getPackageManager()
                .getLaunchIntentForPackage(context.getPackageName());
        PendingIntent contentIntent = PendingIntent.getActivity(
                context, taskId, mainIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(description != null && !description.isEmpty()
                        ? description : "Tap to view your task")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) manager.notify(taskId, builder.build());
    }
}
