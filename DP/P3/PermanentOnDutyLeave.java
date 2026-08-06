package com.example.model;

import com.example.notification.Notification;

public class PermanentOnDutyLeave extends LeaveRequest implements OnDutyLeave {

    public PermanentOnDutyLeave(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }

    @Override
    public String getDetails() {
        return "[Permanent Faculty] On-Duty Leave | Requested by: " + facultyName + " | Duration: " + leaveDays + " days";
    }
}
