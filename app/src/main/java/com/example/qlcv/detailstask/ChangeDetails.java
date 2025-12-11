package com.example.qlcv.detailstask;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.qlcv.Models.DatabaseHelper;
import com.example.qlcv.Models.TagHelper;
import com.example.qlcv.Models.Tag_Item;
import com.example.qlcv.Models.Task;
import com.example.qlcv.R;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.os.Build;
import com.example.qlcv.receivers.AlarmReceiver;

public class ChangeDetails extends AppCompatActivity {

    // Header
    private TextView btnCancel;
    private TextView btnDone;

    private LinearLayout lltagname;
    private TextView tvtagname;
    private String selectedTagName = "";
    private TagHelper tagHelper;

    // Input fields
    private EditText etTitle;
    private EditText etNote;

    // Layouts clickable
    private LinearLayout layoutCreateDate;
    private LinearLayout layoutStartTime;
    private LinearLayout layoutEndTime;
    private LinearLayout layoutRepeat;
    private LinearLayout layoutReminder;
    private LinearLayout layoutNotificationMode;

    // TextViews hiển thị thông tin
    private TextView tvCreateDate;
    private TextView tvStartTime;
    private TextView tvEndTime;
    private TextView tvRepeat;
    private TextView tvReminder;
    private TextView tvNotificationMode;

    // Database helper
    private DatabaseHelper dbHelper;

    // Task hiện tại
    private Task currentTask;
    private int position;

    // Calendar để lưu thời gian
    private Calendar selectedDate;
    private Calendar startTime;
    private Calendar endTime;
    private TextView changeAll;

    // Date format
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd 'thg' MM, yyyy", new Locale("vi"));
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", new Locale("vi"));
    private final DateTimeFormatter localDateFormatter = DateTimeFormatter.ofPattern("dd 'thg' MM, yyyy", new Locale("vi"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.changedetails);
        createNotificationChannel();

        dbHelper = new DatabaseHelper(this);

        selectedDate = Calendar.getInstance();
        startTime = Calendar.getInstance();
        endTime = Calendar.getInstance();

        initViews();
        receiveTaskData();
        displayTaskData();
        setupListeners();
    }

    private void initViews() {
        lltagname = findViewById(R.id.lltagname);
        tvtagname = findViewById(R.id.tvtagname);
        tagHelper = new TagHelper(this);
        btnCancel = findViewById(R.id.btnCancel);
        btnDone = findViewById(R.id.btnDone);
        changeAll = findViewById(R.id.changeAll);

        etTitle = findViewById(R.id.etTitle);
        etNote = findViewById(R.id.etNote);

        layoutCreateDate = findViewById(R.id.layoutCreateDate);
        layoutStartTime = findViewById(R.id.layoutStartTime);
        layoutEndTime = findViewById(R.id.layoutEndTime);
        layoutRepeat = findViewById(R.id.layoutRepeat);
        layoutReminder = findViewById(R.id.layoutReminder);
        layoutNotificationMode = findViewById(R.id.layoutNotificationMode);

        tvCreateDate = findViewById(R.id.tvCreateDate);
        tvStartTime = findViewById(R.id.tvStartTime);
        tvEndTime = findViewById(R.id.tvEndTime);
        tvRepeat = findViewById(R.id.tvRepeat);
        tvReminder = findViewById(R.id.tvReminder);
        tvNotificationMode = findViewById(R.id.tvNotificationMode);
    }

    private void scheduleNotification(String taskTitle, int taskId) {
        Calendar alarmTime = (Calendar) startTime.clone();

        alarmTime.set(Calendar.YEAR, selectedDate.get(Calendar.YEAR));
        alarmTime.set(Calendar.MONTH, selectedDate.get(Calendar.MONTH));
        alarmTime.set(Calendar.DAY_OF_MONTH, selectedDate.get(Calendar.DAY_OF_MONTH));
        alarmTime.set(Calendar.SECOND, 0);

        String reminderOption = tvReminder.getText().toString();
        int minutesToSubtract = 0;

        switch (reminderOption) {
            case "5 phút trước khi bắt đầu":
                minutesToSubtract = 5;
                break;
            case "10 phút trước khi bắt đầu":
                minutesToSubtract = 10;
                break;
            case "15 phút trước khi bắt đầu":
                minutesToSubtract = 15;
                break;
            case "30 phút trước khi bắt đầu":
                minutesToSubtract = 30;
                break;
            case "1 tiếng trước khi bắt đầu":
                minutesToSubtract = 60;
                break;
            case "1 ngày trước khi bắt đầu":
                minutesToSubtract = 1440;
                break;
            case "Không nhắc nhở":
                return;
            default:
                return;
        }

        alarmTime.add(Calendar.MINUTE, -minutesToSubtract);

        if (alarmTime.getTimeInMillis() <= System.currentTimeMillis()) {
            return;
        }

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("taskTitle", taskTitle);
        intent.putExtra("taskId", taskId);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                taskId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                try {
                    alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            alarmTime.getTimeInMillis(),
                            pendingIntent
                    );
                } catch (SecurityException e) {
                    // Ignore
                }
                return;
            }
        }

        try {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    alarmTime.getTimeInMillis(),
                    pendingIntent
            );
        } catch (SecurityException e) {
            e.printStackTrace();
            Toast.makeText(this, "Không thể đặt báo thức do thiếu quyền", Toast.LENGTH_SHORT).show();
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "TaskReminders";
            String description = "Channel for task reminders";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel("task_channel_id", name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void receiveTaskData() {
        Intent intent = getIntent();
        if (intent != null) {
            currentTask = (Task) intent.getSerializableExtra("task");
            position = intent.getIntExtra("position", -1);
        }
    }

    private void displayTaskData() {
        if (currentTask != null) {
            etTitle.setText(currentTask.getTaskTitle());
            etNote.setText(currentTask.getTaskNote());

            if (currentTask.getDate() != null) {
                LocalDate date = currentTask.getDate();
                String dateString = date.format(localDateFormatter);
                tvCreateDate.setText(dateString);
                selectedDate.set(date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth());
            }

            if (currentTask.getTaskStart() != null) {
                tvStartTime.setText(currentTask.getTaskStart());
                try {
                    startTime.setTime(timeFormat.parse(currentTask.getTaskStart()));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            if (currentTask.getTaskEnd() != null) {
                tvEndTime.setText(currentTask.getTaskEnd());
                try {
                    endTime.setTime(timeFormat.parse(currentTask.getTaskEnd()));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            tvNotificationMode.setText(currentTask.getTypeNotification());

            String recurringDays = currentTask.getRecurringDays();
            if (recurringDays != null && !recurringDays.isEmpty()) {
                tvRepeat.setText(recurringDays);
            } else {
                tvRepeat.setText("Không lặp lại");
            }

            tvtagname.setText("Chưa chọn");
            selectedTagName = "";

            if (currentTask.getTag() != null && !currentTask.getTag().isEmpty()) {
                tvtagname.setText(currentTask.getTag());
                selectedTagName = currentTask.getTag();
            }

            String rcrd = currentTask.getRecurringDays();
            if (rcrd != null && !rcrd.isEmpty() && !rcrd.equals("Không lặp")) {
                changeAll.setVisibility(View.VISIBLE);
            } else {
                changeAll.setVisibility(View.GONE);
            }
        }
    }

    private void setupListeners() {
        btnCancel.setOnClickListener(v -> finish());

        btnDone.setOnClickListener(v -> saveChanges());

        layoutCreateDate.setOnClickListener(v -> showDatePicker());

        layoutStartTime.setOnClickListener(v -> showStartTimePicker());

        layoutEndTime.setOnClickListener(v -> showEndTimePicker());

        layoutRepeat.setOnClickListener(v -> {
            String[] options = {"Không lặp", "Hằng ngày", "Theo tuần", "Theo tháng"};
            AlertDialog.Builder builder = new AlertDialog.Builder(ChangeDetails.this);
            builder.setTitle("Chọn kiểu lặp")
                    .setItems(options, (dialog, which) -> tvRepeat.setText(options[which]));
            builder.create().show();
        });

        changeAll.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(ChangeDetails.this);
            builder.setTitle("Sửa đổi tất cả sự kiện")
                    .setMessage("Bạn có chắc chắn muốn sửa đổi tất cả các sự kiện lặp lại?");
            builder.setPositiveButton("Đồng ý", (dialog, which) -> saveAllChanges());
            builder.setNegativeButton("Hủy", null);
            builder.create().show();
        });

        layoutReminder.setOnClickListener(v -> {
            String[] options = {"Không nhắc nhở", "5 phút trước khi bắt đầu",
                    "10 phút trước khi bắt đầu", "15 phút trước khi bắt đầu",
                    "30 phút trước khi bắt đầu", "1 tiếng trước khi bắt đầu",
                    "1 ngày trước khi bắt đầu"};
            AlertDialog.Builder builder = new AlertDialog.Builder(ChangeDetails.this);
            builder.setTitle("Chọn nhắc nhở")
                    .setItems(options, (dialog, which) -> tvReminder.setText(options[which]));
            builder.create().show();
        });

        lltagname.setOnClickListener(v -> {
            ArrayList<Tag_Item> tagList = tagHelper.getAllTags();

            if (tagList.isEmpty()) {
                Toast.makeText(this, "Chưa có tag nào. Vui lòng tạo tag trước!", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] tagNames = new String[tagList.size() + 1];
            tagNames[0] = "Không chọn tag";

            for (int i = 0; i < tagList.size(); i++) {
                tagNames[i + 1] = tagList.get(i).getTag_name();
            }

            AlertDialog.Builder builder = new AlertDialog.Builder(ChangeDetails.this);
            builder.setTitle("Chọn tag")
                    .setItems(tagNames, (dialog, which) -> {
                        if (which == 0) {
                            selectedTagName = "";
                            tvtagname.setText("Chưa chọn");
                        } else {
                            selectedTagName = tagNames[which];
                            tvtagname.setText(selectedTagName);
                        }
                    });
            builder.show();
        });

        layoutNotificationMode.setOnClickListener(v -> {
            Toast.makeText(this, "Đang phát triển", Toast.LENGTH_SHORT).show();
        });
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(Calendar.YEAR, year);
                    selectedDate.set(Calendar.MONTH, month);
                    selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    tvCreateDate.setText(dateFormat.format(selectedDate.getTime()));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showStartTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    startTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    startTime.set(Calendar.MINUTE, minute);
                    tvStartTime.setText(timeFormat.format(startTime.getTime()));
                },
                startTime.get(Calendar.HOUR_OF_DAY),
                startTime.get(Calendar.MINUTE),
                true
        );
        timePickerDialog.show();
    }

    private void showEndTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    endTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    endTime.set(Calendar.MINUTE, minute);
                    tvEndTime.setText(timeFormat.format(endTime.getTime()));

                    if (endTime.before(startTime)) {
                        Toast.makeText(this, "Thời gian kết thúc phải sau thời gian bắt đầu", Toast.LENGTH_SHORT).show();
                    }
                },
                endTime.get(Calendar.HOUR_OF_DAY),
                endTime.get(Calendar.MINUTE),
                true
        );
        timePickerDialog.show();
    }

    private void saveAllChanges() {
        if (currentTask == null) {
            Toast.makeText(this, "Không có task để lưu", Toast.LENGTH_SHORT).show();
            return;
        }


        Task task = dbHelper.getTaskById(currentTask.getTaskId());
        if (task == null) {
            Toast.makeText(this, "Không tìm thấy task", Toast.LENGTH_SHORT).show();
            return;
        }

        String taskRepeat = task.getRecurringDays();
        if (taskRepeat == null || taskRepeat.isEmpty() || taskRepeat.equals("Không lặp")) {
            saveChanges();
            return;
        }

        String title = etTitle.getText().toString().trim();
        String note = etNote.getText().toString().trim();
        String repeatMode = tvRepeat.getText().toString();

        if (title.isEmpty()) {
            etTitle.setError("Vui lòng nhập tiêu đề");
            etTitle.requestFocus();
            return;
        }

        if (endTime.before(startTime)) {
            Toast.makeText(this, "Thời gian kết thúc phải sau thời gian bắt đầu", Toast.LENGTH_SHORT).show();
            return;
        }

        currentTask.setTaskTitle(title);
        currentTask.setTaskNote(note);

        LocalDate newDate = LocalDate.of(
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH) + 1,
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        currentTask.setDate(newDate);

        currentTask.setTaskStart(timeFormat.format(startTime.getTime()));
        currentTask.setTaskEnd(timeFormat.format(endTime.getTime()));
        currentTask.setRecurringDays(repeatMode);
        currentTask.setTag(selectedTagName.isEmpty() ? null : selectedTagName);

        int updatedCount = dbHelper.updateAllRecurringTasks(task, currentTask);

        if (updatedCount > 0) {
            scheduleNotification(title, currentTask.getTaskId());

            Intent resultIntent = new Intent();
            resultIntent.putExtra("action", "update_all");
            resultIntent.putExtra("task", currentTask);
            resultIntent.putExtra("position", position);
            setResult(RESULT_OK, resultIntent);

            Toast.makeText(this, "Đã cập nhật " + updatedCount + " sự kiện", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Không tìm thấy task để cập nhật", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveChanges() {
        if (currentTask == null) {
            Toast.makeText(this, "Không có task để lưu", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = etTitle.getText().toString().trim();
        String note = etNote.getText().toString().trim();
        String repeatMode = tvRepeat.getText().toString();

        if (title.isEmpty()) {
            etTitle.setError("Vui lòng nhập tiêu đề");
            etTitle.requestFocus();
            return;
        }

        if (endTime.before(startTime)) {
            Toast.makeText(this, "Thời gian kết thúc phải sau thời gian bắt đầu", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tạo task cũ để so sánh
        Task oldTask = dbHelper.getTaskById(currentTask.getTaskId());
        if (oldTask == null) {
            Toast.makeText(this, "Không tìm thấy task", Toast.LENGTH_SHORT).show();
            return;
        }

        // Cập nhật thông tin task mới
        currentTask.setTaskTitle(title);
        currentTask.setTaskNote(note);

        LocalDate newDate = LocalDate.of(
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH) + 1,
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        currentTask.setDate(newDate);

        currentTask.setTaskStart(timeFormat.format(startTime.getTime()));
        currentTask.setTaskEnd(timeFormat.format(endTime.getTime()));
        currentTask.setRecurringDays(repeatMode);
        currentTask.setTag(selectedTagName.isEmpty() ? null : selectedTagName);

        //  xử lý cả trường hợp chuyển đổi giữa lặp/không lặp
        int result = dbHelper.updateTaskWithRepeatChange(oldTask, currentTask);

        if (result > 0) {
            scheduleNotification(title, currentTask.getTaskId());

            Intent resultIntent = new Intent();
            resultIntent.putExtra("action", "update");
            resultIntent.putExtra("task", currentTask);
            resultIntent.putExtra("position", position);
            setResult(RESULT_OK, resultIntent);

            if (result == 1) {
                Toast.makeText(this, "Đã lưu thay đổi", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Đã tạo " + result + " sự kiện lặp lại", Toast.LENGTH_SHORT).show();
            }
            finish();
        } else {
            Toast.makeText(this, "Lưu thất bại", Toast.LENGTH_SHORT).show();
        }
    }
}