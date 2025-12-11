package com.example.qlcv.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.qlcv.Models.TagHelper;
import com.example.qlcv.Models.Task;
import com.example.qlcv.R;

import java.util.ArrayList;

public class ShowAdapter extends ArrayAdapter<Task> {

    private Context context;
    private int resource;
    private ArrayList<Task> arrayList;
    private TagHelper tagHelper;

    private OnItemClickListener onItemClickListener;
    private OnCheckboxClickListener onCheckboxClickListener;

    public interface OnItemClickListener {
        void onItemClick(Task task, int position);
    }

    public interface OnCheckboxClickListener {
        void onCheckboxClick(Task task, int position, boolean isChecked);
    }

    public ShowAdapter(Context context, int resource, ArrayList<Task> objects) {
        super(context, resource, objects);
        this.context = context;
        this.resource = resource;
        this.arrayList = objects;
        this.tagHelper = new TagHelper(context);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    public void setOnCheckboxClickListener(OnCheckboxClickListener listener) {
        this.onCheckboxClickListener = listener;
    }

    @Override
    public int getCount() {
        return arrayList.size();
    }

    @Override
    public Task getItem(int position) {
        return arrayList.get(position);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        TaskViewHolder holder;

        if (convertView == null) {
            holder = onCreateViewHolder(parent);
            convertView = holder.itemView;
            convertView.setTag(holder);
        } else {
            holder = (TaskViewHolder) convertView.getTag();
        }

        Task task = arrayList.get(position);
        onBindViewHolder(holder, task, position);

        return convertView;
    }

    private TaskViewHolder onCreateViewHolder(ViewGroup parent) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(resource, parent, false);
        return new TaskViewHolder(view);
    }

    private void onBindViewHolder(TaskViewHolder holder, Task task, int position) {
        holder.tvTitle.setText(task.getTaskTitle());
        holder.tvTime1.setText(task.getTaskStart());
        holder.tvTime2.setText(task.getTaskEnd());
        holder.checkBox.setChecked(task.isCheck());

        // Hiển thị tag với màu
        String tag = task.getTag();
        if (tag != null && !tag.isEmpty() && !tag.equals("Mặc định")) {
            // Kiểm tra tag có tồn tại không
            if (tagHelper.isTagExists(tag)) {
                holder.tvTagName.setVisibility(View.VISIBLE);
                holder.tvTagName.setText(tag);

                // Lấy màu từ database
                String color = tagHelper.getTagColorByName(tag);
                if (color != null && !color.isEmpty()) {
                    try {
                        // Set background
                        holder.tvTagName.getBackground().setTint(Color.parseColor(color));
                    } catch (Exception e) {
                        holder.tvTagName.setBackgroundResource(R.drawable.circle_shape);
                    }
                } else {
                    holder.tvTagName.setBackgroundResource(R.drawable.circle_shape);
                }
            } else {
                holder.tvTagName.setVisibility(View.GONE);
            }
        } else {
            holder.tvTagName.setVisibility(View.GONE);
        }

        holder.checkBox.setOnClickListener(null);
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(task.isCheck());

        holder.checkBox.setOnClickListener(v -> {
            boolean isChecked = ((CheckBox) v).isChecked();
            if (onCheckboxClickListener != null) {
                onCheckboxClickListener.onCheckboxClick(task, position, isChecked);
            }
        });

        holder.slitemlist.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(task, position);
            }
        });
    }

    public static class TaskViewHolder {
        View itemView;
        CheckBox checkBox;
        LinearLayout slitemlist;
        TextView tvTitle;
        TextView tvTime1;
        TextView tvTime2;
        TextView tvTagName;

        public TaskViewHolder(View view) {
            this.itemView = view;
            checkBox = view.findViewById(R.id.checkbox_task);
            slitemlist = view.findViewById(R.id.slitemlist);
            tvTitle = view.findViewById(R.id.tv_title);
            tvTime1 = view.findViewById(R.id.tv_time1);
            tvTime2 = view.findViewById(R.id.tv_time2);
            tvTagName = view.findViewById(R.id.tv_tag_name);
        }
    }

    public void updateList(ArrayList<Task> newList) {
        this.arrayList.clear();
        this.arrayList.addAll(newList);
        notifyDataSetChanged();
    }

}