package com.example.model;

import com.example.notification.Notification;

/**
 * MedicalLeaveRequest (Refined Abstraction in Bridge Pattern)
 * Extends LeaveRequest (Abstraction) and implements MedicalLeave (Abstract Product).
 */
public abstract class MedicalLeaveRequest extends LeaveRequest implements MedicalLeave {

    public MedicalLeaveRequest(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }
}
