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
            System.out.println("HOD Approved leave for " + request.getFacultyName());
            request.sendApproval("Your leave request for " + request.getLeaveDays() + " day(s) has been approved by HOD.");
        } else {
            System.out.println("HOD forwarded request to Principal");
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
            System.out.println("Principal Approved leave for " + request.getFacultyName());
            request.sendApproval("Your leave request for " + request.getLeaveDays() + " day(s) has been approved by Principal.");
        } else {
            System.out.println("Principal forwarded request to Director");
            if (nextApprover != null) {
                nextApprover.approveLeave(request);
            }
        }
    }
}

class Director extends LeaveApprover {
    @Override
    public void approveLeave(LeaveRequest request) {
        System.out.println("Director Approved leave for " + request.getFacultyName());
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
    @Override
    public void submitLeave(LeaveRequest request) {
        System.out.println("Processing: " + request.getDetails());

        HOD hod = new HOD();
        Principal principal = new Principal();
        Director director = new Director();

        hod.setNextApprover(principal);
        principal.setNextApprover(director);

        LeaveManagementSystem system = LeaveManagementSystem.getInstance();

        System.out.println("\n--- Approval Chain Processing ---");
        system.processLeave(hod, request);
    }
}

class ProxyLeaveManagementSystem implements LeaveManagementService {
    private String username;
    private String password;
    private RealLeaveManagementSystem realSystem;

    public ProxyLeaveManagementSystem(String username, String password) {
        this.username = username;
        this.password = password;
    }

    private boolean authenticate() {
        return username.equals("admin") && password.equals("1234");
    }

    @Override
    public void submitLeave(LeaveRequest request) {
        System.out.println("Authenticating User...");

        if (authenticate()) {
            System.out.println("Authentication Successful!");
            System.out.println("----------------------------------------------");

            if (realSystem == null) {
                realSystem = new RealLeaveManagementSystem();
            }

            realSystem.submitLeave(request);
        } else {
            System.out.println("Authentication Failed! Access Denied.");
        }
    }
}
