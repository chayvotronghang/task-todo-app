package com.example.qlcv.Calendar;


import android.view.View;
import android.widget.TextView;
import com.example.qlcv.R;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.time.LocalDate;

public class CalendarViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener
{
    public final TextView dayOfMonth;
    private final CalendarAdapter.OnItemListener onItemListener;
    private final CalendarAdapter.contextHasTask hastask;

    public final View taskIndicator;
    public CalendarViewHolder(@NonNull View itemView, CalendarAdapter.OnItemListener onItemListener, CalendarAdapter.contextHasTask hastask)
    {
        super(itemView);
        dayOfMonth = itemView.findViewById(R.id.cellDayText);
        this.onItemListener = onItemListener;
        taskIndicator = itemView.findViewById(R.id.taskIndicator);
        this.hastask = hastask;
        itemView.setOnClickListener(this);
    }

    @Override
    public void onClick(View view)
    {
        onItemListener.onItemClick(getAdapterPosition(), (String) dayOfMonth.getText());
        if (hastask != null) {
            hastask.checkTask(LocalDate.now());
        }

    }
}