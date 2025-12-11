package com.example.qlcv;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.qlcv.Email.OTPVerifyActivity;
import com.example.qlcv.Models.DatabaseHelper;
import com.example.qlcv.Models.SyncApiHelper;
import com.google.android.material.textfield.TextInputEditText;

public class SyncEmailActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private Button btnCheck;
    private Button btnCancel;
    private ImageView btnBack;
    private ProgressBar progressBar;
    private TextView tvStatus;

    private DatabaseHelper databaseHelper;
    private SyncApiHelper apiHelper;
    private String inputEmail;
    private boolean emailExists = false;

    private ActivityResultLauncher<Intent> otpLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sync_email);

        initLauncher();

        initViews();
        setupListeners();
    }


    // Khởi tạo
    private void initLauncher() {
        otpLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            String action = data.getStringExtra("action");

                            if ("delete".equals(action)) {
                                // Xóa đồng bộ thành công
                                Intent resultIntent = new Intent();
                                resultIntent.putExtra("action", "delete");
                                setResult(RESULT_OK, resultIntent);

                                Toast.makeText(this, "Đã xóa đồng bộ thành công!", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                // Upload hoặc Download thành công
                                String syncedEmail = data.getStringExtra("synced_email");
                                Intent resultIntent = new Intent();
                                resultIntent.putExtra("synced_email", syncedEmail);
                                setResult(RESULT_OK, resultIntent);

                                Toast.makeText(this, "Đồng bộ thành công với email: " + syncedEmail, Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        }
                    }
                }
        );
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        btnCheck = findViewById(R.id.btnCheck);
        btnCancel = findViewById(R.id.btnCancel);
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);
        tvStatus = findViewById(R.id.tvStatus);

        databaseHelper = new DatabaseHelper(this);
        apiHelper = new SyncApiHelper(this);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());

        btnCheck.setOnClickListener(v -> {
            inputEmail = etEmail.getText().toString().trim();

            if (inputEmail.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập email", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(inputEmail).matches()) {
                Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }

            checkEmailStatus();
        });
    }





    // kiểm tra Email có tồn tại không


    private void checkEmailStatus() {
        showLoading(true);
        tvStatus.setVisibility(View.VISIBLE);
        tvStatus.setText("Đang kiểm tra email...");

        apiHelper.checkEmailExists(inputEmail, new SyncApiHelper.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    showLoading(false);
                    emailExists = true;
                    showSyncConfirmDialog(true);
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    if (error.contains("404") || error.contains("not found")) {
                        emailExists = false;
                        showSyncConfirmDialog(false);
                    } else {
                        tvStatus.setText("Lỗi: " + error);
                        tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                        Toast.makeText(SyncEmailActivity.this,
                                "Lỗi kết nối: " + error,
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }




    // SHow Dialog



    private void showSyncConfirmDialog(boolean hasExistingData) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        if (hasExistingData) {
            builder.setTitle(" Email đã được đồng bộ");
            builder.setMessage("Email " + inputEmail + " đã có dữ liệu trên server.\n\n" +
                    "Bạn muốn:\n" +
                    "• Tải lên: Ghi đè dữ liệu trên server\n" +
                    "• Tải xuống: Thay thế dữ liệu hiện tại\n" +
                    "• Xóa đồng bộ: Xóa dữ liệu trên server");

            builder.setPositiveButton("Tải lên", (dialog, which) -> {
                if (hasLocalData()) {
                    proceedToOTPVerification("upload");
                } else {
                    Toast.makeText(SyncEmailActivity.this,
                            "Không có dữ liệu để đồng bộ lên server",
                            Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNeutralButton("Tải xuống", (dialog, which) -> {
                if (hasLocalData()) {
                    showDownloadWarningDialog();
                } else {
                    proceedToOTPVerification("download");
                }
            });

            builder.setNegativeButton("🗑 Xóa", (dialog, which) -> {
                showDeleteSyncWarningDialog();
            });

        } else {
            builder.setTitle(" Email mới");
            builder.setMessage("Email " + inputEmail + " chưa có dữ liệu trên server.\n\n" +
                    "Bạn có muốn tải dữ liệu hiện tại lên server không?");

            builder.setPositiveButton("Tải lên", (dialog, which) -> {
                if (hasLocalData()) {
                    proceedToOTPVerification("upload");
                } else {
                    Toast.makeText(SyncEmailActivity.this,
                            "Không có dữ liệu để đồng bộ",
                            Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNegativeButton("Hủy", null);
        }

        builder.setCancelable(false);
        builder.show();
    }


    private void showDownloadWarningDialog() {
        new AlertDialog.Builder(this)
                .setTitle(" Cảnh báo")
                .setMessage("Tải xuống dữ liệu từ server sẽ GHI ĐÈ toàn bộ dữ liệu hiện tại trên thiết bị của bạn.\n\n" +
                        "Bạn có chắc chắn muốn tiếp tục?")
                .setPositiveButton("Tiếp tục", (dialog, which) -> {
                    proceedToOTPVerification("download");
                })
                .setNegativeButton("Hủy", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void showDeleteSyncWarningDialog() {
        new AlertDialog.Builder(this)
                .setTitle(" Xóa đồng bộ")
                .setMessage("Bạn sắp xóa:\n\n" +
                        "✓ Dữ liệu trên server của email: " + inputEmail + "\n" +
                        "✓ Liên kết đồng bộ giữa thiết bị và server\n\n" +
                        "Dữ liệu trên thiết bị của bạn vẫn giữ nguyên.\n\n" +
                        "Bạn có chắc chắn muốn xóa?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    proceedToOTPVerification("delete");
                })
                .setNegativeButton("Hủy", null)
                .setIcon(android.R.drawable.ic_menu_delete)
                .show();
    }




    // Kiểm tra xem có dữ liệu không

    private boolean hasLocalData() {
        int taskCount = databaseHelper.getAllTasks().size();
        Log.d("SyncEmailActivity", "Số lượng task trong DB: " + taskCount);
        return taskCount > 0;
    }





    //  hành động chuyển sang màn hình OTP

    private void proceedToOTPVerification(String syncAction) {
        Intent intent = new Intent(SyncEmailActivity.this, OTPVerifyActivity.class);
        intent.putExtra("email", inputEmail);
        intent.putExtra("sync_action", syncAction);
        otpLauncher.launch(intent);
    }



    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnCheck.setEnabled(!show);
        etEmail.setEnabled(!show);

        if (!show) {
            tvStatus.setVisibility(View.GONE);
        }
    }

}