package com.example.qlcv;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlcv.Calendar.CalendarAdapter;
import com.example.qlcv.Models.DatabaseHelper;
import com.example.qlcv.Adapter.ShowAdapter;
import com.example.qlcv.Models.Task;
import com.example.qlcv.detailstask.EventDetails;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;

public class HomeFragment extends Fragment implements CalendarAdapter.OnItemListener, CalendarAdapter.contextHasTask {
    private TextView monthYearText;
    private TextView checkDayText;
    private TextView weekCountText;

    private RecyclerView calendarRecyclerView;
    private LocalDate selectedDate;
    private boolean isWeekMode = false;
    private ImageButton btnAddEvent;
    private ImageView icCalendar;
    private CalendarAdapter calendarAdapter;
    private DatabaseHelper dbHelper;
    private android.widget.Button btnPrevious;
    private android.widget.Button btnNext;
    private ListView lsvTask;
    private ShowAdapter showAdapter;
    private ActivityResultLauncher<Intent> launcher;
    private ArrayList<Task> arrayListTask_display;
    private ActivityResultLauncher<Intent> addEventLauncher;
    private SharedPreferences prefs;
    private LinearLayout slitemlist;
    private ImageView pickcalender;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.homefragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initId(view);

        // Đọc settings từ SharedPreferences
        prefs = requireActivity().getSharedPreferences("TaskManagerPrefs", requireContext().MODE_PRIVATE);
        isWeekMode = prefs.getBoolean("is_week_mode", false);

        selectedDate = LocalDate.now();
        updateCalendarView();

        setUpAddEventLauncher();
        setUpActivityLauncher();

        //
        setupPickCalendarClick();

        addEvent();

        // Hiển thị task của ngày hiện tại khi mở app
        displayday(selectedDate);
        checkDayChanged();



        // Display Iicon Lich
        //setSelectedDate_lich();

    }

    //ICON LICH

    private void setupPickCalendarClick() {
        pickcalender.setOnClickListener(view -> {
            selectedDate = LocalDate.now();
            updateCalendarView();
            displayday(selectedDate);
            checkDayChanged();  // Cập nhật visibility icon
        });
    }

    //  kiểm tra và set visibility
    private void checkDayChanged(){
        if (!selectedDate.equals(LocalDate.now())){
            pickcalender.setVisibility(View.VISIBLE);
        } else {
            pickcalender.setVisibility(View.GONE);
        }
    }

    // ICON LICH END


    // GET TASK BY DATE


    // KHOI TAO
    private void initId(View view) {
        slitemlist = view.findViewById(R.id.slitemlist);
        dbHelper = new DatabaseHelper(requireContext());
        calendarRecyclerView = view.findViewById(R.id.calendarRecyclerView);
        monthYearText = view.findViewById(R.id.monthYearTV);
        checkDayText = view.findViewById(R.id.checkday);
        weekCountText = view.findViewById(R.id.weekcount);
        lsvTask = view.findViewById(R.id.lsvTask);
//        icCalendar = view.findViewById(R.id.ivCalendar);

        btnPrevious = view.findViewById(R.id.btnPrevious);
        btnNext = view.findViewById(R.id.btnNext);
        btnAddEvent = view.findViewById(R.id.btnAddEvent);
        pickcalender = view.findViewById(R.id.pickcalender);


        if (btnPrevious != null) {
            btnPrevious.setOnClickListener(this::previousMonthAction);
        }
        if (btnNext != null) {
            btnNext.setOnClickListener(this::nextMonthAction);
        }

    }



    // SET UP LICH HIEN THI
    private void updateCalendarView() {
        if (isWeekMode) {
            setWeekView();
        } else {
            setMonthView();
        }
    }

    private void setWeekView() {
        monthYearText.setText(weekRangeFromDate(selectedDate));
        ArrayList<String> daysInWeek = daysInWeekArray(selectedDate);

        calendarAdapter = new CalendarAdapter(requireContext(),daysInWeek, this, this, selectedDate, true);
        RecyclerView.LayoutManager layoutManager = new GridLayoutManager(requireContext(), 7);
        calendarRecyclerView.setLayoutManager(layoutManager);
        calendarRecyclerView.setAdapter(calendarAdapter);

        ViewGroup.MarginLayoutParams lp =
                (ViewGroup.MarginLayoutParams) calendarRecyclerView.getLayoutParams();
        lp.height = dpToPx(80);
        lp.topMargin = dpToPx(0);
        calendarRecyclerView.setLayoutParams(lp);
    }

    private void setMonthView() {
        monthYearText.setText(monthYearFromDate(selectedDate));
        ArrayList<String> daysInMonth = daysInMonthArray(selectedDate);

        calendarAdapter = new CalendarAdapter(requireContext(),daysInMonth, this,this,  selectedDate, false);
        RecyclerView.LayoutManager layoutManager = new GridLayoutManager(requireContext(), 7);
        calendarRecyclerView.setLayoutManager(layoutManager);
        calendarRecyclerView.setAdapter(calendarAdapter);

        ViewGroup.MarginLayoutParams lp =
                (ViewGroup.MarginLayoutParams) calendarRecyclerView.getLayoutParams();
        lp.height = dpToPx(286);
        lp.topMargin = 0;
        calendarRecyclerView.setLayoutParams(lp);
    }

    private ArrayList<String> daysInMonthArray(LocalDate date) {
        ArrayList<String> daysInMonthArray = new ArrayList<>();
        YearMonth yearMonth = YearMonth.from(date);
        int daysInMonth = yearMonth.lengthOfMonth();

        LocalDate firstOfMonth = date.withDayOfMonth(1);
        int dayOfWeek = firstOfMonth.getDayOfWeek().getValue();

        for (int i = 1; i <= 42; i++) {
            if (i <= dayOfWeek || i > daysInMonth + dayOfWeek) {
                daysInMonthArray.add("");
            } else {
                daysInMonthArray.add(String.valueOf(i - dayOfWeek));
            }
        }
        return daysInMonthArray;
    }

    private ArrayList<String> daysInWeekArray(LocalDate date) {
        ArrayList<String> daysInWeekArray = new ArrayList<>();
        LocalDate startOfWeek = date.with(DayOfWeek.MONDAY);
        for (int i = 0; i < 7; i++) {
            LocalDate current = startOfWeek.plusDays(i);
            daysInWeekArray.add(String.valueOf(current.getDayOfMonth()));
        }
        return daysInWeekArray;
    }

    private String weekRangeFromDate(LocalDate date) {
        LocalDate start = date.with(DayOfWeek.MONDAY);
        LocalDate end = start.plusDays(6);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM");
        return formatter.format(start) + " - " + formatter.format(end);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (dp * density);
    }

    private String monthYearFromDate(LocalDate date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
        return date.format(formatter);
    }


    // 2 BUTTON

    public void previousMonthAction(View view) {
        selectedDate = isWeekMode ? selectedDate.minusWeeks(1) : selectedDate.minusMonths(1);
        updateCalendarView();
        checkDayChanged();
    }

    public void nextMonthAction(View view) {
        selectedDate = isWeekMode ? selectedDate.plusWeeks(1) : selectedDate.plusMonths(1);
        updateCalendarView();
        checkDayChanged();
    }



    //GET NUMBER OF TASK BY DATE
    //GET NUMBER OF TASK BY DATE
    @Override
    public boolean checkTask(LocalDate date) {
        // Lấy TẤT CẢ task của ngày này (bao gồm cả task lặp lại)
        ArrayList<Task> tasksForDay = dbHelper.getTasksByDate(date);

        // Nếu không có task nào, return false
        if (tasksForDay == null || tasksForDay.isEmpty()) {
            return false;
        }

        // Kiểm tra xem có task nào CHƯA hoàn thành không
        for (Task task : tasksForDay) {
            if (!task.isCheck()) {
                return true;
            }
        }

        // Tất cả task đều đã hoàn thành
        return false;
    }

    @Override
    public void onItemClick(int position, String dayText) {
        if (!dayText.equals("")) {
            int day = Integer.parseInt(dayText);
            LocalDate clickedDate;
            if (isWeekMode) {
                // Week mode: Tính từ thứ 2 đầu tuần
                LocalDate startOfWeek = selectedDate.with(DayOfWeek.MONDAY);
                clickedDate = startOfWeek.plusDays(position);
            } else {
                // Month mode: Dùng withDayOfMonth như cũ
                clickedDate = selectedDate.withDayOfMonth(day);
            }
            // Cập nhật selectedDate
            selectedDate = clickedDate;
            // Highlight ngày được chọn
            calendarAdapter.setSelectedPosition(position);


            // Lấy số ngày chênh lệch
            long days = getDaysDifference();
            // Lấy số tuần
            int week = getWeekNumber();
            if(days == 0){
                checkDayText.setText("   Hôm nay");
            }else if(days < 0){
                checkDayText.setText(Math.abs(days) + " ngày trước");
            }else if(days > 0){
                checkDayText.setText(days + " ngày sau");
            }else{
                checkDayText.setText("Unknown");
            }
            weekCountText.setText("     Tuần  " + week);



            // Hiển thị task của ngày đó
            checkDayChanged();
            displayday(selectedDate);

            // Hiển thị thông báo

        }
    }

//    public void setSelectedDate_lich() {
//        icCalendar.setOnClickListener(view -> {
//            Calendar calendar = Calendar.getInstance();
//            int year = calendar.get(Calendar.YEAR);
//            int month = calendar.get(Calendar.MONTH);
//            int day = calendar.get(Calendar.DAY_OF_MONTH);
//
//            DatePickerDialog datePickerDialog = new DatePickerDialog(
//                    requireContext(),
//                    (DatePicker v, int y, int m, int d) -> {
//                        selectedDate = LocalDate.of(y, m + 1, d);
//                        updateCalendarView();
//
//                        // Hiển thị task của ngày được chọn
//                        displayday(selectedDate);
//
//                        String pickedDayText = String.valueOf(d);
//                        ArrayList<String> days = isWeekMode ? daysInWeekArray(selectedDate) : daysInMonthArray(selectedDate);
//                        int pos = days.indexOf(pickedDayText);
//                        if (pos != -1 && calendarAdapter != null) {
//                            calendarAdapter.setSelectedPosition(pos);
//                        }
//                    },
//                    year, month, day
//            );
//            datePickerDialog.show();
//        });
//    }

    public void addEvent() {
        btnAddEvent.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddEventActivity.class);
            addEventLauncher.launch(intent);
        });
    }

    // Hiển thị danh sách task của một ngày cụ thể


    public void displayday(LocalDate date) {
        // Lấy TẤT CẢ task hiển thị cho ngày này (gốc + lặp lại)
        ArrayList<Task> allTasksForDay = dbHelper.getTasksByDate(date);

        // Cập nhật adapter
        showAdapter = new ShowAdapter(requireContext(), R.layout.item_lsv, allTasksForDay);
        lsvTask.setAdapter(showAdapter);

        // Xử lý CHECKBOX click
        showAdapter.setOnCheckboxClickListener((task, position, isChecked) -> {
            task.setCheck(isChecked);
            dbHelper.updateTaskCheckStatus(task.getTaskId(), isChecked);
            Toast.makeText(requireContext(),
                    task.getTaskTitle() + (isChecked ? " hoàn thành" : " chưa hoàn thành"),
                    Toast.LENGTH_SHORT).show();

            calendarAdapter.notifyDataSetChanged();
        });

        // Xử lý ITEM click - Mở chi tiết
        showAdapter.setOnItemClickListener((task, position) -> {
            Intent details = new Intent(getActivity(), EventDetails.class);
            details.putExtra("task", task);
            details.putExtra("position", position);
            launcher.launch(details);
        });
    }
    // Hàm 1: Tính khoảng cách ngày

    public void setUpAddEventLauncher() {
        addEventLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        // Sau khi thêm task, reload lại task của ngày hiện tại
                        displayday(selectedDate);
                        calendarAdapter.notifyDataSetChanged();
                    }
                }
        );
    }

    public void setUpActivityLauncher() {
        launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        String action = result.getData().getStringExtra("action");

                        if (action != null) {
                            switch (action) {
                                case "delete":
                                    displayday(selectedDate);
                                    updateCalendarView();
                                    break;

                                case "deleteall":
                                    displayday(selectedDate);
                                    updateCalendarView();
                                    break;

                                case "update":
                                    displayday(selectedDate);
                                    updateCalendarView();
                                    break;

                                case "update_all":
                                    displayday(selectedDate);
                                    updateCalendarView();
                                    break;
                            }
                        }
                    }
                }
        );
    }



    private long getDaysDifference() {
        LocalDate today = LocalDate.now();
        return selectedDate.toEpochDay() - today.toEpochDay();
    }

    // Hàm 2: Tính số tuần của ngày selected
    private int getWeekNumber() {
        return selectedDate.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear());
    }


    @Override
    public void onResume() {
        super.onResume();
        // Reload settings mỗi khi quay lại fragment
        if (prefs != null) {
            boolean savedWeekMode = prefs.getBoolean("is_week_mode", false);
            if (savedWeekMode != isWeekMode) {
                isWeekMode = savedWeekMode;
                updateCalendarView();
            }
        }
    }
}


//LocalDate today = LocalDate.now();
//        System.out.println(today); // Output: 2024-11-29
//
///
//int year = today.getYear();           // 2024
//int month = today.getMonthValue();    // 11
//int day = today.getDayOfMonth();      // 29
//String dayOfWeek = today.getDayOfWeek().toString(); // FRIDAY
//
//// Format 
//DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
//String formattedDate = today.format(formatter); // "29/11/2024"
//
//// 4.Calendar
//Calendar calendar = Calendar.getInstance();
//int year2 = calendar.get(Calendar.YEAR);
//int month2 = calendar.get(Calendar.MONTH) + 1; // Chú ý: +1 vì Calendar.MONTH bắt đầu từ 0
//int day2 = calendar.get(Calendar.DAY_OF_MONTH);
//    }