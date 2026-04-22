package com.taskmanager.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.taskmanager.dao.TaskDao;
import com.taskmanager.database.TaskDatabase;
import com.taskmanager.model.Task;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskRepository {

    private final TaskDao taskDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public TaskRepository(Application application) {
        TaskDatabase db = TaskDatabase.getInstance(application);
        taskDao = db.taskDao();
    }

    // ── Write operations (off main thread) ────────────────────────────────────

    public void insert(Task task, InsertCallback callback) {
        executor.execute(() -> {
            long id = taskDao.insertTask(task);
            if (callback != null) callback.onInserted((int) id);
        });
    }

    public void insert(Task task) {
        executor.execute(() -> taskDao.insertTask(task));
    }

    public void update(Task task) {
        executor.execute(() -> taskDao.updateTask(task));
    }

    public void delete(Task task) {
        executor.execute(() -> taskDao.deleteTask(task));
    }

    public void deleteById(int id) {
        executor.execute(() -> taskDao.deleteById(id));
    }

    public void getTaskByIdAsync(int id, SingleTaskCallback callback) {
        executor.execute(() -> {
            Task task = taskDao.getTaskById(id);
            if (callback != null) callback.onResult(task);
        });
    }

    // ── Read operations (LiveData, observed on main thread) ───────────────────

    public LiveData<List<Task>> getAllTasks()              { return taskDao.getAllTasks(); }
    public LiveData<List<Task>> getPendingTasks()         { return taskDao.getPendingTasks(); }
    public LiveData<List<Task>> getCompletedTasks()       { return taskDao.getCompletedTasks(); }
    public LiveData<List<Task>> searchTasks(String q)     { return taskDao.searchTasks(q); }
    public LiveData<List<Task>> getByCategory(String cat) { return taskDao.getTasksByCategory(cat); }
    public LiveData<List<Task>> getByPriority(int p)      { return taskDao.getTasksByPriority(p); }
    public LiveData<Integer>    getPendingCount()          { return taskDao.getPendingCount(); }
    public LiveData<Integer>    getCompletedCount()        { return taskDao.getCompletedCount(); }

    public LiveData<List<Task>> getTasksForToday(long start, long end) {
        return taskDao.getTasksForToday(start, end);
    }

    public LiveData<List<Task>> getUpcomingTasks(long endOfDay) {
        return taskDao.getUpcomingTasks(endOfDay);
    }

    public LiveData<Integer> getTodayCount(long start, long end) {
        return taskDao.getTodayCount(start, end);
    }

    // ── Callbacks ─────────────────────────────────────────────────────────────

    public interface InsertCallback   { void onInserted(int newId); }
    public interface SingleTaskCallback { void onResult(Task task); }
}
