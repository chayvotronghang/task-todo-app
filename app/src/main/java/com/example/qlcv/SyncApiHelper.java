package com.example.qlcv;

import android.content.Context;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SyncApiHelper {

    private static final String TAG = "SyncApiHelper";

    private static final String BASE_URL = "http://192.168.227.250/api/";
    private static final String CHECK_EMAIL_ENDPOINT = "check_email.php";
    private static final String UPLOAD_DATA_ENDPOINT = "upload_data.php";
    private static final String DOWNLOAD_DATA_ENDPOINT = "download_data.php";

    private ExecutorService executor;
    private Context context;

    public interface ApiCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    public SyncApiHelper(Context context) {
        this.context = context;
        this.executor = Executors.newSingleThreadExecutor();
    }

    /**
     * Kiểm tra xem email đã tồn tại trên server chưa
     */
    public void checkEmailExists(String email, ApiCallback callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(BASE_URL + CHECK_EMAIL_ENDPOINT);

                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                // Gửi email
                String postData = "email=" + java.net.URLEncoder.encode(email, "UTF-8");
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes(StandardCharsets.UTF_8));
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                Log.d(TAG, "Check email response code: " + responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    // Email tồn tại
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    callback.onSuccess(response.toString());
                } else if (responseCode == HttpURLConnection.HTTP_NOT_FOUND) {
                    // Email không tồn tại
                    callback.onError("404 - Email not found");
                } else {
                    callback.onError("Server error: " + responseCode);
                }

            } catch (Exception e) {
                Log.e(TAG, "Error checking email", e);
                callback.onError(e.getMessage());
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }

    /**
     * Tải dữ liệu lên server
     */
    public void uploadData(String email, String jsonData, ApiCallback callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(BASE_URL + UPLOAD_DATA_ENDPOINT);

                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                conn.setDoOutput(true);
                conn.setConnectTimeout(30000); // 30 giây cho upload
                conn.setReadTimeout(30000);

                // Gửi email và data
                String postData = "email=" + java.net.URLEncoder.encode(email, "UTF-8") +
                        "&data=" + java.net.URLEncoder.encode(jsonData, "UTF-8");

                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes(StandardCharsets.UTF_8));
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                Log.d(TAG, "Upload data response code: " + responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    callback.onSuccess(response.toString());
                } else {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                    String inputLine;
                    StringBuilder errorResponse = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        errorResponse.append(inputLine);
                    }
                    in.close();

                    callback.onError("Server error: " + responseCode + " - " + errorResponse.toString());
                }

            } catch (Exception e) {
                Log.e(TAG, "Error uploading data", e);
                callback.onError(e.getMessage());
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }


     //Tải dữ liệu từ server về

    public void downloadData(String email, ApiCallback callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(BASE_URL + DOWNLOAD_DATA_ENDPOINT);

                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                conn.setDoOutput(true);
                conn.setConnectTimeout(30000); // 30 giây cho download
                conn.setReadTimeout(30000);

                // Gửi email
                String postData = "email=" + java.net.URLEncoder.encode(email, "UTF-8");
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes(StandardCharsets.UTF_8));
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                Log.d(TAG, "Download data response code: " + responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    callback.onSuccess(response.toString());
                } else if (responseCode == HttpURLConnection.HTTP_NOT_FOUND) {
                    callback.onError("Không tìm thấy dữ liệu cho email này");
                } else {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                    String inputLine;
                    StringBuilder errorResponse = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        errorResponse.append(inputLine);
                    }
                    in.close();

                    callback.onError("Server error: " + responseCode + " - " + errorResponse.toString());
                }

            } catch (Exception e) {
                Log.e(TAG, "Error downloading data", e);
                callback.onError(e.getMessage());
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }


     //Xóa dữ liệu đồng bộ từ server

    public void deleteData(String email, ApiCallback callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(BASE_URL + "delete_data.php");

                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                // Gửi email
                String postData = "email=" + java.net.URLEncoder.encode(email, "UTF-8");
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes(StandardCharsets.UTF_8));
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                Log.d(TAG, "Delete data response code: " + responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    callback.onSuccess(response.toString());
                } else {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                    String inputLine;
                    StringBuilder errorResponse = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        errorResponse.append(inputLine);
                    }
                    in.close();

                    callback.onError("Server error: " + responseCode + " - " + errorResponse.toString());
                }

            } catch (Exception e) {
                Log.e(TAG, "Error deleting data", e);
                callback.onError(e.getMessage());
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }


    public void shutdown() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
}