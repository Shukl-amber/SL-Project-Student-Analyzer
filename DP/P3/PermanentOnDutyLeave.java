package com.example.model;

import com.example.notification.Notification;

public class PermanentOnDutyLeave extends OnDutyLeaveRequest {

    public PermanentOnDutyLeave(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }

    @Override
    public String getDetails() {
        return "[Permanent Faculty] On-Duty Leave | Requested by: " + facultyName + " | Duration: " + leaveDays + " days";
    }
}
