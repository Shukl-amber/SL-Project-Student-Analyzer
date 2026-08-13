package com.example.model;

import com.example.notification.Notification;

/**
 * OnDutyLeaveRequest (Refined Abstraction in Bridge Pattern)
 * Extends LeaveRequest (Abstraction) and implements OnDutyLeave (Abstract Product).
 */
public abstract class OnDutyLeaveRequest extends LeaveRequest implements OnDutyLeave {

    public OnDutyLeaveRequest(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }
}
