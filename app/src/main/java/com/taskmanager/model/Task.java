package com.taskmanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;
    private String description;
    private long dueDate;          // epoch millis
    private long reminderTime;     // epoch millis (0 = no reminder)
    private int priority;          // 0=Low  1=Medium  2=High
    private String category;       // "Work" | "Personal" | "Study"
    private boolean completed;
    private boolean recurring;
    private String recurrenceType; // "daily" | "weekly" | null
    private long createdAt;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Task() {}

    public Task(String title, String description, long dueDate, long reminderTime,
                int priority, String category) {
        this.title        = title;
        this.description  = description;
        this.dueDate      = dueDate;
        this.reminderTime = reminderTime;
        this.priority     = priority;
        this.category     = category;
        this.completed    = false;
        this.recurring    = false;
        this.createdAt    = System.currentTimeMillis();
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public int getId()                         { return id; }
    public void setId(int id)                  { this.id = id; }

    public String getTitle()                   { return title; }
    public void setTitle(String t)             { this.title = t; }

    public String getDescription()             { return description; }
    public void setDescription(String d)       { this.description = d; }

    public long getDueDate()                   { return dueDate; }
    public void setDueDate(long d)             { this.dueDate = d; }

    public long getReminderTime()              { return reminderTime; }
    public void setReminderTime(long t)        { this.reminderTime = t; }

    public int getPriority()                   { return priority; }
    public void setPriority(int p)             { this.priority = p; }

    public String getCategory()                { return category; }
    public void setCategory(String c)          { this.category = c; }

    public boolean isCompleted()               { return completed; }
    public void setCompleted(boolean c)        { this.completed = c; }

    public boolean isRecurring()               { return recurring; }
    public void setRecurring(boolean r)        { this.recurring = r; }

    public String getRecurrenceType()          { return recurrenceType; }
    public void setRecurrenceType(String t)    { this.recurrenceType = t; }

    public long getCreatedAt()                 { return createdAt; }
    public void setCreatedAt(long c)           { this.createdAt = c; }

    // ── Helpers ───────────────────────────────────────────────────────────────

    public String getPriorityLabel() {
        return switch (priority) {
            case 2 -> "High";
            case 1 -> "Medium";
            default -> "Low";
        };
    }
}
