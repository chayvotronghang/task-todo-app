package com.example.qlcv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.NumberPicker;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;

import com.example.qlcv.Adapter.EventFragmentAdapter;
import com.example.qlcv.Models.DatabaseHelper;
import com.example.qlcv.Models.EventItem;
import com.example.qlcv.Models.Task;
import com.example.qlcv.detailstask.EventDetails;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class EventFragment extends Fragment {

    private ActivityResultLauncher<Intent> launcher1;
    private DatabaseHelper db;
    private TextView tvYear;
    private SearchView searchViewSuKien;
    private ListView lvSukien;
    private EventFragmentAdapter adapter;
    private ImageView btnFilter;

    private LinearLayout emptyStateLayout;

    private ArrayList<EventItem> eventItems;
    private ArrayList<Task> dsSuKienGoc; // Backup để search
    private LocalDate selectedDate; // Keep track of the selected month/year

    // Filter states
    private String selectedTagFilter = "Tất cả"; // Default "All"
    private Boolean selectedStatusFilter = null; // null: All, true: Completed, false: Not Completed

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.eventfragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new DatabaseHelper(requireContext());
        tvYear = view.findViewById(R.id.tvYear);
        searchViewSuKien = view.findViewById(R.id.searchViewCongViec);
        lvSukien = view.findViewById(R.id.lvSukien);
        btnFilter = view.findViewById(R.id.btnFilter);

        emptyStateLayout = view.findViewById(R.id.emptyStateLayout);

        // Initialize selectedDate to current date
        selectedDate = LocalDate.now();
        updateYearText();

        setUpActivityLauncher1();
        loadEvents();
        activeSearchView();
        setupYearClickListener();
        setupFilterButtonListener();
    }

    private void updateYearText() {
        String monthYearText = "Tháng " + selectedDate.getMonthValue() + " - " + selectedDate.getYear();
        tvYear.setText(monthYearText);
    }

    private void setupYearClickListener() {
        tvYear.setOnClickListener(v -> showMonthYearPickerDialog());
    }

    private void setupFilterButtonListener() {
        btnFilter.setOnClickListener(v -> showFilterDialog());
    }

    private void showMonthYearPickerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_month_year_picker, null);
        builder.setView(dialogView);

        final NumberPicker monthPicker = dialogView.findViewById(R.id.npMonth);
        final NumberPicker yearPicker = dialogView.findViewById(R.id.npYear);

        monthPicker.setMinValue(1);
        monthPicker.setMaxValue(12);
        monthPicker.setValue(selectedDate.getMonthValue());

        int currentYear = LocalDate.now().getYear();
        yearPicker.setMinValue(currentYear - 10);
        yearPicker.setMaxValue(currentYear + 10);
        yearPicker.setValue(selectedDate.getYear());

        builder.setTitle("Chọn tháng và năm")
                .setPositiveButton("OK", (dialog, which) -> {
                    int month = monthPicker.getValue();
                    int year = yearPicker.getValue();
                    selectedDate = LocalDate.of(year, month, 1);
                    updateYearText();
                    loadEvents(); // Reload events based on new selection if needed, currently loads all
                    filterEvents();

                })
                .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    private void showFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_filter, null);
        builder.setView(dialogView);

        final Spinner spTags = dialogView.findViewById(R.id.spTags);
        final RadioGroup rgStatus = dialogView.findViewById(R.id.rgStatus);
        final RadioButton rbAll = dialogView.findViewById(R.id.rbAll);
        final RadioButton rbCompleted = dialogView.findViewById(R.id.rbCompleted);
        final RadioButton rbNotCompleted = dialogView.findViewById(R.id.rbNotCompleted);

        // Load Tags
        ArrayList<String> tags = db.getAllTags();
        if (tags == null) tags = new ArrayList<>();
        tags.add(0, "Tất cả"); // Add "All" option at the beginning

        ArrayAdapter<String> adapterTags = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, tags);
        adapterTags.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTags.setAdapter(adapterTags);

        // Set current selection for Tag
        if (selectedTagFilter != null) {
            int position = adapterTags.getPosition(selectedTagFilter);
            if (position >= 0) {
                spTags.setSelection(position);
            }
        }

        // Set current selection for Status
        if (selectedStatusFilter == null) {
            rbAll.setChecked(true);
        } else if (selectedStatusFilter) {
            rbCompleted.setChecked(true);
        } else {
            rbNotCompleted.setChecked(true);
        }

        builder.setTitle("Lọc công việc")
                .setPositiveButton("Áp dụng", (dialog, which) -> {
                    // Update filters
                    selectedTagFilter = spTags.getSelectedItem().toString();

                    int checkedId = rgStatus.getCheckedRadioButtonId();
                    if (checkedId == R.id.rbCompleted) {
                        selectedStatusFilter = true;
                    } else if (checkedId == R.id.rbNotCompleted) {
                        selectedStatusFilter = false;
                    } else {
                        selectedStatusFilter = null;
                    }

                    filterEvents();
                })
                .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    private void filterEvents() {
        if (dsSuKienGoc == null || dsSuKienGoc.isEmpty()) {
            showEmptyState();
            return;
        }

        String searchText = searchViewSuKien.getQuery().toString().toLowerCase();

        ArrayList<Task> filteredTasks = new ArrayList<>();
        for (Task task : dsSuKienGoc) {
             // 1. Filter by Month/Year
            if (task.getDate().getMonthValue() != selectedDate.getMonthValue() ||
                    task.getDate().getYear() != selectedDate.getYear()) {
                continue;
            }

            // 2. Filter by Search Query
            if (!searchText.isEmpty() && !task.getTaskTitle().toLowerCase().contains(searchText)) {
                continue;
            }

            // 3. Filter by Tag
            if (selectedTagFilter != null && !selectedTagFilter.equals("Tất cả")) {
                 if (task.getTag() == null || !task.getTag().equals(selectedTagFilter)) {
                     continue;
                 }
            }

            // 4. Filter by Status
            if (selectedStatusFilter != null) {
                if (task.isCheck() != selectedStatusFilter) {
                    continue;
                }
            }

            filteredTasks.add(task);
        }

        rebuildEventItems(filteredTasks);
    }

    //Load events và nhóm theo ngày
    private void loadEvents() {
        // 1. Lấy tất cả tasks từ database
        dsSuKienGoc = db.getAllTasks();

        if (dsSuKienGoc.isEmpty()) {
            showEmptyState();
            return;
        }

        // Apply all filters
        filterEvents();
    }

    //Hiển thị empty state
    private void showEmptyState() {
        lvSukien.setVisibility(View.GONE);
        emptyStateLayout.setVisibility(View.VISIBLE);
    }

    //Xử lý search
    public void activeSearchView() {
        searchViewSuKien.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterEvents();
                return false;
            }
        });
    }

    //Tạo lại danh sách EventItem từ danh sách tasks
    private void rebuildEventItems(ArrayList<Task> tasks) {
        if (tasks.isEmpty()) {
            showEmptyState();
            return;
        }

        // Sắp xếp
        Collections.sort(tasks, new Comparator<Task>() {
            @Override
            public int compare(Task t1, Task t2) {
                int dateCompare = t1.getDate().compareTo(t2.getDate());
                if (dateCompare != 0) return dateCompare;
                return t1.getTaskStart().compareTo(t2.getTaskStart());
            }
        });

        // Tạo lại EventItems
        eventItems = new ArrayList<>(); // Initialize here to avoid null pointer
        LocalDate currentDate = null;

        for (Task task : tasks) {
            LocalDate taskDate = task.getDate();

            if (currentDate == null || !currentDate.equals(taskDate)) {
                eventItems.add(new EventItem(taskDate));
                currentDate = taskDate;
            }

            eventItems.add(new EventItem(task));
        }

        if (adapter == null) {
            adapter = new EventFragmentAdapter(requireContext(), eventItems);
            lvSukien.setAdapter(adapter);
        } else {
            // Re-create adapter to ensure data update
            adapter = new EventFragmentAdapter(requireContext(), eventItems);
            lvSukien.setAdapter(adapter);
        }

        lvSukien.setVisibility(View.VISIBLE);
        emptyStateLayout.setVisibility(View.GONE);

        // Re-bind click listener
        clickitemlistview();
    }


    //Click vào item trong ListView
    public void clickitemlistview() {
        lvSukien.setOnItemClickListener((parent, view, position, id) -> {
            if (eventItems != null && position < eventItems.size()) {
                EventItem item = eventItems.get(position);

                // Chỉ xử lý khi click vào Task (không phải Header)
                if (item.isTask()) {
                    Task selectedTask = item.getTask();

                    // Tính vị trí thực của task (không tính header)
                    int taskPosition = getTaskPosition(position);

                    Intent intent = new Intent(requireContext(), EventDetails.class);
                    intent.putExtra("task", selectedTask);
                    intent.putExtra("position", taskPosition);
                    launcher1.launch(intent);
                }
            }
        });
    }

    //Lấy vị trí thực của task trong danh sách (không tính header)
    private int getTaskPosition(int listPosition) {
        int taskCount = 0;
        for (int i = 0; i <= listPosition; i++) {
            if (eventItems.get(i).isTask()) {
                if (i == listPosition) {
                    return taskCount;
                }
                taskCount++;
            }
        }
        return -1;
    }

    //Setup launcher để nhận kết quả từ EventDetails
    public void setUpActivityLauncher1() {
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
                                    db.deleteTask(taskId);
                                    // Reload lại dữ liệu
                                    loadEvents();
                                }
                            } else if (action.equals("update")) {
                                // Reload lại dữ liệu từ database
                                loadEvents();
                            }
                            else if(action.equals("deleteall")){
                                loadEvents();
                                Toast.makeText(requireContext(), "Detelete all Success !", Toast.LENGTH_LONG).show();
                            }
                        }
                    }
                }
        );
    }

    //Gọi từ bên ngoài để refresh dữ liệu
    public void refreshData() {
        loadEvents();
    }
}