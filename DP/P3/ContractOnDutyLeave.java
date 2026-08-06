package com.example.model;

import com.example.notification.Notification;

public class ContractOnDutyLeave extends LeaveRequest implements OnDutyLeave {

    public ContractOnDutyLeave(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }

    @Override
    public String getDetails() {
        return "[Contract Faculty] On-Duty Leave | Requested by: " + facultyName + " | Duration: " + leaveDays + " days";
    }
}
