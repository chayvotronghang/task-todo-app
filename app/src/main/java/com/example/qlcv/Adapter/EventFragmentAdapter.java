package com.example.qlcv.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import android.widget.Toast;

import com.example.qlcv.Models.EventItem;
import com.example.qlcv.Models.TagHelper;
import com.example.qlcv.Models.Task;
import com.example.qlcv.R;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

public class EventFragmentAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<EventItem> items;
    private DateTimeFormatter dateFormatter;
    private TagHelper tagHelper;

    public EventFragmentAdapter(Context context, ArrayList<EventItem> items) {
        this.context = context;
        this.items = items;
        this.dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", new Locale("vi"));
        this.tagHelper = new TagHelper(context);
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Object getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getViewTypeCount() {
        return 2; // 2 loại: Header và Task
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).getType();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        EventItem item = items.get(position);

        if (item.isHeader()) {
            //  HEADER (Ngày)
            if (convertView == null || !"header".equals(convertView.getTag())) {
                convertView = LayoutInflater.from(context).inflate(R.layout.item_date_header, parent, false);
                convertView.setTag("header");
            }

            TextView tvDateHeader = convertView.findViewById(R.id.tvDateHeader);
            tvDateHeader.setText(item.getDate().format(dateFormatter));

        } else {
            // TASK (Nhiệm vụ)
            if (convertView == null || !"task".equals(convertView.getTag())) {
                convertView = LayoutInflater.from(context).inflate(R.layout.item_sukien, parent, false);
                convertView.setTag("task");
            }

            Task task = item.getTask();

            TextView tvEventTitle = convertView.findViewById(R.id.tvEventTitle);
            TextView tvTimeStart = convertView.findViewById(R.id.tvTimeStart);
            TextView tvTimeEnd = convertView.findViewById(R.id.tvTimeEnd);
            TextView tvTaskTag = convertView.findViewById(R.id.tvTaskTag);

            if(task != null) {
                tvEventTitle.setText(task.getTaskTitle());
                tvTimeStart.setText(task.getTaskStart());
                tvTimeEnd.setText(task.getTaskEnd());

                String tag = task.getTag();
                if (tag != null && !tag.isEmpty()) {
                    tvTaskTag.setText(tag);
                    tvTaskTag.setVisibility(View.VISIBLE);

                    // Set dynamic background color based on database
                    String color = tagHelper.getTagColorByName(tag);
                    int tagColor = Color.GRAY; // Default color
                    
                    if (color != null && !color.isEmpty()) {
                        try {
                            tagColor = Color.parseColor(color);
                        } catch (IllegalArgumentException e) {
                            tagColor = Color.GRAY;
                        }
                    }

                    GradientDrawable drawable = (GradientDrawable) context.getResources().getDrawable(R.drawable.rounded_tag_background).mutate();
                    drawable.setColor(tagColor);
                    tvTaskTag.setBackground(drawable);

                } else {
                    tvTaskTag.setVisibility(View.GONE);
                }

            }
            else {
                Toast.makeText(convertView.getContext(), "Lỗi Không thấy task", Toast.LENGTH_SHORT).show();
                return null;
            }

        }

        return convertView;
    }

    @Override
    public boolean isEnabled(int position) {
        // Header không thể click, chỉ Task mới click được
        return items.get(position).isTask();
    }
}