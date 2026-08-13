interface LeaveRequestAbstractFactory {
    CasualLeave createCasualLeave(String facultyName, int leaveDays, Notification notifier);
    MedicalLeave createMedicalLeave(String facultyName, int leaveDays, Notification notifier);
    OnDutyLeave createOnDutyLeave(String facultyName, int leaveDays, Notification notifier);
}

class PermanentFacultyFactory implements LeaveRequestAbstractFactory {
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

class ContractFacultyFactory implements LeaveRequestAbstractFactory {
    @Override
    public CasualLeave createCasualLeave(String facultyName, int leaveDays, Notification notifier) {
        return new ContractCasualLeave(facultyName, leaveDays, notifier);
    }

    @Override
    public MedicalLeave createMedicalLeave(String facultyName, int leaveDays, Notification notifier) {
        throw new UnsupportedOperationException("Contract Faculty members are not eligible for Medical Leave.");
    }

    @Override
    public OnDutyLeave createOnDutyLeave(String facultyName, int leaveDays, Notification notifier) {
        return new ContractOnDutyLeave(facultyName, leaveDays, notifier);
    }
}
