abstract class LeaveApprover {
    protected LeaveApprover nextApprover;

    public void setNextApprover(LeaveApprover nextApprover) {
        this.nextApprover = nextApprover;
    }

    public abstract void approveLeave(LeaveRequest request);
}

class HOD extends LeaveApprover {
    @Override
    public void approveLeave(LeaveRequest request) {
        if (request.getLeaveDays() <= 2) {
            System.out.println("\n[APPROVAL] HOD Approved leave for " + request.getFacultyName());
            LeaveCoordinator.getInstance().onLeaveStateChanged(request, "APPROVED", "HOD");
            request.sendApproval("Your leave request for " + request.getLeaveDays() + " day(s) has been approved by HOD.");
        } else {
            System.out.println("[FORWARD] HOD forwarded request to Principal (Requested: " + request.getLeaveDays() + " days)");
            if (nextApprover != null) {
                nextApprover.approveLeave(request);
            }
        }
    }
}

class Principal extends LeaveApprover {
    @Override
    public void approveLeave(LeaveRequest request) {
        if (request.getLeaveDays() <= 5) {
            System.out.println("\n[APPROVAL] Principal Approved leave for " + request.getFacultyName());
            LeaveCoordinator.getInstance().onLeaveStateChanged(request, "APPROVED", "Principal");
            request.sendApproval("Your leave request for " + request.getLeaveDays() + " day(s) has been approved by Principal.");
        } else {
            System.out.println("[FORWARD] Principal forwarded request to Director (Requested: " + request.getLeaveDays() + " days)");
            if (nextApprover != null) {
                nextApprover.approveLeave(request);
            }
        }
    }
}

class Director extends LeaveApprover {
    @Override
    public void approveLeave(LeaveRequest request) {
        System.out.println("\n[APPROVAL] Director Approved leave for " + request.getFacultyName());
        LeaveCoordinator.getInstance().onLeaveStateChanged(request, "APPROVED", "Director");
        request.sendApproval("Your leave request for " + request.getLeaveDays() + " day(s) has been approved by Director.");
    }
}

class LeaveManagementSystem {
    private static LeaveManagementSystem instance;

    private LeaveManagementSystem() {}

    public static synchronized LeaveManagementSystem getInstance() {
        if (instance == null) {
            instance = new LeaveManagementSystem();
        }
        return instance;
    }

    public void processLeave(LeaveApprover chain, LeaveRequest request) {
        chain.approveLeave(request);
    }
}

interface LeaveManagementService {
    void submitLeave(LeaveRequest request);
}

class RealLeaveManagementSystem implements LeaveManagementService {
    private final DatabaseManager dbManager = DatabaseManager.getInstance();

    @Override
    public void submitLeave(LeaveRequest request) {
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("Processing: " + request.getDetails());

        int reqId = dbManager.insertLeaveRequest(request);
        System.out.println("[DATABASE] Saved Leave Request to DB (Generated ID: " + reqId + ", Status: PENDING)");

        HOD hod = new HOD();
        Principal principal = new Principal();
        Director director = new Director();

        hod.setNextApprover(principal);
        principal.setNextApprover(director);

        System.out.println("--- Starting Approval Chain Workflow ---");
        LeaveManagementSystem.getInstance().processLeave(hod, request);
    }
}

class ProxyLeaveManagementSystem implements LeaveManagementService {
    private final String username;
    private final String password;
    private RealLeaveManagementSystem realSystem;

    public ProxyLeaveManagementSystem(String username, String password) {
        this.username = username;
        this.password = password;
    }

    private boolean authenticate() {
        return "admin".equals(username) && "1234".equals(password);
    }

    @Override
    public void submitLeave(LeaveRequest request) {
        System.out.println("\n[SECURITY PROXY] Authenticating User...");
        if (authenticate()) {
            System.out.println("[SECURITY PROXY] Authentication Successful! Access Granted.");
            if (realSystem == null) {
                realSystem = new RealLeaveManagementSystem();
            }
            realSystem.submitLeave(request);
        } else {
            System.out.println("[SECURITY PROXY] Authentication Failed! Access Denied.");
        }
    }
}
