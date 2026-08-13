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
    protected String facultyName;
    protected int leaveDays;
    protected Notification notifier;

    public LeaveRequest(String facultyName, int leaveDays, Notification notifier) {
        this.facultyName = facultyName;
        this.leaveDays = leaveDays;
        this.notifier = notifier;
    }

    public String getFacultyName() {
        return facultyName;
    }

    public int getLeaveDays() {
        return leaveDays;
    }

    public Notification getNotifier() {
        return notifier;
    }

    public void setNotifier(Notification notifier) {
        this.notifier = notifier;
    }

    public void sendApproval(String message) {
        if (notifier != null) {
            notifier.send(message);
        }
    }

    public abstract String getDetails();
}

abstract class CasualLeaveRequest extends LeaveRequest implements CasualLeave {
    public CasualLeaveRequest(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }
}

abstract class MedicalLeaveRequest extends LeaveRequest implements MedicalLeave {
    public MedicalLeaveRequest(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }
}

abstract class OnDutyLeaveRequest extends LeaveRequest implements OnDutyLeave {
    public OnDutyLeaveRequest(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }
}

class PermanentCasualLeave extends CasualLeaveRequest {
    public PermanentCasualLeave(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }

    @Override
    public String getDetails() {
        return "[Permanent Faculty] Casual Leave | Requested by: " + facultyName + " | Duration: " + leaveDays + " days";
    }
}

class PermanentMedicalLeave extends MedicalLeaveRequest {
    public PermanentMedicalLeave(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }

    @Override
    public String getDetails() {
        return "[Permanent Faculty] Medical Leave | Requested by: " + facultyName + " | Duration: " + leaveDays + " days";
    }
}

class PermanentOnDutyLeave extends OnDutyLeaveRequest {
    public PermanentOnDutyLeave(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }

    @Override
    public String getDetails() {
        return "[Permanent Faculty] On-Duty Leave | Requested by: " + facultyName + " | Duration: " + leaveDays + " days";
    }
}

class ContractCasualLeave extends CasualLeaveRequest {
    public ContractCasualLeave(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }

    @Override
    public String getDetails() {
        return "[Contract Faculty] Casual Leave | Requested by: " + facultyName + " | Duration: " + leaveDays + " days";
    }
}

class ContractOnDutyLeave extends OnDutyLeaveRequest {
    public ContractOnDutyLeave(String facultyName, int leaveDays, Notification notifier) {
        super(facultyName, leaveDays, notifier);
    }

    @Override
    public String getDetails() {
        return "[Contract Faculty] On-Duty Leave | Requested by: " + facultyName + " | Duration: " + leaveDays + " days";
    }
}
