package com.example.qlcv;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.qlcv.Models.DatabaseHelper;
import com.example.qlcv.Models.TagHelper;
import com.example.qlcv.Tag_details.Dialog_PickerActivity;

public class AddTagActivity extends AppCompatActivity {

    private TextView btnBack;
    private TextView btnDone;
    private EditText etTagName;
    private EditText etTagNotes;
    private View viewSelectedColor;
    private View layoutChooseColor;

    private TagHelper tagHelper;
    private String selectedColor = "#FF6B6B"; // Màu mặc định

    // Launcher để nhận kết quả từ DialogPickerActivity
    private ActivityResultLauncher<Intent> colorPickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_tag);

        initViews();
        tagHelper = new TagHelper(this);
        // Khởi tạo launcher trước khi setupListeners
        initColorPickerLauncher();

        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        btnDone = findViewById(R.id.btn_done);
        etTagName = findViewById(R.id.et_tag_name);
        etTagNotes = findViewById(R.id.et_tag_notes);
        viewSelectedColor = findViewById(R.id.view_selected_color);
        layoutChooseColor = findViewById(R.id.layout_choose_color);
    }

    private void initColorPickerLauncher() {
        colorPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            // Lấy màu đã chọn từ DialogPickerActivity
                            String tagColor = data.getStringExtra("tag_color");

                            if (tagColor != null && !tagColor.isEmpty()) {
                                // Cập nhật màu đã chọn
                                selectedColor = tagColor;

                                // Cập nhật view hiển thị màu
                                if (viewSelectedColor != null) {
                                    viewSelectedColor.setBackgroundTintList(
                                            ColorStateList.valueOf(Color.parseColor(selectedColor))
                                    );
                                }
                            }
                        }
                    }
                }
        );
    }

    private void setupListeners() {
        // Nút back
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Nút Xong - lưu tag
        if (btnDone != null) {
            btnDone.setOnClickListener(v -> saveTag());
        }

        // Click vào layout chọn màu -> mở DialogPickerActivity
        if (layoutChooseColor != null) {
            layoutChooseColor.setOnClickListener(v -> {
                Intent intent = new Intent(AddTagActivity.this, Dialog_PickerActivity.class);
                colorPickerLauncher.launch(intent);
            });
        }

        // Màu mặc định
        if (viewSelectedColor != null) {
            viewSelectedColor.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(selectedColor)));
        }
    }


    private void saveTag() {
        String tagName = etTagName.getText().toString().trim();
        String tagNotes = etTagNotes.getText().toString().trim();

        // Validate
        if (TextUtils.isEmpty(tagName)) {
            Toast.makeText(this, "Vui lòng nhập tên thẻ", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lưu vào database
        long result = tagHelper.insertTag(tagName, tagNotes, selectedColor);

        if (result > 0) {
            Toast.makeText(this, "Đã thêm thẻ thành công", Toast.LENGTH_SHORT).show();
            // Trả kết quả về TagActivity
            setResult(RESULT_OK);
            finish();
        }
        else{
            Toast.makeText(this, "Thất bại: "+ result, Toast.LENGTH_SHORT).show();
        }
    }
}