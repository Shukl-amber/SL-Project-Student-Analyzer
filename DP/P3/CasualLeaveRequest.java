package com.example.model;

import com.example.notification.Notification;

/**
 * CasualLeaveRequest (Refined Abstraction in Bridge Pattern)
 * Extends LeaveRequest (Abstraction) and implements CasualLeave (Abstract Product).
 */
public abstract class CasualLeaveRequest extends LeaveRequest implements CasualLeave {

    public CasualLeaveRequest(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }
}
