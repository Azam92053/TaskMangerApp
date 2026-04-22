package com.taskmanager.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderBroadcastReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        int    taskId = intent.getIntExtra(NotificationHelper.EXTRA_ID, -1);
        String title  = intent.getStringExtra(NotificationHelper.EXTRA_TITLE);
        String desc   = intent.getStringExtra(NotificationHelper.EXTRA_DESC);

        NotificationHelper.showNotification(context, taskId, title, desc);
    }
}
