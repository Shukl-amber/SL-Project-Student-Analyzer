package com.example.model;

import com.example.notification.Notification;

public class ContractCasualLeave extends LeaveRequest implements CasualLeave {

    public ContractCasualLeave(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }

    @Override
    public String getDetails() {
        return "[Contract Faculty] Casual Leave | Requested by: " + facultyName + " | Duration: " + leaveDays + " days";
    }
}
