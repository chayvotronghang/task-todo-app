package com.example.qlcv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.example.qlcv.Models.DatabaseHelper;
import com.example.qlcv.Models.SyncApiHelper;

public class SettingFragment extends Fragment {

    private static final String KEY_SYNCED_EMAIL = "synced_email";

    // Các view...
    private LinearLayout btn_setTag;
    private TextView tvReminderTime;
    private LinearLayout llCalendarAccount;
    private TextView tvAccountStatus;
    private LinearLayout llAlternativeCalendar;
    private LinearLayout llDefaultReminderTime;
    private LinearLayout llReminderMode;
    private SwitchCompat switchWeekNumber;
    private boolean isWeekMode = false;
    private DatabaseHelper databaseHelper;
    private SyncApiHelper apiHelper;
    private SharedPreferences prefs;
    private LinearLayout btnDeleteAll;

    private ActivityResultLauncher<Intent> syncLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.settingfragment, container, false);

        initLauncher();

        initViews(view);
        setupListeners();
        loadSettings();
        updateAccountStatus();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateAccountStatus();
    }

    private void initViews(View view) {
        llCalendarAccount = view.findViewById(R.id.llCalendarAccount);
        tvAccountStatus = view.findViewById(R.id.tvAccountStatus);
        llAlternativeCalendar = view.findViewById(R.id.llAlternativeCalendar);
        llDefaultReminderTime = view.findViewById(R.id.llDefaultReminderTime);
        llReminderMode = view.findViewById(R.id.llReminderMode);
        switchWeekNumber = view.findViewById(R.id.switchWeekNumber);
        btnDeleteAll = view.findViewById(R.id.btnDeleteAll);
        tvReminderTime = view.findViewById(R.id.tvReminderTime);
        databaseHelper = new DatabaseHelper(getContext());
        apiHelper = new SyncApiHelper(getContext());
        prefs = getActivity().getSharedPreferences("TaskManagerPrefs", getActivity().MODE_PRIVATE);
        btn_setTag = view.findViewById(R.id.btn_setTag);
    }

    private void loadSettings() {
        switchWeekNumber.setChecked(prefs.getBoolean("is_week_mode", false));
        tvReminderTime.setText(prefs.getString("reminder_time", "Không nhắc nhở"));
    }

    private void setupListeners() {
        llCalendarAccount.setOnClickListener(v -> {
            String syncedEmail = getSyncedEmail();
            if (syncedEmail == null || syncedEmail.isEmpty()) {
                openSyncActivity();
            } else {
                showSyncOptionsDialog(syncedEmail);
            }
        });

        llAlternativeCalendar.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Tính năng đang phát triển", Toast.LENGTH_SHORT).show();
        });

        llDefaultReminderTime.setOnClickListener(v -> {
            String[] options = {
                    "Không nhắc nhở", "5 phút trước ", "10 phút trước ", "15 phút trước ",
                    "30 phút trước", "1 tiếng trước","1 ngày trước "
            };

            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("Chọn thời gian nhắc nhở")
                    .setItems(options, (dialog, which) -> {
                        String selected = options[which];
                        tvReminderTime.setText(selected);
                        prefs.edit().putString("reminder_time", selected).apply();
                        Toast.makeText(getContext(), "Đã đặt: " + selected, Toast.LENGTH_SHORT).show();
                    });
            builder.create().show();
        });

        btn_setTag.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), TagActivity.class);
            startActivity(intent);
        });

        switchWeekNumber.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("is_week_mode", isChecked).apply();
        });

        btnDeleteAll.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("Xóa hết sự kiện")
                    .setMessage("Bạn có muốn xóa tất cả sự kiện không?")
                    .setPositiveButton("Xóa tất cả", (dialog, which) -> {
                        int deleted = databaseHelper.deleteAllTasks();
                        Toast.makeText(getContext(), "Đã xóa hết sự kiện", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    private void initLauncher() {
        syncLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            String syncedEmail = data.getStringExtra("synced_email");
                            String action = data.getStringExtra("action");

                            if ("delete".equals(action)) {
                                clearSyncedEmail();
                                updateAccountStatus();
                                Toast.makeText(getContext(), "Đã xóa đồng bộ thành công", Toast.LENGTH_SHORT).show();
                            } else if (syncedEmail != null) {
                                saveSyncedEmail(syncedEmail);
                                updateAccountStatus();
                                Toast.makeText(getContext(), "Đồng bộ thành công!", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                }
        );
    }

    private void openSyncActivity() {
        Intent intent = new Intent(getActivity(), SyncEmailActivity.class);
        syncLauncher.launch(intent); //
    }

    private void openOTPForDelete(String email) {
        Intent intent = new Intent(getActivity(), com.example.qlcv.Email.OTPVerifyActivity.class);
        intent.putExtra("email", email);
        intent.putExtra("sync_action", "delete");
        syncLauncher.launch(intent); //
    }





    private void showSyncOptionsDialog(String email) {
        new AlertDialog.Builder(getContext())
                .setTitle("Tài khoản đã đồng bộ")
                .setMessage("Email: " + email + "\n\nBạn muốn làm gì?")
                .setPositiveButton("Đồng bộ lại", (dialog, which) -> openSyncActivity())
                .setNegativeButton("Xóa đồng bộ", (dialog, which) -> showDeleteSyncConfirmDialog(email))
                .setNeutralButton("Hủy", null)
                .show();
    }

    private void showDeleteSyncConfirmDialog(String email) {
        new AlertDialog.Builder(getContext())
                .setTitle(" Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa đồng bộ?\n\n" +
                        "• Dữ liệu trên server sẽ BỊ XÓA\n" +
                        "• Email: " + email + "\n" +
                        "• Dữ liệu local vẫn GIỮ NGUYÊN\n\n" +
                        "Thao tác này KHÔNG THỂ HOÀN TÁC!")
                .setPositiveButton("Xóa", (dialog, which) -> openOTPForDelete(email))
                .setNegativeButton("Hủy", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void updateAccountStatus() {
        String email = getSyncedEmail();
        if (email != null && !email.isEmpty()) {
            tvAccountStatus.setText(email);
            tvAccountStatus.setTextColor(getResources().getColor(R.color.purple_500));
        } else {
            tvAccountStatus.setText("Chưa liên kết");
            tvAccountStatus.setTextColor(getResources().getColor(R.color.gray));
        }
    }

    private void saveSyncedEmail(String email) {
        prefs.edit().putString(KEY_SYNCED_EMAIL, email).apply();
    }

    private String getSyncedEmail() {
        return prefs.getString(KEY_SYNCED_EMAIL, null);
    }

    private void clearSyncedEmail() {
        prefs.edit().remove(KEY_SYNCED_EMAIL).apply();
    }
}

