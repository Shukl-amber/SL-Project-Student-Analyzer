package com.example.model;

import com.example.notification.Notification;

public class ContractMedicalLeave extends LeaveRequest implements MedicalLeave {

    public ContractMedicalLeave(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }

    @Override
    public String getDetails() {
        return "[Contract Faculty] Medical Leave | Requested by: " + facultyName + " | Duration: " + leaveDays + " days";
    }
}
