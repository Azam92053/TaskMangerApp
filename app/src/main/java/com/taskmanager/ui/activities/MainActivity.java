package com.taskmanager.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;          // ✅ FIX 1: replaces startActivityForResult
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.taskmanager.R;
import com.taskmanager.model.Task;
import com.taskmanager.notification.NotificationHelper;
import com.taskmanager.ui.adapters.TaskAdapter;
import com.taskmanager.viewmodel.TaskViewModel;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "task_id";

    private TaskViewModel viewModel;
    private TaskAdapter   adapter;

    // ✅ FIX 1a: ActivityResultLauncher replaces deprecated startActivityForResult + onActivityResult
    private ActivityResultLauncher<Intent> addTaskLauncher;
    private ActivityResultLauncher<Intent> editTaskLauncher;

    // Views
    private RecyclerView         recyclerView;
    private FloatingActionButton fab;
    private BottomNavigationView bottomNav;
    private SearchView           searchView;
    private ChipGroup            chipGroupFilter;
    private TextView             tvPendingCount, tvCompletedCount, tvTodayCount;
    private View                 dashboardCard;

    private String currentCategory = null;
    private int    currentPriority = -1;
    private int    currentNavId    = R.id.nav_today;

    // ✅ FIX 2: Single shared Observer — prevents observer accumulation on tab/filter switches
    private final Observer<List<Task>> taskListObserver = tasks -> adapter.submitList(tasks);

    // Tracks the currently active LiveData so we can remove its observer before switching
    private LiveData<List<Task>> activeLiveData = null;

    // ─────────────────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NotificationHelper.createChannel(this);
        registerActivityLaunchers();   // must be called before any click that uses them
        bindViews();
        setupRecyclerView();
        setupViewModel();
        setupBottomNav();
        setupFab();
        setupSearch();
        setupFilterChips();
    }

    // ── ActivityResult launchers (replaces startActivityForResult / onActivityResult) ──

    private void registerActivityLaunchers() {
        // Add task — no result data needed; LiveData refreshes list automatically
        addTaskLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> { /* LiveData handles UI refresh automatically */ }
        );

        // Edit task — same: LiveData handles UI refresh
        editTaskLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> { /* LiveData handles UI refresh automatically */ }
        );
    }

    // ── View binding ──────────────────────────────────────────────────────────

    private void bindViews() {
        recyclerView     = findViewById(R.id.recycler_tasks);
        fab              = findViewById(R.id.fab_add_task);
        bottomNav        = findViewById(R.id.bottom_navigation);
        searchView       = findViewById(R.id.search_view);
        chipGroupFilter  = findViewById(R.id.chip_group_filter);
        tvPendingCount   = findViewById(R.id.tv_pending_count);
        tvCompletedCount = findViewById(R.id.tv_completed_count);
        tvTodayCount     = findViewById(R.id.tv_today_count);
        dashboardCard    = findViewById(R.id.dashboard_card);
    }

    // ── RecyclerView + swipe + item clicks ────────────────────────────────────

    private void setupRecyclerView() {
        adapter = new TaskAdapter();
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Swipe-to-delete
        ItemTouchHelper.SimpleCallback swipeCallback =
                new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
                    @Override
                    public boolean onMove(@NonNull RecyclerView rv,
                                         @NonNull RecyclerView.ViewHolder vh,
                                         @NonNull RecyclerView.ViewHolder target) {
                        return false;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) {
                        // ✅ FIX 3: getBindingAdapterPosition() replaces deprecated getAdapterPosition()
                        int position = vh.getBindingAdapterPosition();
                        if (position != RecyclerView.NO_ID) {
                            Task task = adapter.getTaskAt(position);
                            deleteTaskWithUndo(task);
                        }
                    }
                };
        new ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerView);

        adapter.setOnTaskClickListener(new TaskAdapter.OnTaskClickListener() {
            @Override
            public void onTaskClick(Task task) {
                // ✅ FIX 1b: use editTaskLauncher instead of startActivityForResult
                Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
                intent.putExtra(EXTRA_TASK_ID, task.getId());
                editTaskLauncher.launch(intent);
            }

            @Override
            public void onCheckboxClick(Task task, boolean isChecked) {
                task.setCompleted(isChecked);
                viewModel.update(task);
            }

            @Override
            public void onDeleteClick(Task task) {
                deleteTaskWithUndo(task);
            }
        });
    }

    // ── ViewModel + LiveData observers ────────────────────────────────────────

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);
        loadTasksForCurrentTab();

        // Dashboard stat counts — these are always active, no tab-switching needed
        viewModel.getPendingCount().observe(this, count ->
                tvPendingCount.setText(count != null ? String.valueOf(count) : "0"));
        viewModel.getCompletedCount().observe(this, count ->
                tvCompletedCount.setText(count != null ? String.valueOf(count) : "0"));
        viewModel.getTodayCount().observe(this, count ->
                tvTodayCount.setText(count != null ? String.valueOf(count) : "0"));
    }

    // ── Bottom navigation ─────────────────────────────────────────────────────

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(item -> {
            currentCategory = null;
            currentPriority = -1;
            currentNavId    = item.getItemId();
            resetChips();
            loadTasksForCurrentTab();
            return true;
        });
    }

    /**
     * ✅ FIX 2: Removes the previous observer before attaching a new one.
     * This prevents multiple observers stacking up on every tab/filter switch,
     * which caused duplicate list updates and potential memory leaks.
     */
    private void observeTaskList(LiveData<List<Task>> newLiveData) {
        if (activeLiveData != null) {
            activeLiveData.removeObserver(taskListObserver);  // detach old observer
        }
        activeLiveData = newLiveData;
        activeLiveData.observe(this, taskListObserver);       // attach to new source
    }

    private void loadTasksForCurrentTab() {
        if (currentNavId == R.id.nav_today) {
            dashboardCard.setVisibility(View.VISIBLE);
            observeTaskList(viewModel.getTodayTasks());
        } else if (currentNavId == R.id.nav_upcoming) {
            dashboardCard.setVisibility(View.GONE);
            observeTaskList(viewModel.getUpcomingTasks());
        } else if (currentNavId == R.id.nav_completed) {
            dashboardCard.setVisibility(View.GONE);
            observeTaskList(viewModel.getCompletedTasks());
        } else {
            dashboardCard.setVisibility(View.GONE);
            observeTaskList(viewModel.getAllTasks());
        }
    }

    // ── FAB ───────────────────────────────────────────────────────────────────

    private void setupFab() {
        fab.setOnClickListener(v -> {
            // ✅ FIX 1c: use addTaskLauncher instead of startActivityForResult
            Intent intent = new Intent(this, AddEditTaskActivity.class);
            addTaskLauncher.launch(intent);
        });
    }

    // ── Search ────────────────────────────────────────────────────────────────

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText == null || newText.trim().isEmpty()) {
                    loadTasksForCurrentTab();
                } else {
                    observeTaskList(viewModel.searchTasks(newText.trim()));
                }
                return true;
            }
        });
    }

    // ── Filter chips ──────────────────────────────────────────────────────────

    private void setupFilterChips() {
        // Category chips
        int[]    catChipIds = {R.id.chip_work, R.id.chip_personal, R.id.chip_study};
        String[] cats       = {"Work", "Personal", "Study"};

        for (int i = 0; i < catChipIds.length; i++) {
            final String cat = cats[i];
            Chip chip = findViewById(catChipIds[i]);
            chip.setOnCheckedChangeListener((btn, checked) -> {
                currentCategory = checked ? cat : null;
                applyFilter();
            });
        }

        // Priority chips
        int[] priChipIds = {R.id.chip_high, R.id.chip_medium, R.id.chip_low};
        int[] pris       = {2, 1, 0};
        for (int i = 0; i < priChipIds.length; i++) {
            final int pri = pris[i];
            Chip chip = findViewById(priChipIds[i]);
            chip.setOnCheckedChangeListener((btn, checked) -> {
                currentPriority = checked ? pri : -1;
                applyFilter();
            });
        }
    }

    private void applyFilter() {
        if (currentCategory != null) {
            observeTaskList(viewModel.getByCategory(currentCategory));
        } else if (currentPriority >= 0) {
            observeTaskList(viewModel.getByPriority(currentPriority));
        } else {
            loadTasksForCurrentTab();
        }
    }

    private void resetChips() {
        for (int i = 0; i < chipGroupFilter.getChildCount(); i++) {
            View child = chipGroupFilter.getChildAt(i);
            if (child instanceof Chip) ((Chip) child).setChecked(false);
        }
    }

    // ── Delete with undo ──────────────────────────────────────────────────────

    private void deleteTaskWithUndo(Task task) {
        viewModel.delete(task);
        NotificationHelper.cancelReminder(this, task.getId());
        Snackbar.make(recyclerView, R.string.task_deleted, Snackbar.LENGTH_LONG)
                .setAction(R.string.action_undo, v -> viewModel.insert(task))
                .show();
    }

    // ── Cleanup ───────────────────────────────────────────────────────────────

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Detach the active LiveData observer to prevent leaks
        if (activeLiveData != null) {
            activeLiveData.removeObserver(taskListObserver);
        }
    }
}
