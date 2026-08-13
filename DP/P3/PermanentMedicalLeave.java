package com.example.model;

import com.example.notification.Notification;

public class PermanentMedicalLeave extends MedicalLeaveRequest {

    public PermanentMedicalLeave(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }

    @Override
    public String getDetails() {
        return "[Permanent Faculty] Medical Leave | Requested by: " + facultyName + " | Duration: " + leaveDays + " days";
    }
}
