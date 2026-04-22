package com.taskmanager.ui.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;   // ✅ FIX 1: replaces deprecated Switch
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;       // ✅ FIX 2: for proper Material error display
import com.taskmanager.R;
import com.taskmanager.model.Task;
import com.taskmanager.notification.NotificationHelper;
import com.taskmanager.util.DateUtils;
import com.taskmanager.viewmodel.TaskViewModel;
import java.util.Calendar;

public class AddEditTaskActivity extends AppCompatActivity {

    private TaskViewModel viewModel;

    // Form fields
    private TextInputLayout    tilTitle;                            // ✅ FIX 2: hold layout ref for error
    private TextInputEditText  etTitle, etDescription;
    private Spinner            spinnerPriority, spinnerCategory, spinnerRecurrence;
    private TextView           tvDueDate, tvReminderTime;
    private MaterialSwitch     switchRecurring;                     // ✅ FIX 1: MaterialSwitch
    private MaterialButton     btnSave;
    private View               layoutRecurrence;

    private long selectedDueDate  = 0;
    private long selectedReminder = 0;
    private int  editTaskId       = -1;  // -1 = new task

    // Recurrence constants — avoids magic strings scattered in code
    private static final String RECURRENCE_DAILY  = "daily";       // ✅ FIX 3: named constants
    private static final String RECURRENCE_WEEKLY = "weekly";

    // ─────────────────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        bindViews();
        setupSpinners();
        setupDatePickers();
        setupRecurringToggle();
        setupSaveButton();

        // Edit mode — load existing task
        editTaskId = getIntent().getIntExtra(MainActivity.EXTRA_TASK_ID, -1);
        if (editTaskId != -1) {
            setTitle(R.string.title_edit_task);   // ✅ FIX 4: string resource, not hardcoded
            loadTask(editTaskId);
        } else {
            setTitle(R.string.title_new_task);    // ✅ FIX 4
        }
    }

    // ── View binding ──────────────────────────────────────────────────────────

    private void bindViews() {
        tilTitle         = findViewById(R.id.til_title);            // ✅ FIX 2
        etTitle          = findViewById(R.id.et_title);
        etDescription    = findViewById(R.id.et_description);
        spinnerPriority  = findViewById(R.id.spinner_priority);
        spinnerCategory  = findViewById(R.id.spinner_category);
        spinnerRecurrence= findViewById(R.id.spinner_recurrence);
        tvDueDate        = findViewById(R.id.tv_due_date_value);
        tvReminderTime   = findViewById(R.id.tv_reminder_value);
        switchRecurring  = findViewById(R.id.switch_recurring);
        btnSave          = findViewById(R.id.btn_save);
        layoutRecurrence = findViewById(R.id.layout_recurrence);
    }

    // ── Spinners — load from string-array resources ───────────────────────────

    private void setupSpinners() {
        // ✅ FIX 5: string arrays from resources — no hardcoded strings in Java code
        spinnerPriority.setAdapter(makeAdapter(R.array.priority_options));
        spinnerCategory.setAdapter(makeAdapter(R.array.category_options));
        spinnerRecurrence.setAdapter(makeAdapter(R.array.recurrence_options));
    }

    private ArrayAdapter<CharSequence> makeAdapter(int arrayResId) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, arrayResId, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    // ── Date / Time pickers ───────────────────────────────────────────────────

    private void setupDatePickers() {
        tvDueDate.setOnClickListener(v -> showDatePicker(false));
        tvReminderTime.setOnClickListener(v -> showDatePicker(true));
    }

    private void showDatePicker(boolean isReminder) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this,
                (view, year, month, day) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(year, month, day);
                    if (isReminder) {
                        showTimePicker(chosen);
                    } else {
                        chosen.set(Calendar.HOUR_OF_DAY, 23);
                        chosen.set(Calendar.MINUTE, 59);
                        chosen.set(Calendar.SECOND, 59);
                        selectedDueDate = chosen.getTimeInMillis();
                        tvDueDate.setText(DateUtils.formatDate(selectedDueDate));
                    }
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private void showTimePicker(Calendar date) {
        Calendar now = Calendar.getInstance();
        new TimePickerDialog(this,
                (view, hour, min) -> {
                    date.set(Calendar.HOUR_OF_DAY, hour);
                    date.set(Calendar.MINUTE, min);
                    date.set(Calendar.SECOND, 0);
                    selectedReminder = date.getTimeInMillis();
                    tvReminderTime.setText(DateUtils.formatDateTime(selectedReminder));
                },
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                false)
                .show();
    }

    // ── Recurring toggle ──────────────────────────────────────────────────────

    private void setupRecurringToggle() {
        switchRecurring.setOnCheckedChangeListener((btn, checked) ->
                layoutRecurrence.setVisibility(checked ? View.VISIBLE : View.GONE));
    }

    // ── Save button ───────────────────────────────────────────────────────────

    private void setupSaveButton() {
        btnSave.setOnClickListener(v -> saveTask());
    }

    private void saveTask() {
        String title = etTitle.getText() != null
                ? etTitle.getText().toString().trim() : "";

        if (title.isEmpty()) {
            // ✅ FIX 2: TextInputLayout.setError() shows Material underline + helper text,
            //           replaces EditText.setError() which shows a floating popup balloon
            tilTitle.setError(getString(R.string.error_title_required));
            etTitle.requestFocus();
            return;
        }

        // Clear any previous error once input is valid
        tilTitle.setError(null);

        String  description = etDescription.getText() != null
                ? etDescription.getText().toString().trim() : "";
        int     priority    = spinnerPriority.getSelectedItemPosition();  // 0=Low 1=Med 2=High
        String  category    = (String) spinnerCategory.getSelectedItem();
        boolean recurring   = switchRecurring.isChecked();
        // ✅ FIX 3: named constants instead of magic strings "daily" / "weekly"
        String  recType     = recurring
                ? (spinnerRecurrence.getSelectedItemPosition() == 0
                        ? RECURRENCE_DAILY : RECURRENCE_WEEKLY)
                : null;

        // ✅ FIX 6: use ApplicationContext for notification calls so they are safe
        //           even after the activity finishes (avoids Context leak)
        Context appCtx = getApplicationContext();

        if (editTaskId == -1) {
            Task task = new Task(title, description, selectedDueDate,
                    selectedReminder, priority, category);
            task.setRecurring(recurring);
            task.setRecurrenceType(recType);

            viewModel.insert(task, newId -> {
                task.setId(newId);
                if (selectedReminder > System.currentTimeMillis()) {
                    NotificationHelper.scheduleReminder(appCtx, task);  // ✅ FIX 6
                }
            });
        } else {
            viewModel.getTaskById(editTaskId, existing -> {
                if (existing == null) return;
                existing.setTitle(title);
                existing.setDescription(description);
                existing.setDueDate(selectedDueDate);
                existing.setReminderTime(selectedReminder);
                existing.setPriority(priority);
                existing.setCategory(category);
                existing.setRecurring(recurring);
                existing.setRecurrenceType(recType);
                viewModel.update(existing);

                NotificationHelper.cancelReminder(appCtx, existing.getId());  // ✅ FIX 6
                if (selectedReminder > System.currentTimeMillis()) {
                    NotificationHelper.scheduleReminder(appCtx, existing);     // ✅ FIX 6
                }
            });
        }

        setResult(RESULT_OK);
        finish();
    }

    // ── Load task for editing ─────────────────────────────────────────────────

    private void loadTask(int id) {
        viewModel.getTaskById(id, task -> {
            if (task == null) return;

            // ✅ FIX 7: ContextCompat.getMainExecutor() replaces runOnUiThread()
            //           — the modern, lint-clean way to post work to the main thread
            ContextCompat.getMainExecutor(this).execute(() -> {
                etTitle.setText(task.getTitle());
                etDescription.setText(task.getDescription());
                spinnerPriority.setSelection(task.getPriority());

                // Match category string to spinner position
                String[] cats = getResources().getStringArray(R.array.category_options);
                for (int i = 0; i < cats.length; i++) {
                    if (cats[i].equals(task.getCategory())) {
                        spinnerCategory.setSelection(i);
                        break;
                    }
                }

                selectedDueDate  = task.getDueDate();
                selectedReminder = task.getReminderTime();

                if (selectedDueDate > 0)
                    tvDueDate.setText(DateUtils.formatDate(selectedDueDate));
                if (selectedReminder > 0)
                    tvReminderTime.setText(DateUtils.formatDateTime(selectedReminder));

                switchRecurring.setChecked(task.isRecurring());
                if (task.isRecurring()) {
                    layoutRecurrence.setVisibility(View.VISIBLE);
                    spinnerRecurrence.setSelection(
                            RECURRENCE_WEEKLY.equals(task.getRecurrenceType()) ? 1 : 0);
                }
            });
        });
    }
}

