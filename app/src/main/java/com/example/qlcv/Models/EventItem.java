package com.example.qlcv.Models;

import java.time.LocalDate;

public class EventItem {
    public static final int TYPE_HEADER = 0;
    public static final int TYPE_TASK = 1;

    private int type;
    private LocalDate date;  // Cho header
    private Task task;
    private LocalDate start_time;

    private LocalDate end_time;


    // Constructor cho Header
    public EventItem(LocalDate date) {
        this.type = TYPE_HEADER;
        this.date = date;

    }

    // Constructor cho Task
    public EventItem(Task task) {
        this.type = TYPE_TASK;
        this.task = task;


    }

    public int getType() {
        return type;
    }

    public LocalDate getDate() {
        return date;
    }

    public Task getTask() {
        return task;
    }

    public boolean isHeader() {
        return type == TYPE_HEADER;
    }

    public boolean isTask() {
        return type == TYPE_TASK;
    }

    public LocalDate getStart_time() {
        return start_time;
    }

    public void setStart_time(LocalDate start_time) {
        this.start_time = start_time;
    }

    public LocalDate getEnd_time() {
        return end_time;
    }

    public void setEnd_time(LocalDate end_time) {
        this.end_time = end_time;
    }
}