package com.example.qlcv;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.qlcv.Models.DatabaseHelper;
import com.example.qlcv.Models.Task;
import com.example.qlcv.receivers.AlarmReceiver;
import com.google.android.material.textfield.TextInputEditText;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Calendar;

public class AddEvent extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private TextView btnCancel2;
    private TextView btnDone;
    private TextInputEditText etTitle;
    private TextView startTimeText;
    private TextView endTimeText;
    private TextView tvRepeat;
    private TextView tvReminder;
    private TextView tvNotificationMode;
    private TextInputEditText etNotes;

    private LinearLayout llTime;
    private LinearLayout firsthalf;
    private LinearLayout llReminder;

    private LinearLayout selectday;
    private TextView day_selected;

    private LocalDate sl_date = LocalDate.now(); // Mặc định là ngày hiện tại

    // Thêm biến để track dialog
    private AlertDialog currentDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);
        createNotificationChannel();
        dbHelper = new DatabaseHelper(this);
        initViews();

        // Nhận ngày được truyền vào (nếu có)
        Intent intent = getIntent();
        if (intent.hasExtra("selected_date")) {
            sl_date = (LocalDate) intent.getSerializableExtra("selected_date");
        }

        setdefault(); // Set các giá trị mặc định
        chooseDays(); // Gọi hàm chọn ngày
        setDataintoDb();
    }

    private void initViews() {
        selectday = findViewById(R.id.selectday);
        day_selected = findViewById(R.id.date_selected);
        llTime = findViewById(R.id.llTime);
        firsthalf = findViewById(R.id.firsthalf);
        btnCancel2 = findViewById(R.id.btnCancel2);
        etTitle = findViewById(R.id.etTitle);
        startTimeText = findViewById(R.id.Starttime);
        endTimeText = findViewById(R.id.EndTime);
        tvRepeat = findViewById(R.id.tvRepeat);
        tvReminder = findViewById(R.id.tvReminder);
        llReminder = findViewById(R.id.llReminder);
        etNotes = findViewById(R.id.etNotes);
        btnDone = findViewById(R.id.btnAddEvent);

        tvRepeat.setOnClickListener(v -> showRepeatDialog());
        btnCancel2.setOnClickListener(v -> finish());
        
        firsthalf.setOnClickListener(v -> showCustomTimePickerDialogStart());
        llTime.setOnClickListener(v -> showCustomTimePickerDialogEnd());
        
        llReminder.setOnClickListener(v -> showReminderDialog());
    }


    public void setdefault() {
        // 1. Set ngày mặc định (đã có trong sl_date)
        day_selected.setText(formatDate(sl_date));

        // 2. Lấy giờ hiện tại
        LocalTime now = LocalTime.now();
        int currentHour = now.getHour();
        int currentMinute = now.getMinute();

        // 3. Set giờ bắt đầu = giờ hiện tại
        String startTime = String.format("%02d:%02d", currentHour, currentMinute);
        startTimeText.setText(startTime);

        // 4. Set giờ kết thúc = giờ hiện tại + 1 giờ
        int endHour = (currentHour + 1) % 24; // Xử lý trường hợp 23h -> 00h
        String endTime = String.format("%02d:%02d", endHour, currentMinute);
        endTimeText.setText(endTime);
        tvRepeat.setText("Không lặp");
        tvReminder.setText("5 phút trước khi bắt đầu");
    }


     //Cho phép người dùng chọn ngày

    public void chooseDays() {
        selectday.setOnClickListener(view -> {
            // Kiểm tra Activity còn valid
            if (isFinishing() || isDestroyed()) {
                return;
            }
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            try {
                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        AddEvent.this,
                        (DatePicker v, int y, int m, int d) -> {
                            // Tạo LocalDate từ ngày được chọn
                            LocalDate selectedDate = LocalDate.of(y, m + 1, d);

                            // Chặn chọn ngày quá khứ
                            if (selectedDate.isBefore(LocalDate.now())) {
                                Toast.makeText(this, "Không thể chọn ngày trong quá khứ", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            // Lưu ngày đã chọn
                            sl_date = selectedDate;

                            // Hiển thị ngày đã chọn
                            day_selected.setText(formatDate(sl_date));
                        },
                        year, month, day
                );

                // Không cho chọn ngày quá khứ
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());

                // Kiểm tra lại trước khi show
                if (!isFinishing() && !isDestroyed()) {
                    datePickerDialog.show();
                }

            } catch (Exception e) {
                Log.e("AddEvent", "Error showing DatePicker: " + e.getMessage());
            }
        });
    }


    private String formatDate(LocalDate date) {
        String[] months = {"thg 1", "thg 2", "thg 3", "thg 4", "thg 5", "thg 6",
                "thg 7", "thg 8", "thg 9", "thg 10", "thg 11", "thg 12"};
        return date.getDayOfMonth() + " " + months[date.getMonthValue() - 1] + ", " + date.getYear();
    }

    private void showCustomTimePickerDialogStart() {
        // Kiểm tra Activity còn valid
        if (isFinishing() || isDestroyed()) {
            Log.w("AddEvent", "Cannot show dialog - Activity not valid");
            return;
        }

        try {
            // Dismiss dialog cũ nếu có
            dismissCurrentDialog();

            AlertDialog.Builder builder = new AlertDialog.Builder(AddEvent.this);
            View dialogView = LayoutInflater.from(AddEvent.this)
                    .inflate(R.layout.dialog_time_picker, null);

            TimePicker timePicker = dialogView.findViewById(R.id.timePicker);
            timePicker.setIs24HourView(true);

            // Set giá trị hiện tại của startTimeText
            String currentTime = startTimeText.getText().toString();
            if (!currentTime.equals("Time")) {
                String[] parts = currentTime.split(":");
                timePicker.setHour(Integer.parseInt(parts[0]));
                timePicker.setMinute(Integer.parseInt(parts[1]));
            }

            builder.setView(dialogView)
                    .setPositiveButton("Xác nhận", (dialog, which) -> {
                        int hour = timePicker.getHour();
                        int minute = timePicker.getMinute();
                        String time = String.format("%02d:%02d", hour, minute);
                        startTimeText.setText(time);
                    })
                    .setNegativeButton("Hủy", null);

            // Lưu reference và show
            currentDialog = builder.create();

            // Kiểm tra lần cuối trước khi show
            if (!isFinishing() && !isDestroyed()) {
                currentDialog.show();
            }
        } catch (Exception e) {
            Log.e("AddEvent", "Error showing start time dialog: " + e.getMessage(), e);
            Toast.makeText(this, "Không thể mở dialog", Toast.LENGTH_SHORT).show();
        }
    }

    private void showCustomTimePickerDialogEnd() {
        // Kiểm tra Activity còn valid
        if (isFinishing() || isDestroyed()) {
            Log.w("AddEvent", "Cannot show dialog - Activity not valid");
            return;
        }

        try {
            // Dismiss dialog cũ nếu có
            dismissCurrentDialog();

            AlertDialog.Builder builder = new AlertDialog.Builder(AddEvent.this);
            View dialogView = LayoutInflater.from(AddEvent.this)
                    .inflate(R.layout.dialog_time_picker, null);

            TimePicker timePicker = dialogView.findViewById(R.id.timePicker);
            timePicker.setIs24HourView(true);

            // Set giá trị hiện tại của endTimeText
            String currentTime = endTimeText.getText().toString();
            if (!currentTime.equals("Time")) {
                String[] parts = currentTime.split(":");
                timePicker.setHour(Integer.parseInt(parts[0]));
                timePicker.setMinute(Integer.parseInt(parts[1]));
            }

            builder.setView(dialogView)
                    .setPositiveButton("Xác nhận", (dialog, which) -> {
                        int hour = timePicker.getHour();
                        int minute = timePicker.getMinute();
                        String time = String.format("%02d:%02d", hour, minute);
                        endTimeText.setText(time);
                    })
                    .setNegativeButton("Hủy", null);

            // Lưu reference và show
            currentDialog = builder.create();

            // Kiểm tra lần cuối trước khi show
            if (!isFinishing() && !isDestroyed()) {
                currentDialog.show();
            }
        } catch (Exception e) {
            Log.e("AddEvent", "Error showing end time dialog: " + e.getMessage(), e);
            Toast.makeText(this, "Không thể mở dialog", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRepeatDialog() {
        // Kiểm tra Activity còn valid
        if (isFinishing() || isDestroyed()) {
            return;
        }

        try {
            dismissCurrentDialog();

            String[] options = {"Không lặp", "Hằng ngày", "Theo tuần", "Theo tháng"};

            AlertDialog.Builder builder = new AlertDialog.Builder(AddEvent.this);
            builder.setTitle("Chọn kiểu lặp")
                    .setItems(options, (dialog, which) -> tvRepeat.setText(options[which]));

            currentDialog = builder.create();

            if (!isFinishing() && !isDestroyed()) {
                currentDialog.show();
            }
        } catch (Exception e) {
            Log.e("AddEvent", "Error showing repeat dialog: " + e.getMessage());
        }
    }
    
    private void showReminderDialog() {
        // Kiểm tra Activity còn valid
        if (isFinishing() || isDestroyed()) {
            return;
        }

        try {
            dismissCurrentDialog();

            String[] options = {"Không nhắc nhở", "5 phút trước khi bắt đầu", "10 phút trước khi bắt đầu", "15 phút trước khi bắt đầu", "30 phút trước khi bắt đầu", "1 tiếng trước khi bắt đầu", "1 ngày trước khi bắt đầu"};

            AlertDialog.Builder builder = new AlertDialog.Builder(AddEvent.this);
            builder.setTitle("Chọn nhắc nhở")
                    .setItems(options, (dialog, which) -> tvReminder.setText(options[which]));

            currentDialog = builder.create();

            if (!isFinishing() && !isDestroyed()) {
                currentDialog.show();
            }
        } catch (Exception e) {
            Log.e("AddEvent", "Error showing reminder dialog: " + e.getMessage());
        }
    }

    // Helper method để dismiss dialog an toàn
    private void dismissCurrentDialog() {
        try {
            if (currentDialog != null && currentDialog.isShowing()) {
                currentDialog.dismiss();
                currentDialog = null;
            }
        } catch (Exception e) {
            Log.e("AddEvent", "Error dismissing dialog: " + e.getMessage());
        }
    }
    
    private void scheduleNotification(String taskTitle, long taskId, LocalDate date, String startTimeStr) {
        // 1. Calculate the exact time for the alarm
        Calendar alarmTime = Calendar.getInstance();
        String[] timeParts = startTimeStr.split(":");
        int hour = Integer.parseInt(timeParts[0]);
        int minute = Integer.parseInt(timeParts[1]);
        
        alarmTime.set(Calendar.YEAR, date.getYear());
        alarmTime.set(Calendar.MONTH, date.getMonthValue() - 1); // Month is 0-based
        alarmTime.set(Calendar.DAY_OF_MONTH, date.getDayOfMonth());
        alarmTime.set(Calendar.HOUR_OF_DAY, hour);
        alarmTime.set(Calendar.MINUTE, minute);
        alarmTime.set(Calendar.SECOND, 0);

        // Adjust based on the selected reminder option in tvReminder
        String reminderOption = tvReminder.getText().toString();
        int minutesToSubtract = 0;

        switch (reminderOption) {
            case "5 phút trước khi bắt đầu": minutesToSubtract = 5; break;
            case "10 phút trước khi bắt đầu": minutesToSubtract = 10; break;
            case "15 phút trước khi bắt đầu": minutesToSubtract = 15; break;
            case "30 phút trước khi bắt đầu": minutesToSubtract = 30; break;
            case "1 tiếng trước khi bắt đầu": minutesToSubtract = 60; break;
            case "1 ngày trước khi bắt đầu": minutesToSubtract = 1440; break;
            case "Không nhắc nhở": return; // Don't schedule anything
            default: 
                 // Fallback
                 return; 
        }
        
        if (minutesToSubtract == 0 && !reminderOption.equals("Không nhắc nhở")) {
            // Fallback for cases where text doesn't match or default value is different
             return;
        }

        // Subtract the reminder offset
        alarmTime.add(Calendar.MINUTE, -minutesToSubtract);

        // Check if the time is in the past
        if (alarmTime.getTimeInMillis() <= System.currentTimeMillis()) {
            return;
        }

        // 2. Create the Alarm Logic
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("taskTitle", taskTitle);
        intent.putExtra("taskId", (int)taskId);

        // Use a unique ID (taskId) so we can cancel/update it later if needed
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                (int)taskId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // 3. Check Permission and Set Exact Alarm
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {

                Log.w("AddEvent", "Exact alarm permission not granted");
                 try {
                     alarmManager.setAndAllowWhileIdle(
                         AlarmManager.RTC_WAKEUP,
                         alarmTime.getTimeInMillis(),
                         pendingIntent
                     );
                 } catch (SecurityException e) {
                     Log.e("AddEvent", "SecurityException when setting exact alarm", e);
                 }
                return;
            }
        }

        // 4. Set the Exact Alarm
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
        // This must be called in onCreate of your Application or MainActivity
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

    public void setDataintoDb() {
        btnDone.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String startTime = startTimeText.getText().toString().trim();
            String endTime = endTimeText.getText().toString().trim();
            String repeat = tvRepeat.getText().toString().trim();
            String reminder = tvReminder.getText().toString();
            String notes = etNotes.getText().toString().trim();

            // Validate
            if (title.isEmpty()) {
                etTitle.setError("Vui lòng nhập tiêu đề");
                return;
            }

            if (startTime.isEmpty() || startTime.equals("Time")) {
                Toast.makeText(this, "Vui lòng chọn giờ bắt đầu", Toast.LENGTH_SHORT).show();
                return;
            }

            if (endTime.isEmpty() || endTime.equals("Time")) {
                Toast.makeText(this, "Vui lòng chọn giờ kết thúc", Toast.LENGTH_SHORT).show();
                return;
            }

            
            // Retrieve the reminder text from your TextView
            String reminderText = tvReminder.getText().toString();

            // Pass 'false' for isCompleted and the reminder string
            Task task1 = new Task("Unk", startTime, endTime, title, notes, "Alert", repeat, sl_date, false, reminderText);
            

            // Insert vào database
            long result = dbHelper.insertTask(task1);

            if (result != -1) {
                scheduleNotification(title, result, sl_date, startTime);
                Toast.makeText(AddEvent.this, "Thêm sự kiện thành công!", Toast.LENGTH_SHORT).show();
                Log.d("add_event", "Insert successful - ID: " + result);
                Log.d("add_event", "Recurring mode: " + repeat); // Debug

                Intent resultIntent = new Intent();
                setResult(Activity.RESULT_OK, resultIntent);
                finish();
            } else {
                Toast.makeText(AddEvent.this, "Lỗi khi thêm sự kiện", Toast.LENGTH_SHORT).show();
                Log.e("add_event", "Insert failed");
            }
        });
    }
    // Cleanup khi Activity destroy
    @Override
    protected void onDestroy() {
        super.onDestroy();
        dismissCurrentDialog();
    }

    // Dismiss dialog khi Activity bị pause (user nhấn Home hoặc chuyển app)
    @Override
    protected void onPause() {
        super.onPause();
        dismissCurrentDialog();
    }
}