package com.example.qlcv.Email;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class EmailSender {

    private static final String TAG = "EmailSender";

    // Email admin của bạn
    private static final String FROM_EMAIL = "nohao0533@gmail.com";
    private static final String EMAIL_PASSWORD = "nsij yvep qmjs flqe"; // App Password từ Gmail

    // SMTP Config
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";

    // ExecutorService để xử lý background tasks
    private static final ExecutorService executorService = Executors.newSingleThreadExecutor();

    // Handler để post kết quả về main thread
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface EmailCallback {
        void onSuccess();
        void onError(String error);
    }


    public static void sendOTP(String toEmail, String otpCode, EmailCallback callback) {
        // Thực thi task trong background thread
        executorService.execute(() -> {
            String result = sendEmailInBackground(toEmail, otpCode);

            // Post kết quả về main thread
            mainHandler.post(() -> {
                if ("SUCCESS".equals(result)) {
                    callback.onSuccess();
                } else {
                    callback.onError(result);
                }
            });
        });
    }

    private static String sendEmailInBackground(String toEmail, String otpCode) {
        try {
            // Cấu hình Properties
            Properties props = new Properties();
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");

            // Tạo Session với Authentication
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(FROM_EMAIL, EMAIL_PASSWORD);
                }
            });

            // Tạo MimeMessage
            MimeMessage mimeMessage = new MimeMessage(session);

            // Người gửi
            mimeMessage.setFrom(new InternetAddress(FROM_EMAIL));

            // Người nhận
            mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toEmail));

            // Tiêu đề
            mimeMessage.setSubject("Mã xác thực OTP - Task Manager", "UTF-8");

            // Nội dung text đơn giản
            String content = buildEmailHTML(otpCode);
            mimeMessage.setText(content, "UTF-8");

            // Gửi email
            Transport.send(mimeMessage);

            Log.d(TAG, "Email sent successfully to: " + toEmail);
            return "SUCCESS";

        } catch (MessagingException e) {
            Log.e(TAG, "Error sending email", e);
            return "ERROR: " + e.getMessage();
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error", e);
            return "ERROR: " + e.getMessage();
        }
    }


    private static String buildEmailHTML(String otpCode) {
        return "Mã xác thực OTP của bạn là: " + otpCode + "\n\n" +
                "Mã có hiệu lực trong 5 phút.\n" +
                "Không chia sẻ mã này với bất kỳ ai.";
    }


    public static void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}