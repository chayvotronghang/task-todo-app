package com.example.qlcv.detailstask;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.qlcv.Models.DatabaseHelper;
import com.example.qlcv.Models.Task;
import com.example.qlcv.R;

public class EventDetails extends AppCompatActivity {
    private ImageView btnBack;
    private TextView btn;
    private TextView tvTitle;
    private TextView tvDate;
    private TextView end_date;
    private Button btnDelete;
    private Button btnDeleteAll;
    private TextView tvRepeat;
    private TextView tvReminderTime;
    private TextView tvNotes;
    private ActivityResultLauncher<Intent> editLauncher;
    private DatabaseHelper dbhelper;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.into_details);

        dbhelper = new DatabaseHelper(getApplicationContext());

        // Setup launcher để nhận kết quả từ ChangeDetails
        editLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String action = result.getData().getStringExtra("action");

                        if ("update".equals(action) || "update_all".equals(action)) {
                            Task updatedTask = (Task) result.getData().getSerializableExtra("task");
                            int taskPosition = result.getData().getIntExtra("position", -1);


                            if (updatedTask != null) {
                                // Chuyển tiếp kết quả về HomeFragment
                                Intent resultIntent = new Intent();
                                resultIntent.putExtra("action", action);
                                resultIntent.putExtra("task", updatedTask);
                                resultIntent.putExtra("position", taskPosition);

                                setResult(RESULT_OK, resultIntent);
                                finish();
                            }
                        }
                    }
                }
        );

        btnBack = findViewById(R.id.btnBack);
        btn = findViewById(R.id.btnEdit);
        end_date = findViewById(R.id.end_date);
        tvTitle = findViewById(R.id.tvTitle);
        tvDate = findViewById(R.id.date);
        btnDelete = findViewById(R.id.btnDelete);
        tvReminderTime = findViewById(R.id.tvReminderTime);
        tvRepeat = findViewById(R.id.tvRepeat);
        tvNotes = findViewById(R.id.tvNotes);
        btnDeleteAll = findViewById(R.id.btnDeleteAll);

        Task task = (Task) getIntent().getSerializableExtra("task");
        int position = getIntent().getIntExtra("position", -1);

        if (task != null) {
            tvTitle.setText(task.getTaskTitle());
            tvDate.setText(task.getTaskStart());
            tvNotes.setText(task.getTaskNote());
            tvReminderTime.setText(task.getTypeNotification());
            end_date.setText(task.getTaskEnd());

            if (checkdelete(task)) {
                btnDeleteAll.setVisibility(View.VISIBLE);
            } else {
                btnDeleteAll.setVisibility(View.GONE);
            }
        }

        btnBack.setOnClickListener(v -> finish());

        btn.setOnClickListener(v -> {
            Intent editIntent = new Intent(EventDetails.this, ChangeDetails.class);
            editIntent.putExtra("task", task);
            editIntent.putExtra("position", position);
            editLauncher.launch(editIntent);
        });

        btnDelete.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(EventDetails.this);
            builder.setTitle("Xóa sự kiện");
            builder.setMessage("Bạn có chắc chắn muốn xóa sự kiện này?");
            builder.setPositiveButton("Xóa", (dialog, which) -> {
                int result = dbhelper.deleteTask(task.getTaskId());
                if (result > 0) {
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("action", "delete");
                    resultIntent.putExtra("position", position);
                    setResult(RESULT_OK, resultIntent);
                    Toast.makeText(this, "Đã xóa sự kiện", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
            builder.setNegativeButton("Hủy", null);
            builder.show();
        });

        if (checkdelete(task)) {
            btnDeleteAll.setOnClickListener(v -> {
                AlertDialog.Builder builder = new AlertDialog.Builder(EventDetails.this);
                builder.setTitle("Xóa tất cả sự kiện");
                builder.setMessage("Bạn có chắc chắn muốn xóa TẤT CẢ các sự kiện lặp lại?");
                builder.setPositiveButton("Xóa tất cả", (dialog, which) -> {
                    int result = dbhelper.deleteTaskWithCopies(task.getTaskId());
                    if (result > 0) {
                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("action", "deleteall");
                        resultIntent.putExtra("updated_count", result);
                        setResult(RESULT_OK, resultIntent);
                        Toast.makeText(this, "Đã xóa " + result + " sự kiện", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
                builder.setNegativeButton("Hủy", null);
                builder.show();
            });
        }
    }

    private boolean checkdelete(Task task) {
        return task.getRecurringDays() != null
                && !task.getRecurringDays().isEmpty()
                && !task.getRecurringDays().equals("Không lặp");
    }
}
