package com.example.qlcv.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.qlcv.Models.Tag_Item;
import com.example.qlcv.R;

import java.util.ArrayList;

public class TagAdapter extends ArrayAdapter<Tag_Item> {

    private Context context;
    private int resource;
    private ArrayList<Tag_Item> tagList;
    private OnItemClickListener clickListener;

    // Interface cho click callback
    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public TagAdapter(Context context, int resource, ArrayList<Tag_Item> tagList, OnItemClickListener listener) {
        super(context, resource, tagList);
        this.context = context;
        this.resource = resource;
        this.tagList = tagList;
        this.clickListener = listener;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(resource, parent, false);
        }

        Tag_Item tag = tagList.get(position);

        TextView tvTagName = convertView.findViewById(R.id.tvTagName);
        TextView tvTagNote = convertView.findViewById(R.id.tvTagNote);
        View viewTagColor = convertView.findViewById(R.id.viewTagColor);

        // Set tên
        if (tvTagName != null) {
            tvTagName.setText(tag.getTag_name());
        }

        // Set note
        if (tvTagNote != null) {
            String notes = tag.getTag_notes();
            if (notes != null && !notes.isEmpty()) {
                tvTagNote.setText(notes);
                tvTagNote.setVisibility(View.VISIBLE);
            } else {
                tvTagNote.setVisibility(View.GONE);
            }
        }

        // Set màu
        if (viewTagColor != null && tag.getTag_color() != null) {
            GradientDrawable drawable = (GradientDrawable) viewTagColor.getBackground();
            drawable.setColor(Color.parseColor(tag.getTag_color()));

        }

        // Set click listener cho item
        convertView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onItemClick(position);
            }
        });

        return convertView;
    }
}