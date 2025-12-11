package com.example.qlcv;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.qlcv.Adapter.TagAdapter;
import com.example.qlcv.Models.Tag_Item;
import com.example.qlcv.Models.TagHelper;
import com.example.qlcv.Tag_details.TagDetailsActivity;

import java.util.ArrayList;

public class TagActivity extends AppCompatActivity {

    private ListView lvTags;
    private TextView btnBack;
    private TextView btnAdd;
    private View layoutEmptyState;
    private ActivityResultLauncher<Intent> launcher;
    private ActivityResultLauncher<Intent> addTagLauncher;
    private TagAdapter tagAdapter;
    private ArrayList<Tag_Item> tagList;
    private TagHelper tagHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tag_layout);

        initViews();
        tagHelper = new TagHelper(this);

        tagList = new ArrayList<>();

        setupAdapter();

        // Launcher cho TagDetailsActivity
        launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        loadTags();
                        if (result.getData() != null) {
                            String action = result.getData().getStringExtra("action");
                            if ("tag_deleted".equals(action)) {
                                Toast.makeText(this, "Đã xóa thẻ thành công", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                }
        );

        // Launcher cho AddTagActivity
        addTagLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        loadTags();
                    }
                }
        );

        // Load dữ liệu ban đầu
        loadTags();
        setupListeners();
    }

    private void initViews() {
        lvTags = findViewById(R.id.lv_tags);
        btnBack = findViewById(R.id.btn_back);
        btnAdd = findViewById(R.id.btn_add);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
    }

    // Override interface in Adapter
    private void setupAdapter() {
        tagAdapter = new TagAdapter(this, R.layout.tag_item, tagList, new TagAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                Tag_Item selectedTag = tagList.get(position);
                Intent intent = new Intent(TagActivity.this, TagDetailsActivity.class);
                intent.putExtra("tag_id", selectedTag.getTag_id());
                intent.putExtra("tag_name", selectedTag.getTag_name());
                intent.putExtra("tag_notes", selectedTag.getTag_notes());
                intent.putExtra("tag_color", selectedTag.getTag_color());
                launcher.launch(intent);
            }
        });
        lvTags.setAdapter(tagAdapter);
    }

    private void loadTags() {
        ArrayList<Tag_Item> newTags = tagHelper.getAllTags();

        tagList.clear();
        tagList.addAll(newTags);

        // Thông báo adapter cập nhật UI
        tagAdapter.notifyDataSetChanged();

        if (tagList.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            lvTags.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            lvTags.setVisibility(View.VISIBLE);
        }
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(TagActivity.this, AddTagActivity.class);
            addTagLauncher.launch(intent);
        });
    }
}