package com.example.model;

import com.example.notification.Notification;

public abstract class LeaveRequest {

    protected String facultyName;
    protected int leaveDays;
    protected Notification notifier;

    public LeaveRequest(String facultyName, int leaveDays, Notification notifier) {
        this.facultyName = facultyName;
        this.leaveDays = leaveDays;
        this.notifier = notifier;
    }

    public String getFacultyName() {
        return facultyName;
    }

    public int getLeaveDays() {
        return leaveDays;
    }

    public Notification getNotifier() {
        return notifier;
    }

    public void setNotifier(Notification notifier) {
        this.notifier = notifier;
    }

    public void sendApproval(String message) {
        if (notifier != null) {
            notifier.send(message);
        }
    }

    public abstract String getDetails();
}
