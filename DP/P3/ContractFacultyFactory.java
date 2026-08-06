package com.example.factory;

import com.example.model.CasualLeave;
import com.example.model.ContractCasualLeave;
import com.example.model.ContractMedicalLeave;
import com.example.model.ContractOnDutyLeave;
import com.example.model.MedicalLeave;
import com.example.model.OnDutyLeave;
import com.example.notification.Notification;

public class ContractFacultyFactory implements LeaveRequestAbstractFactory {

    @Override
    public CasualLeave createCasualLeave(String facultyName, int leaveDays, Notification notifier) {
        return new ContractCasualLeave(facultyName, leaveDays, notifier);
    }

    @Override
    public MedicalLeave createMedicalLeave(String facultyName, int leaveDays, Notification notifier) {
        return new ContractMedicalLeave(facultyName, leaveDays, notifier);
    }

    @Override
    public OnDutyLeave createOnDutyLeave(String facultyName, int leaveDays, Notification notifier) {
        return new ContractOnDutyLeave(facultyName, leaveDays, notifier);
    }
}
