package com.example.qlcv.Calendar;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.qlcv.Models.DatabaseHelper;
import com.example.qlcv.R;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;

public class CalendarAdapter extends RecyclerView.Adapter<CalendarViewHolder>
{
    private final ArrayList<String> daysOfMonth;
    private Context ctxActivity;
    private contextHasTask hastask;
    private final OnItemListener onItemListener;
    private final LocalDate baseDate;
    private int selectedPosition = -1;
    private final boolean isWeekMode;

    public CalendarAdapter(Context ctx, ArrayList<String> daysOfMonth,
                           OnItemListener onItemListener,
                           contextHasTask hasTaskCallback,
                           LocalDate baseDate,
                           boolean isWeekMode)
    {
        this.ctxActivity = ctx;
        this.daysOfMonth = daysOfMonth;
        this.onItemListener = onItemListener;
        this.hastask = hasTaskCallback;
        this.baseDate = baseDate;
        this.isWeekMode = isWeekMode;
    }

    @NonNull
    @Override
    public CalendarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.calendar_cell, parent, false);
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();

        // Tính chiều cao dựa trên mode
        if (isWeekMode) {
            layoutParams.height = parent.getHeight(); // Week: 1 hàng chiếm full
        } else {
            layoutParams.height = (int) (parent.getHeight() * 0.16666666); // Month: 6 hàng
        }

        return new CalendarViewHolder(view, onItemListener, hastask);
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }

    @Override
    public void onBindViewHolder(@NonNull CalendarViewHolder holder, int position) {
        String dayText = daysOfMonth.get(position);
        holder.dayOfMonth.setText(dayText);

        Context ctx = holder.itemView.getContext();

        // Reset về mặc định
        holder.dayOfMonth.setBackground(null);
        holder.dayOfMonth.setTextColor(ContextCompat.getColor(ctx, R.color.black));

        // Ẩn indicator mặc định
        if (holder.taskIndicator != null) {
            holder.taskIndicator.setVisibility(View.GONE);
        }

        // Chỉ xử lý khi có số ngày
        if (!dayText.equals("")) {
            LocalDate cellDate = returndaycell(position);

            if (cellDate != null) {
                // 1. Highlight ngày hôm nay (màu xanh)
                if (cellDate.equals(LocalDate.now())) {
                    holder.dayOfMonth.setTextColor(
                            ContextCompat.getColor(ctx, R.color.blue_light)
                    );
                }

                // 2. Highlight ngày được chọn (background tròn)
                if (position == selectedPosition) {
                    holder.dayOfMonth.setBackground(
                            ContextCompat.getDrawable(ctx, R.drawable.day_selected_bg)
                    );
                }

                // 3. Kiểm tra và hiển thị indicator nếu có task chưa hoàn thành
                if (hastask != null && hastask.checkTask(cellDate)) {
                    if (holder.taskIndicator != null) {
                        holder.taskIndicator.setVisibility(View.VISIBLE);
                    }
                }
            }
        }
    }

    private LocalDate returndaycell(int position) {
        try {
            String dayText = daysOfMonth.get(position);

            // Nếu là ô trống, return null
            if (dayText.equals("")) {
                return null;
            }

            if (isWeekMode) {
                LocalDate startOfWeek = baseDate.with(java.time.DayOfWeek.MONDAY);
                // Position 0-6 tương ứng với Thứ 2 - Chủ nhật
                return startOfWeek.plusDays(position);

            } else {
                int day = Integer.parseInt(dayText);
                YearMonth currentMonth = YearMonth.from(baseDate);


                if (day >= 1 && day <= currentMonth.lengthOfMonth()) {
                    return baseDate.withDayOfMonth(day);
                }
            }

        } catch (NumberFormatException | DateTimeException ignored) {
            
        }

        return null;
    }

    @Override
    public int getItemCount()
    {
        return daysOfMonth.size();
    }

    public interface contextHasTask{
        boolean checkTask(LocalDate date);
    }

    public interface OnItemListener
    {
        void onItemClick(int position, String dayText);
    }
}