package com.example.factory;

import com.example.model.CasualLeave;
import com.example.model.MedicalLeave;
import com.example.model.OnDutyLeave;
import com.example.notification.Notification;

public interface LeaveRequestAbstractFactory {

    CasualLeave createCasualLeave(String facultyName, int leaveDays, Notification notifier);

    MedicalLeave createMedicalLeave(String facultyName, int leaveDays, Notification notifier);

    OnDutyLeave createOnDutyLeave(String facultyName, int leaveDays, Notification notifier);
}
