interface CasualLeave {
    String getDetails();
}

interface MedicalLeave {
    String getDetails();
}

interface OnDutyLeave {
    String getDetails();
}

abstract class LeaveRequest {
    protected int id;
    protected int facultyId;
    protected String facultyName;
    protected int leaveDays;
    protected String leaveType;
    protected String status = "PENDING";
    protected Notification notifier;

    public LeaveRequest(int facultyId, String facultyName, int leaveDays, String leaveType, Notification notifier) {
        this.facultyId = facultyId;
        this.facultyName = facultyName;
        this.leaveDays = leaveDays;
        this.leaveType = leaveType;
        this.notifier = notifier;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getFacultyId() { return facultyId; }
    public String getFacultyName() { return facultyName; }
    public int getLeaveDays() { return leaveDays; }
    public String getLeaveType() { return leaveType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Notification getNotifier() { return notifier; }
    public void setNotifier(Notification notifier) { this.notifier = notifier; }

    public void sendApproval(String message) {
        if (notifier != null) {
            notifier.send(message);
        }
    }

    public abstract String getDetails();
}

abstract class CasualLeaveRequest extends LeaveRequest implements CasualLeave {
    public CasualLeaveRequest(int facultyId, String facultyName, int leaveDays, Notification notifier) {
        super(facultyId, facultyName, leaveDays, "Casual Leave", notifier);
    }
}

abstract class MedicalLeaveRequest extends LeaveRequest implements MedicalLeave {
    public MedicalLeaveRequest(int facultyId, String facultyName, int leaveDays, Notification notifier) {
        super(facultyId, facultyName, leaveDays, "Medical Leave", notifier);
    }
}

abstract class OnDutyLeaveRequest extends LeaveRequest implements OnDutyLeave {
    public OnDutyLeaveRequest(int facultyId, String facultyName, int leaveDays, Notification notifier) {
        super(facultyId, facultyName, leaveDays, "On-Duty Leave", notifier);
    }
}

class PermanentCasualLeave extends CasualLeaveRequest {
    public PermanentCasualLeave(int facultyId, String facultyName, int leaveDays, Notification notifier) {
        super(facultyId, facultyName, leaveDays, notifier);
    }
    @Override
    public String getDetails() {
        return "[Permanent] Casual Leave | " + facultyName + " (ID: " + facultyId + ") | " + leaveDays + " days";
    }
}

class PermanentMedicalLeave extends MedicalLeaveRequest {
    public PermanentMedicalLeave(int facultyId, String facultyName, int leaveDays, Notification notifier) {
        super(facultyId, facultyName, leaveDays, notifier);
    }
    @Override
    public String getDetails() {
        return "[Permanent] Medical Leave | " + facultyName + " (ID: " + facultyId + ") | " + leaveDays + " days";
    }
}

class PermanentOnDutyLeave extends OnDutyLeaveRequest {
    public PermanentOnDutyLeave(int facultyId, String facultyName, int leaveDays, Notification notifier) {
        super(facultyId, facultyName, leaveDays, notifier);
    }
    @Override
    public String getDetails() {
        return "[Permanent] On-Duty Leave | " + facultyName + " (ID: " + facultyId + ") | " + leaveDays + " days";
    }
}

class ContractCasualLeave extends CasualLeaveRequest {
    public ContractCasualLeave(int facultyId, String facultyName, int leaveDays, Notification notifier) {
        super(facultyId, facultyName, leaveDays, notifier);
    }
    @Override
    public String getDetails() {
        return "[Contract] Casual Leave | " + facultyName + " (ID: " + facultyId + ") | " + leaveDays + " days";
    }
}

class ContractOnDutyLeave extends OnDutyLeaveRequest {
    public ContractOnDutyLeave(int facultyId, String facultyName, int leaveDays, Notification notifier) {
        super(facultyId, facultyName, leaveDays, notifier);
    }
    @Override
    public String getDetails() {
        return "[Contract] On-Duty Leave | " + facultyName + " (ID: " + facultyId + ") | " + leaveDays + " days";
    }
}
