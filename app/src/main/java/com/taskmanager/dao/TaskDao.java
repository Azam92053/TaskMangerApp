package com.taskmanager.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.taskmanager.model.Task;
import java.util.List;

@Dao
public interface TaskDao {

    // ── Insert / Update / Delete ──────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertTask(Task task);

    @Update
    void updateTask(Task task);

    @Delete
    void deleteTask(Task task);

    @Query("DELETE FROM tasks WHERE id = :taskId")
    void deleteById(int taskId);

    // ── Queries ───────────────────────────────────────────────────────────────

    @Query("SELECT * FROM tasks ORDER BY dueDate ASC, priority DESC")
    LiveData<List<Task>> getAllTasks();

    @Query("SELECT * FROM tasks WHERE completed = 0 ORDER BY dueDate ASC, priority DESC")
    LiveData<List<Task>> getPendingTasks();

    @Query("SELECT * FROM tasks WHERE completed = 1 ORDER BY dueDate DESC")
    LiveData<List<Task>> getCompletedTasks();

    // Today's tasks  (midnight → midnight)
    @Query("SELECT * FROM tasks WHERE dueDate BETWEEN :startOfDay AND :endOfDay ORDER BY priority DESC")
    LiveData<List<Task>> getTasksForToday(long startOfDay, long endOfDay);

    // Upcoming tasks (after today)
    @Query("SELECT * FROM tasks WHERE dueDate > :endOfDay AND completed = 0 ORDER BY dueDate ASC")
    LiveData<List<Task>> getUpcomingTasks(long endOfDay);

    // Filter by category
    @Query("SELECT * FROM tasks WHERE category = :category ORDER BY dueDate ASC")
    LiveData<List<Task>> getTasksByCategory(String category);

    // Filter by priority
    @Query("SELECT * FROM tasks WHERE priority = :priority ORDER BY dueDate ASC")
    LiveData<List<Task>> getTasksByPriority(int priority);

    // Search by keyword
    @Query("SELECT * FROM tasks WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY dueDate ASC")
    LiveData<List<Task>> searchTasks(String query);

    // Single task by id
    @Query("SELECT * FROM tasks WHERE id = :id")
    Task getTaskById(int id);

    // Count helpers for dashboard
    @Query("SELECT COUNT(*) FROM tasks WHERE completed = 0")
    LiveData<Integer> getPendingCount();

    @Query("SELECT COUNT(*) FROM tasks WHERE completed = 1")
    LiveData<Integer> getCompletedCount();

    @Query("SELECT COUNT(*) FROM tasks WHERE dueDate BETWEEN :start AND :end")
    LiveData<Integer> getTodayCount(long start, long end);
}
