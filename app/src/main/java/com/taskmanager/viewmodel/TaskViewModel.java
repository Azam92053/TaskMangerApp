package com.taskmanager.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.taskmanager.model.Task;
import com.taskmanager.repository.TaskRepository;
import java.util.Calendar;
import java.util.List;

public class TaskViewModel extends AndroidViewModel {

    private final TaskRepository repository;

    // ── LiveData exposed to UI ────────────────────────────────────────────────
    private final LiveData<List<Task>> allTasks;
    private final LiveData<List<Task>> pendingTasks;
    private final LiveData<List<Task>> completedTasks;
    private final LiveData<Integer>    pendingCount;
    private final LiveData<Integer>    completedCount;

    private final MutableLiveData<String> searchQuery    = new MutableLiveData<>("");
    private final MutableLiveData<String> filterCategory = new MutableLiveData<>(null);
    private final MutableLiveData<Integer> filterPriority = new MutableLiveData<>(-1);

    public TaskViewModel(@NonNull Application application) {
        super(application);
        repository     = new TaskRepository(application);
        allTasks       = repository.getAllTasks();
        pendingTasks   = repository.getPendingTasks();
        completedTasks = repository.getCompletedTasks();
        pendingCount   = repository.getPendingCount();
        completedCount = repository.getCompletedCount();
    }

    // ── Today / Upcoming ─────────────────────────────────────────────────────

    public LiveData<List<Task>> getTodayTasks() {
        long[] range = getTodayRange();
        return repository.getTasksForToday(range[0], range[1]);
    }

    public LiveData<List<Task>> getUpcomingTasks() {
        return repository.getUpcomingTasks(getTodayRange()[1]);
    }

    public LiveData<Integer> getTodayCount() {
        long[] range = getTodayRange();
        return repository.getTodayCount(range[0], range[1]);
    }

    private long[] getTodayRange() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        long end = cal.getTimeInMillis();
        return new long[]{start, end};
    }

    // ── Search & Filter ───────────────────────────────────────────────────────

    public LiveData<List<Task>> searchTasks(String query) {
        return repository.searchTasks(query);
    }

    public LiveData<List<Task>> getByCategory(String category) {
        return repository.getByCategory(category);
    }

    public LiveData<List<Task>> getByPriority(int priority) {
        return repository.getByPriority(priority);
    }

    // ── CRUD operations ───────────────────────────────────────────────────────

    public void insert(Task task) {
        repository.insert(task);
    }

    public void insert(Task task, TaskRepository.InsertCallback callback) {
        repository.insert(task, callback);
    }

    public void update(Task task) {
        repository.update(task);
    }

    public void delete(Task task) {
        repository.delete(task);
    }

    public void deleteById(int id) {
        repository.deleteById(id);
    }

    public void toggleComplete(Task task) {
        task.setCompleted(!task.isCompleted());
        repository.update(task);
    }

    public void getTaskById(int id, TaskRepository.SingleTaskCallback callback) {
        repository.getTaskByIdAsync(id, callback);
    }

    // ── Getters for LiveData ──────────────────────────────────────────────────

    public LiveData<List<Task>> getAllTasks()      { return allTasks; }
    public LiveData<List<Task>> getPendingTasks()  { return pendingTasks; }
    public LiveData<List<Task>> getCompletedTasks(){ return completedTasks; }
    public LiveData<Integer>    getPendingCount()  { return pendingCount; }
    public LiveData<Integer>    getCompletedCount(){ return completedCount; }
}
