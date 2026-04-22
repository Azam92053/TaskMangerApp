package com.taskmanager;

import android.app.Application;
import com.taskmanager.notification.NotificationHelper;

public class TaskManagerApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Create notification channel once at app startup
        NotificationHelper.createChannel(this);
    }
}
