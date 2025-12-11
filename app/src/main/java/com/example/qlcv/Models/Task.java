package com.example.qlcv.Models;

import java.io.Serializable;
import java.time.LocalDate;

public class Task implements Serializable {
    private int taskId;
    private String userEmail;
    private String taskStart;
    private String taskEnd;
    private String taskTitle;
    private String taskNote;
    private String typeNotification; // "ring" hoặc "alert"
    private String recurringDays; // "2,3,5" hoặc JSON
    private LocalDate date; // Ngày tạo task (LocalDate)
    private boolean isCheck; // Trạng thái hoàn thành (mặc định false)
    private String tag; // Thẻ gắn cho task

    // Constructor mặc định
    public Task() {
        this.date = LocalDate.now();
        this.isCheck = false;
    }


    // Constructor không có taskId (Tạo task mới)
    public Task(String userEmail, String taskStart, String taskEnd,
                String taskTitle, String taskNote, String typeNotification,
                String recurringDays, LocalDate date, boolean isCheck, String tag) {
        this.userEmail = userEmail;
        this.taskStart = taskStart;
        this.taskEnd = taskEnd;
        this.taskTitle = taskTitle;
        this.taskNote = taskNote;
        this.typeNotification = typeNotification;
        this.recurringDays = recurringDays;
        this.date = date;
        this.isCheck = isCheck;
        this.tag = tag;
    }
    // Constructor đầy đủ 11 tham số
    public Task(int taskId, String userEmail, String taskStart, String taskEnd,
                String taskTitle, String taskNote, String typeNotification,
                String recurringDays, LocalDate date, boolean isCheck, String tag) {
        this.taskId = taskId;
        this.userEmail = userEmail;
        this.taskStart = taskStart;
        this.taskEnd = taskEnd;
        this.taskTitle = taskTitle;
        this.taskNote = taskNote;
        this.typeNotification = typeNotification;
        this.recurringDays = recurringDays;
        this.date = date;
        this.isCheck = isCheck;
        this.tag = tag;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Task) {
            Task task = (Task) obj;
            return this.taskId == task.taskId;
        }
        return false;
    }

    // Getters and Setters
    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getTaskStart() {
        return taskStart;
    }

    public void setTaskStart(String taskStart) {
        this.taskStart = taskStart;
    }

    public String getTaskEnd() {
        return taskEnd;
    }

    public void setTaskEnd(String taskEnd) {
        this.taskEnd = taskEnd;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public void setTaskTitle(String taskTitle) {
        this.taskTitle = taskTitle;
    }

    public String getTaskNote() {
        return taskNote;
    }

    public void setTaskNote(String taskNote) {
        this.taskNote = taskNote;
    }

    public String getTypeNotification() {
        return typeNotification;
    }

    public void setTypeNotification(String typeNotification) {
        this.typeNotification = typeNotification;
    }

    public String getRecurringDays() {
        return recurringDays;
    }

    public void setRecurringDays(String recurringDays) {
        this.recurringDays = recurringDays;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public boolean isCheck() {
        return isCheck;
    }

    public void setCheck(boolean check) {
        isCheck = check;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    // Phương thức tiện ích để toggle trạng thái check
    public void toggleCheck() {
        this.isCheck = !this.isCheck;
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + taskId +
                ", title='" + taskTitle + '\'' +
                ", start='" + taskStart + '\'' +
                ", end='" + taskEnd + '\'' +
                ", note='" + taskNote + '\'' +
                ", type='" + typeNotification + '\'' +
                ", date=" + date +
                ", isCheck=" + isCheck +
                ", tag='" + tag + '\'' +
                '}';
    }
}























































































//package com.example.qlcv.Models;
//
//import java.io.Serializable;
//import java.time.LocalDate;
//
//public class Task implements Serializable {
//    private int taskId;
//    private String userEmail;
//    private String taskStart;
//    private String taskEnd;
//    private String taskTitle;
//    private String taskNote;
//    private String typeNotification; // "ring" hoặc "alert"
//    private String recurringDays; // "2,3,5" hoặc JSON
//    private LocalDate date; // Ngày tạo task (LocalDate)
//    private boolean isCheck; // Trạng thái hoàn thành (mặc định false)
//
//    // Constructor mặc định
//    public Task() {
//        this.date = LocalDate.now();
//        this.isCheck = false;
//    }
//
//    // Constructor với các tham số chính
//    public Task(String userEmail, String taskStart, String taskEnd,
//                String taskTitle, String taskNote, String typeNotification,
//                String recurringDays) {
//        this.userEmail = userEmail;
//        this.taskStart = taskStart;
//        this.taskEnd = taskEnd;
//        this.taskTitle = taskTitle;
//        this.taskNote = taskNote;
//        this.typeNotification = typeNotification;
//        this.recurringDays = recurringDays;
//        this.date = LocalDate.now(); // Tự động set ngày hiện tại
//        this.isCheck = false; // Mặc định chưa hoàn thành
//    }
//
//    // Constructor không có ID (dùng khi insert)
//    public Task(String userEmail, String taskStart, String taskEnd, String taskTitle,
//                String taskNote, String typeNotification, int isRecurring, String recurringDays) {
//        this.userEmail = userEmail;
//        this.taskStart = taskStart;
//        this.taskEnd = taskEnd;
//        this.taskTitle = taskTitle;
//        this.taskNote = taskNote;
//        this.typeNotification = typeNotification;
//        this.recurringDays = recurringDays;
//        this.date = LocalDate.now();
//        this.isCheck = false; // Mặc định chưa hoàn thành
//    }
//
//    // Constructor đầy đủ bao gồm date
//    public Task(String userEmail, String taskStart, String taskEnd, String taskTitle,
//                String taskNote, String typeNotification, String recurringDays, LocalDate date) {
//        this.userEmail = userEmail;
//        this.taskStart = taskStart;
//        this.taskEnd = taskEnd;
//        this.taskTitle = taskTitle;
//        this.taskNote = taskNote;
//        this.typeNotification = typeNotification;
//        this.recurringDays = recurringDays;
//        this.date = date;
//        this.isCheck = false; // Mặc định chưa hoàn thành
//    }
//
//    // Constructor đầy đủ bao gồm date và isCheck
//    public Task(String userEmail, String taskStart, String taskEnd, String taskTitle,
//                String taskNote, String typeNotification, String recurringDays,
//                LocalDate date, boolean isCheck) {
//        this.userEmail = userEmail;
//        this.taskStart = taskStart;
//        this.taskEnd = taskEnd;
//        this.taskTitle = taskTitle;
//        this.taskNote = taskNote;
//        this.typeNotification = typeNotification;
//        this.recurringDays = recurringDays;
//        this.date = date;
//        this.isCheck = isCheck;
//    }
//
//    @Override
//    public boolean equals(Object obj) {
//        if (obj instanceof Task) {
//            Task other = (Task) obj;
//            return this.taskId == other.taskId;
//        }
//        return false;
//    }
//
//    // Getters and Setters
//    public int getTaskId() {
//        return taskId;
//    }
//
//    public void setTaskId(int taskId) {
//        this.taskId = taskId;
//    }
//
//    public String getUserEmail() {
//        return userEmail;
//    }
//
//    public void setUserEmail(String userEmail) {
//        this.userEmail = userEmail;
//    }
//
//    public String getTaskStart() {
//        return taskStart;
//    }
//
//    public void setTaskStart(String taskStart) {
//        this.taskStart = taskStart;
//    }
//
//    public String getTaskEnd() {
//        return taskEnd;
//    }
//
//    public void setTaskEnd(String taskEnd) {
//        this.taskEnd = taskEnd;
//    }
//
//    public String getTaskTitle() {
//        return taskTitle;
//    }
//
//    public void setTaskTitle(String taskTitle) {
//        this.taskTitle = taskTitle;
//    }
//
//    public String getTaskNote() {
//        return taskNote;
//    }
//
//    public void setTaskNote(String taskNote) {
//        this.taskNote = taskNote;
//    }
//
//    public String getTypeNotification() {
//        return typeNotification;
//    }
//
//    public void setTypeNotification(String typeNotification) {
//        this.typeNotification = typeNotification;
//    }
//
//    public String getRecurringDays() {
//        return recurringDays;
//    }
//
//    public void setRecurringDays(String recurringDays) {
//        this.recurringDays = recurringDays;
//    }
//
//    public LocalDate getDate() {
//        return date;
//    }
//
//    public void setDate(LocalDate date) {
//        this.date = date;
//    }
//
//    public boolean isCheck() {
//        return isCheck;
//    }
//
//    public void setCheck(boolean check) {
//        isCheck = check;
//    }
//
//    // Phương thức tiện ích để toggle trạng thái check
//    public void toggleCheck() {
//        this.isCheck = !this.isCheck;
//    }
//
//    @Override
//    public String toString() {
//        return "Task{" +
//                "id=" + taskId +
//                ", title='" + taskTitle + '\'' +
//                ", start='" + taskStart + '\'' +
//                ", end='" + taskEnd + '\'' +
//                ", note='" + taskNote + '\'' +
//                ", type='" + typeNotification + '\'' +
//                ", date=" + date +
//                ", isCheck=" + isCheck +
//                '}';
//    }
//}
