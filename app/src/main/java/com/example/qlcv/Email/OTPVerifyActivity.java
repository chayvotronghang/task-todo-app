package com.example.qlcv.Email;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.qlcv.Models.DatabaseHelper;
import com.example.qlcv.R;
import com.example.qlcv.Models.SyncApiHelper;

import java.util.Random;

public class OTPVerifyActivity extends AppCompatActivity {

    private EditText etOTP1, etOTP2, etOTP3, etOTP4, etOTP5, etOTP6;
    private EditText[] otpFields;
    private TextView tvEmail, tvTimer, tvResendOTP, tvStatus;
    private Button btnVerify, btnCancel;
    private ImageView btnBack;
    private ProgressBar progressBar;

    private String email;
    private String syncAction;
    private String generatedOTP;
    private CountDownTimer countDownTimer;
    private long timeLeftInMillis = 300000;
    private boolean otpExpired = false;

    private DatabaseHelper databaseHelper;
    private SyncApiHelper apiHelper;

    // ==================== LIFECYCLE METHODS ====================


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verify);

        initViews();
        loadData();
        OTPInputs();
        setupListeners();

        sendOTPEmail();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
    }

    // ==================== KHỞI TẠO & SETUP ====================



    // XỬ Lí Input
    private void OTPInputs() {
        for (int i = 0; i < otpFields.length; i++) {
            final int index = i;

            otpFields[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1 && index < otpFields.length - 1) {
                        otpFields[index + 1].requestFocus();
                    }
                    checkOTPComplete();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });

            otpFields[i].setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                    if (otpFields[index].getText().toString().isEmpty() && index > 0) {
                        otpFields[index - 1].requestFocus();
                        otpFields[index - 1].setText("");
                    }
                }
                return false;
            });
        }
    }




    // GỌI TRỰC TIẾP
    private void sendOTPEmail() {
        showLoading(true);
        tvStatus.setVisibility(View.VISIBLE);
        tvStatus.setText("Đang gửi mã OTP...");

        generatedOTP = generateOTP();
        otpExpired = false;

        EmailSender.sendOTP(email, generatedOTP, new EmailSender.EmailCallback() {
            @Override
            public void onSuccess() {
                runOnUiThread(() -> {
                    showLoading(false);
                    tvStatus.setVisibility(View.GONE);
                    Toast.makeText(OTPVerifyActivity.this,
                            "Mã OTP đã được gửi đến " + email,
                            Toast.LENGTH_LONG).show();
                    startTimer();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    tvStatus.setText("Lỗi gửi email: " + error);
                    tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    Toast.makeText(OTPVerifyActivity.this,
                            "Không thể gửi mã OTP. Vui lòng thử lại!",
                            Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    // KHI ẤN GỬI LẠI
    private void resendOTP() {
        clearOTP();
        stopTimer();
        timeLeftInMillis = 300000;
        tvResendOTP.setClickable(false);
        tvResendOTP.setTextColor(getResources().getColor(R.color.gray));
        sendOTPEmail();
    }

    // XÁC THỰC KHI NGƯỜI DÙNG ẤN
    private void verifyOTP(String enteredOTP) {
        if (enteredOTP.length() != 6) {
            Toast.makeText(this, "Vui lòng nhập đủ 6 số", Toast.LENGTH_SHORT).show();
            return;
        }

        if (otpExpired) {
            Toast.makeText(this, "Mã OTP đã hết hạn!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (enteredOTP.equals(generatedOTP)) {
            Toast.makeText(this, "Xác thực thành công!", Toast.LENGTH_SHORT).show();
            stopTimer();
            proceedToSync();
        } else {
            tvStatus.setVisibility(View.VISIBLE);
            tvStatus.setText("Mã OTP không chính xác!");
            tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            Toast.makeText(this, "Mã OTP không đúng. Vui lòng thử lại!", Toast.LENGTH_SHORT).show();
            clearOTP();
        }
    }




    // Đồng bộ
    private void proceedToSync() {
        showLoading(true);
        tvStatus.setVisibility(View.VISIBLE);

        if ("upload".equals(syncAction)) {
            tvStatus.setText("Đang tải dữ liệu lên server...");
            uploadData();
        } else if ("download".equals(syncAction)) {
            tvStatus.setText("Đang tải dữ liệu từ server...");
            downloadData();
        } else if ("delete".equals(syncAction)) {
            tvStatus.setText("Đang xóa dữ liệu trên server...");
            deleteData();
        }
    }











    //  SETUP


    private void initViews() {
        etOTP1 = findViewById(R.id.etOTP1);
        etOTP2 = findViewById(R.id.etOTP2);
        etOTP3 = findViewById(R.id.etOTP3);
        etOTP4 = findViewById(R.id.etOTP4);
        etOTP5 = findViewById(R.id.etOTP5);
        etOTP6 = findViewById(R.id.etOTP6);

        otpFields = new EditText[]{etOTP1, etOTP2, etOTP3, etOTP4, etOTP5, etOTP6};

        tvEmail = findViewById(R.id.tvEmail);
        tvTimer = findViewById(R.id.tvTimer);
        tvResendOTP = findViewById(R.id.tvResendOTP);
        tvStatus = findViewById(R.id.tvStatus);
        btnVerify = findViewById(R.id.btnVerify);
        btnCancel = findViewById(R.id.btnCancel);
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);

        databaseHelper = new DatabaseHelper(this);
        apiHelper = new SyncApiHelper(this);
    }


    private void loadData() {
        email = getIntent().getStringExtra("email");
        syncAction = getIntent().getStringExtra("sync_action");

        if (email != null) {
            tvEmail.setText(email);
        }
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());

        btnVerify.setOnClickListener(v -> {
            String enteredOTP = getOTPCode();
            verifyOTP(enteredOTP);
        });

        tvResendOTP.setOnClickListener(v -> {
            if (tvResendOTP.isClickable()) {
                resendOTP();
            }
        });
    }


    // END SETUP


    private void checkOTPComplete() {
        String otp = getOTPCode();
        btnVerify.setEnabled(otp.length() == 6 && !otpExpired);
    }

    private String generateOTP() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }


    private void uploadData() {
        String jsonData = databaseHelper.exportToJson();

        if (jsonData == null || jsonData.isEmpty()) {
            showLoading(false);
            Toast.makeText(this, "Không có dữ liệu để đồng bộ", Toast.LENGTH_SHORT).show();
            return;
        }

        apiHelper.uploadData(email, jsonData, new SyncApiHelper.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    updateAllTasksEmail(email);
                    showLoading(false);
                    Toast.makeText(OTPVerifyActivity.this,
                            "Đồng bộ thành công!",
                            Toast.LENGTH_SHORT).show();

                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("synced_email", email);
                    setResult(RESULT_OK, resultIntent);
                    finish();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    tvStatus.setText("Lỗi: " + error);
                    tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    Toast.makeText(OTPVerifyActivity.this,
                            "Đồng bộ thất bại: " + error,
                            Toast.LENGTH_LONG).show();
                });
            }
        });
    }



    private void updateAllTasksEmail(String email) {
        databaseHelper.getAllTasks().forEach(task -> {
            task.setUserEmail(email);
            databaseHelper.updateTask(task);
        });
    }


    private void downloadData() {
        apiHelper.downloadData(email, new SyncApiHelper.ApiCallback() {
            @Override
            public void onSuccess(String jsonData) {
                runOnUiThread(() -> {
                    boolean success = databaseHelper.importFromJson(jsonData);
                    showLoading(false);

                    if (success) {
                        Toast.makeText(OTPVerifyActivity.this,
                                "Đồng bộ thành công!",
                                Toast.LENGTH_SHORT).show();

                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("synced_email", email);
                        setResult(RESULT_OK, resultIntent);
                        finish();
                    } else {
                        tvStatus.setText("Lỗi khi nhập dữ liệu");
                        tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                        Toast.makeText(OTPVerifyActivity.this,
                                "Lỗi khi nhập dữ liệu",
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    tvStatus.setText("Lỗi: " + error);
                    tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    Toast.makeText(OTPVerifyActivity.this,
                            "Đồng bộ thất bại: " + error,
                            Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void deleteData() {
        apiHelper.deleteData(email, new SyncApiHelper.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    clearAllTasksEmail();

                    showLoading(false);
                    Toast.makeText(OTPVerifyActivity.this,
                            "Đã xóa đồng bộ thành công!",
                            Toast.LENGTH_SHORT).show();

                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("action", "delete");
                    setResult(RESULT_OK, resultIntent);
                    finish();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    tvStatus.setText("Lỗi: " + error);
                    tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    Toast.makeText(OTPVerifyActivity.this,
                            "Xóa thất bại: " + error,
                            Toast.LENGTH_LONG).show();
                });
            }
        });
    }


    private void clearAllTasksEmail() {
        databaseHelper.getAllTasks().forEach(task -> {
            task.setUserEmail(null);
            databaseHelper.updateTask(task);
        });
    }


    private String getOTPCode() {
        StringBuilder otp = new StringBuilder();
        for (EditText field : otpFields) {
            otp.append(field.getText().toString());
        }
        return otp.toString();
    }

    private void clearOTP() {
        for (EditText field : otpFields) {
            field.setText("");
        }
        etOTP1.requestFocus();
        tvStatus.setVisibility(View.GONE);
    }
    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimer();
            }

            @Override
            public void onFinish() {
                tvTimer.setText("00:00");
                tvTimer.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                tvResendOTP.setTextColor(getResources().getColor(R.color.purple_500));
                tvResendOTP.setClickable(true);
                otpExpired = true;
                btnVerify.setEnabled(false);
                Toast.makeText(OTPVerifyActivity.this, "Mã OTP đã hết hạn", Toast.LENGTH_SHORT).show();
            }
        }.start();
    }

    private void updateTimer() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        String timeFormatted = String.format("%02d:%02d", minutes, seconds);
        tvTimer.setText(timeFormatted);
    }

    private void stopTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnVerify.setEnabled(!show && getOTPCode().length() == 6 && !otpExpired);

        for (EditText field : otpFields) {
            field.setEnabled(!show);
        }
    }
}