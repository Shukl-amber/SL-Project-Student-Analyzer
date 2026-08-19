interface LeaveRequestAbstractFactory {
    CasualLeave createCasualLeave(int facultyId, String facultyName, int leaveDays, Notification notifier);
    MedicalLeave createMedicalLeave(int facultyId, String facultyName, int leaveDays, Notification notifier);
    OnDutyLeave createOnDutyLeave(int facultyId, String facultyName, int leaveDays, Notification notifier);
}

class PermanentFacultyFactory implements LeaveRequestAbstractFactory {
    @Override
    public CasualLeave createCasualLeave(int facultyId, String facultyName, int leaveDays, Notification notifier) {
        return new PermanentCasualLeave(facultyId, facultyName, leaveDays, notifier);
    }

    @Override
    public MedicalLeave createMedicalLeave(int facultyId, String facultyName, int leaveDays, Notification notifier) {
        return new PermanentMedicalLeave(facultyId, facultyName, leaveDays, notifier);
    }

    @Override
    public OnDutyLeave createOnDutyLeave(int facultyId, String facultyName, int leaveDays, Notification notifier) {
        return new PermanentOnDutyLeave(facultyId, facultyName, leaveDays, notifier);
    }
}

class ContractFacultyFactory implements LeaveRequestAbstractFactory {
    @Override
    public CasualLeave createCasualLeave(int facultyId, String facultyName, int leaveDays, Notification notifier) {
        return new ContractCasualLeave(facultyId, facultyName, leaveDays, notifier);
    }

    @Override
    public MedicalLeave createMedicalLeave(int facultyId, String facultyName, int leaveDays, Notification notifier) {
        throw new UnsupportedOperationException("Contract Faculty members are not eligible for Medical Leave.");
    }

    @Override
    public OnDutyLeave createOnDutyLeave(int facultyId, String facultyName, int leaveDays, Notification notifier) {
        return new ContractOnDutyLeave(facultyId, facultyName, leaveDays, notifier);
    }
}
