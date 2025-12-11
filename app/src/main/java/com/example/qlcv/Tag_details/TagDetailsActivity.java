package com.example.qlcv.Tag_details;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.qlcv.Adapter.ShowAdapter;
import com.example.qlcv.Models.DatabaseHelper;
import com.example.qlcv.Models.TagHelper;
import com.example.qlcv.Models.Task;
import com.example.qlcv.R;
import com.example.qlcv.detailstask.EventDetails;
import com.google.android.material.tabs.TabLayout;

import java.time.LocalDate;
import java.util.ArrayList;

public class TagDetailsActivity extends AppCompatActivity {

    // Khai báo views
    private ImageView btnBack;
    private ImageView btnDelete;
    private TextView etTagName;
    private TextView etTagNote;
    private View view_selected_color1;
    private TextView tvEmptyState;

    // TabLayout
    private TabLayout tabLayout;

    // ListViews
    private ListView lv_homnay;
    private ListView lv_quahan;
    private ListView lv_saptoi;

    // LinearLayouts (containers)
    private LinearLayout ll_homnay;
    private LinearLayout ll_quahan;
    private LinearLayout ll_saptoi;

    // Dữ liệu
    private String tagId;
    private String tagName;
    private String tagNotes;
    private String tagColor;

    private DatabaseHelper databaseHelper;
    private TagHelper tagHelper;

    // Adapters
    private ShowAdapter adapterHomnay;
    private ShowAdapter adapterQuahan;
    private ShowAdapter adapterSaptoi;

    // Launcher
    private ActivityResultLauncher<Intent> launcher1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tag_details);

        // Khởi tạo
        initViews();
        tagHelper = new TagHelper(this);
        databaseHelper = new DatabaseHelper(this);

        // Setup launcher trước
        setupActivityLauncher();

        getDataFromIntent();
        setupAdapters();
        setupListeners();
        setupTabLayout();

        // Load dữ liệu ban đầu (tab Hôm nay)
        loadTodayTasks();
    }

    // Ánh xạ views
    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        btnDelete = findViewById(R.id.btn_delete);
        etTagName = findViewById(R.id.et_tag_name);
        etTagNote = findViewById(R.id.et_tag_note);
        view_selected_color1 = findViewById(R.id.view_selected_color1);
        tvEmptyState = findViewById(R.id.tv_empty_state);

        // TabLayout
        tabLayout = findViewById(R.id.tab_layout);

        // ListViews
        lv_homnay = findViewById(R.id.lv_homnay);
        lv_quahan = findViewById(R.id.lv_quahan);
        lv_saptoi = findViewById(R.id.lv_saptoi);

        // LinearLayouts
        ll_homnay = findViewById(R.id.ll_homnay);
        ll_quahan = findViewById(R.id.ll_quahan);
        ll_saptoi = findViewById(R.id.ll_saptoi);
    }

    // Setup Activity Result Launcher
    private void setupActivityLauncher() {
        launcher1 = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        String action = data.getStringExtra("action");

                        if (action != null) {
                            if (action.equals("delete")) {
                                int taskId = data.getIntExtra("ID", -1);
                                if (taskId != -1) {
                                    // Xóa khỏi database
                                    databaseHelper.deleteTask(taskId);

                                    // Reload lại tab hiện tại
                                    reloadCurrentTab();
                                }
                            } else if (action.equals("update")) {
                                // Reload lại dữ liệu từ database
                                reloadCurrentTab();
                            } else if (action.equals("deleteall")) {
                                reloadCurrentTab();
                                Toast.makeText(this, "Delete all Success!", Toast.LENGTH_LONG).show();
                            }
                        }
                    }
                }
        );
    }

    // Setup adapters cho các ListView
    private void setupAdapters() {
        // Adapter cho Hôm nay
        adapterHomnay = new ShowAdapter(this, R.layout.item_lsv, new ArrayList<>());
        lv_homnay.setAdapter(adapterHomnay);

        // Adapter cho Quá hạn
        adapterQuahan = new ShowAdapter(this, R.layout.item_lsv, new ArrayList<>());
        lv_quahan.setAdapter(adapterQuahan);

        // Adapter cho Sắp tới
        adapterSaptoi = new ShowAdapter(this, R.layout.item_lsv, new ArrayList<>());
        lv_saptoi.setAdapter(adapterSaptoi);

        // Xử lý click item - Mở EventDetails
        adapterHomnay.setOnItemClickListener((task, position) -> {
            openTaskDetail(task, position);
        });

        adapterQuahan.setOnItemClickListener((task, position) -> {
            openTaskDetail(task, position);
        });

        adapterSaptoi.setOnItemClickListener((task, position) -> {
            openTaskDetail(task, position);
        });

        // Xử lý checkbox
        adapterHomnay.setOnCheckboxClickListener((task, position, isChecked) -> {
            updateTaskCheckStatus(task, isChecked);
        });

        adapterQuahan.setOnCheckboxClickListener((task, position, isChecked) -> {
            updateTaskCheckStatus(task, isChecked);
        });

        adapterSaptoi.setOnCheckboxClickListener((task, position, isChecked) -> {
            updateTaskCheckStatus(task, isChecked);
        });
    }

    // Lấy dữ liệu từ Intent
    private void getDataFromIntent() {
        Intent intent = getIntent();
        if (intent != null) {
            tagId = intent.getStringExtra("tag_id");
            tagName = intent.getStringExtra("tag_name");
            tagNotes = intent.getStringExtra("tag_notes");
            tagColor = intent.getStringExtra("tag_color");

            // Hiển thị lên view
            if (tagName != null) {
                etTagName.setText(tagName);
            }
            if (tagNotes != null) {
                etTagNote.setText(tagNotes);
            }
            if (tagColor != null) {
                view_selected_color1.setBackgroundTintList(
                        ColorStateList.valueOf(Color.parseColor(tagColor))
                );
            }
        }
    }

    private void setupListeners() {
        // Xử lý nút back
        btnBack.setOnClickListener(v -> finish());

        // Xử lý nút delete
        btnDelete.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(TagDetailsActivity.this);
            builder.setTitle("Xóa thẻ");
            builder.setMessage("Bạn có chắc chắn muốn xóa thẻ này?");
            builder.setPositiveButton("Xóa", (dialog, which) -> {
                tagHelper.deleteTag(tagName);


                Intent resultIntent = new Intent();
                resultIntent.putExtra("action", "tag_deleted");
                setResult(RESULT_OK, resultIntent);

                finish();
                finish();
            });
            builder.setNegativeButton("Hủy", null);
            builder.show();
        });
    }

    // Setup TabLayout để chuyển đổi giữa các tab
    private void setupTabLayout() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: // Hôm nay
                        showTab(ll_homnay);
                        loadTodayTasks();
                        break;
                    case 1: // Quá hạn
                        showTab(ll_quahan);
                        loadTaskDayBefore();
                        break;
                    case 2: // Sắp tới
                        showTab(ll_saptoi);
                        loadFutureTask();
                        break;
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    // Hiển thị tab được chọn, ẩn các tab khác
    private void showTab(LinearLayout selectedLayout) {
        ll_homnay.setVisibility(View.GONE);
        ll_quahan.setVisibility(View.GONE);
        ll_saptoi.setVisibility(View.GONE);

        selectedLayout.setVisibility(View.VISIBLE);
    }

    // Load tasks cho từng tab
    private void loadTodayTasks() {
        if (tagName == null || tagName.isEmpty()) {
            showEmptyState(true);
            return;
        }

        // Lấy tất cả tasks theo tag
        ArrayList<Task> allTasks = databaseHelper.getTasksByTag(tagName);

        // Lọc tasks hôm nay
        ArrayList<Task> todayTasks = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Task task : allTasks) {
            if (task.getDate() != null && task.getDate().equals(today)) {
                todayTasks.add(task);
            }
        }

        if (todayTasks.isEmpty()) {
            showEmptyState(true);
        } else {
            showEmptyState(false);
            adapterHomnay.updateList(todayTasks);
        }
    }

    private void loadTaskDayBefore() {
        if (tagName == null || tagName.isEmpty()) {
            showEmptyState(true);
            return;
        }

        ArrayList<Task> allTasks = databaseHelper.getTasksByTag(tagName);
        ArrayList<Task> tasksqh = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Task task : allTasks) {
            if (task.getDate() != null &&
                    task.getDate().isBefore(today) &&
                    !task.isCheck()) {
                tasksqh.add(task);
            }
        }

        if (tasksqh.isEmpty()) {
            showEmptyState(true);
        } else {
            showEmptyState(false);
            adapterQuahan.updateList(tasksqh);
        }
    }

    private void loadFutureTask() {
        if (tagName == null || tagName.isEmpty()) {
            showEmptyState(true);
            return;
        }

        ArrayList<Task> allTasks = databaseHelper.getTasksByTag(tagName);
        ArrayList<Task> upcomingTasks = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Task task : allTasks) {
            if (task.getDate() != null && task.getDate().isAfter(today)) {
                upcomingTasks.add(task);
            }
        }

        if (upcomingTasks.isEmpty()) {
            showEmptyState(true);
        } else {
            showEmptyState(false);
            adapterSaptoi.updateList(upcomingTasks);
        }
    }

    // Hiển thị/ẩn empty state
    private void showEmptyState(boolean show) {
        if (show) {
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
        }
    }

    // Mở chi tiết task với launcher
    private void openTaskDetail(Task task, int position) {
        Intent intent = new Intent(this, EventDetails.class);
        intent.putExtra("task", task);
        intent.putExtra("position", position);
        launcher1.launch(intent);
    }

    // Cập nhật trạng thái checkbox
    private void updateTaskCheckStatus(Task task, boolean isChecked) {
        int result = databaseHelper.updateTaskCheckStatus(task.getTaskId(), isChecked);
        if (result > 0) {
            task.setCheck(isChecked);
            Toast.makeText(this,
                    isChecked ? "Đã hoàn thành" : "Chưa hoàn thành",
                    Toast.LENGTH_SHORT).show();
            // Reload lại tab hiện tại
            reloadCurrentTab();
        }
    }



    // Reload tab hiện tại
    private void reloadCurrentTab() {
        TabLayout.Tab currentTab = tabLayout.getTabAt(tabLayout.getSelectedTabPosition());
        if (currentTab != null) {
            int p = currentTab.getPosition();
            if (p == 0) {
                loadTodayTasks();
            } else if (p == 1) {
                loadTaskDayBefore();
            } else if (p == 2) {
                loadFutureTask();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload dữ liệu khi quay lại Activity
        reloadCurrentTab();
    }
}