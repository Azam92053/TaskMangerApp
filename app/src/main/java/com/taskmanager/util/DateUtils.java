package com.taskmanager.util;

import java.text.SimpleDateFormat;
import java.util.*;

public class DateUtils {

    private static final SimpleDateFormat DATE_FMT  =
            new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private static final SimpleDateFormat DT_FMT    =
            new SimpleDateFormat("MMM dd, yyyy  hh:mm a", Locale.getDefault());

    public static String formatDate(long millis) {
        if (millis <= 0) return "No date";
        return DATE_FMT.format(new Date(millis));
    }

    public static String formatDateTime(long millis) {
        if (millis <= 0) return "No reminder";
        return DT_FMT.format(new Date(millis));
    }

    /** Returns epoch millis for start-of-today (00:00:00) */
    public static long startOfToday() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /** Returns epoch millis for end-of-today (23:59:59) */
    public static long endOfToday() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59);
        c.set(Calendar.MILLISECOND, 999);
        return c.getTimeInMillis();
    }

    public static boolean isOverdue(long dueDate) {
        return dueDate > 0 && dueDate < System.currentTimeMillis();
    }
}
