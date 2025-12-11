package com.example.qlcv.Models;

import android.content.Context;
import android.util.Log;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SyncApiHelper {

    private static final String TAG = "SyncApiHelper";
    private static final String BASE_URL = "http://192.168.227.94/api/";

    private OkHttpClient client;
    private Context context;

    public interface ApiCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    public SyncApiHelper(Context context) {
        this.context = context;
        this.client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    // Kiểm tra email tồn tại
    public void checkEmailExists(String email, ApiCallback callback) {
        RequestBody formBody = new FormBody.Builder()
                .add("email", email)
                .build();

        Request request = new Request.Builder()
                .url(BASE_URL + "check_email.php")
                .post(formBody)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Error checking email", e);
                callback.onError(e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        Log.d(TAG, "Check email success: " + responseData);
                        callback.onSuccess(responseData);
                    } else if (response.code() == 404) {
                        callback.onError("404 - Email not found");
                    } else {
                        callback.onError("Server error: " + response.code());
                    }
                    response.close();
            }
        });
    }

    // Upload dữ liệu lên server
    public void uploadData(String email, String jsonData, ApiCallback callback) {
        // Tạo form data
        RequestBody formBody = new FormBody.Builder()
                .add("email", email)
                .add("data", jsonData)
                .build();

        // Tạo request
        Request request = new Request.Builder()
                .url(BASE_URL + "upload_data.php")
                .post(formBody)
                .build();

        // Gửi request
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Error uploading data", e);
                callback.onError(e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    Log.d(TAG, "Upload success: " + responseData);
                    callback.onSuccess(responseData);
                } else {
                    String errorBody = response.body().string();
                    Log.e(TAG, "Upload error: " + errorBody);
                    callback.onError("Server error: " + response.code() + " - " + errorBody);
                }
                response.close();
            }
        });
    }

    // Tải dữ liệu từ server
    public void downloadData(String email, ApiCallback callback) {
        // Tạo form data
        RequestBody formBody = new FormBody.Builder()
                .add("email", email)
                .build();

        // Tạo request
        Request request = new Request.Builder()
                .url(BASE_URL + "download_data.php")
                .post(formBody)
                .build();

        // Gửi request
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Error downloading data", e);
                callback.onError(e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    Log.d(TAG, "Download success");
                    callback.onSuccess(responseData);
                } else if (response.code() == 404) {
                    callback.onError("Không tìm thấy dữ liệu cho email này");
                } else {
                    String errorBody = response.body().string();
                    callback.onError("Server error: " + response.code() + " - " + errorBody);
                }
                response.close();
            }
        });
    }

    // Xóa dữ liệu từ server
    public void deleteData(String email, ApiCallback callback) {
        // Tạo form data
        RequestBody formBody = new FormBody.Builder()
                .add("email", email)
                .build();

        // Tạo request
        Request request = new Request.Builder()
                .url(BASE_URL + "delete_data.php")
                .post(formBody)
                .build();

        // Gửi request
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Error deleting data", e);
                callback.onError(e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    Log.d(TAG, "Delete success: " + responseData);
                    callback.onSuccess(responseData);
                } else {
                    String errorBody = response.body().string();
                    callback.onError("Server error: " + response.code() + " - " + errorBody);
                }
                response.close();
            }
        });
    }


}