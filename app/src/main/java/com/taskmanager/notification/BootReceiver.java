package com.taskmanager.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.taskmanager.database.TaskDatabase;
import com.taskmanager.model.Task;
import java.util.List;
import java.util.concurrent.Executors;

/**
 * Reschedules all pending reminders after device reboot
 * (alarms are wiped on reboot by Android OS).
 */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;

        Executors.newSingleThreadExecutor().execute(() -> {
            TaskDatabase db = TaskDatabase.getInstance(context);
            List<Task> tasks = db.taskDao().getAllTasks().getValue();
            if (tasks == null) return;

            long now = System.currentTimeMillis();
            for (Task task : tasks) {
                if (!task.isCompleted() && task.getReminderTime() > now) {
                    NotificationHelper.scheduleReminder(context, task);
                }
            }
        });
    }
}
