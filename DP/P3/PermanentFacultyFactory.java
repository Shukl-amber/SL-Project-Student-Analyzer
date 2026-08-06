package com.example.factory;

import com.example.model.CasualLeave;
import com.example.model.MedicalLeave;
import com.example.model.OnDutyLeave;
import com.example.model.PermanentCasualLeave;
import com.example.model.PermanentMedicalLeave;
import com.example.model.PermanentOnDutyLeave;
import com.example.notification.Notification;

public class PermanentFacultyFactory implements LeaveRequestAbstractFactory {

    @Override
    public CasualLeave createCasualLeave(String facultyName, int leaveDays, Notification notifier) {
        return new PermanentCasualLeave(facultyName, leaveDays, notifier);
    }

    @Override
    public MedicalLeave createMedicalLeave(String facultyName, int leaveDays, Notification notifier) {
        return new PermanentMedicalLeave(facultyName, leaveDays, notifier);
    }

    @Override
    public OnDutyLeave createOnDutyLeave(String facultyName, int leaveDays, Notification notifier) {
        return new PermanentOnDutyLeave(facultyName, leaveDays, notifier);
    }
}
