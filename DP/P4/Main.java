public class Main {
    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println("   ONLINE LEAVE MANAGEMENT SYSTEM - OBSERVER PATTERN & JDBC DEMO");
        System.out.println("=========================================================================");

        DatabaseManager db = DatabaseManager.getInstance();
        LeaveCoordinator coordinator = LeaveCoordinator.getInstance();

        HRDepartment hrDept = new HRDepartment();
        AccountsDepartment accountsDept = new AccountsDepartment();

        coordinator.registerObserver(hrDept);
        coordinator.registerObserver(accountsDept);
        System.out.println("\n[SETUP] Registered HR Department and Accounts Department as Observers.");

        db.displayFaculty();
        db.displayAllRequests();

        LeaveRequestAbstractFactory permanentFactory = new PermanentFacultyFactory();
        LeaveRequestAbstractFactory contractFactory = new ContractFacultyFactory();
        LeaveManagementService proxyService = new ProxyLeaveManagementSystem("admin", "1234");

        System.out.println("\n=========================================================================");
        System.out.println(" WORKFLOW 1: HOD Approval (< 2 Days) - Dr. Anurag");
        System.out.println("=========================================================================");
        CasualLeave cl = permanentFactory.createCasualLeave(101, "Dr. Anurag", 2, new EmailNotification());
        proxyService.submitLeave((LeaveRequest) cl);

        System.out.println("\n=========================================================================");
        System.out.println(" WORKFLOW 2: Principal Approval (5 Days) - Dr. Rahul");
        System.out.println("=========================================================================");
        MedicalLeave ml = permanentFactory.createMedicalLeave(102, "Dr. Rahul", 5, new SMSNotification());
        proxyService.submitLeave((LeaveRequest) ml);

        System.out.println("\n=========================================================================");
        System.out.println(" WORKFLOW 3: Director Approval (> 5 Days) - Prof. Neha (Salary Deduction)");
        System.out.println("=========================================================================");
        OnDutyLeave odl = contractFactory.createOnDutyLeave(103, "Prof. Neha", 8, new MobileAppNotification());
        proxyService.submitLeave((LeaveRequest) odl);

        System.out.println("\n=========================================================================");
        System.out.println(" POLICY RESTRICTION CHECK: Contract Faculty Medical Leave");
        System.out.println("=========================================================================");
        try {
            contractFactory.createMedicalLeave(103, "Prof. Neha", 3, new EmailNotification());
        } catch (UnsupportedOperationException e) {
            System.out.println("[POLICY RESTRICTION] " + e.getMessage());
        }

        System.out.println("\n=========================================================================");
        System.out.println(" BRIDGE PATTERN: Dynamic Notification Channel Switching");
        System.out.println("=========================================================================");
        LeaveRequest sampleReq = (LeaveRequest) cl;
        System.out.println("Switching notification channel to SMS...");
        sampleReq.setNotifier(new SMSNotification());
        sampleReq.sendApproval("Status update resent via SMS.");

        System.out.println("\n=========================================================================");
        System.out.println(" CRUD OPERATIONS DEMONSTRATION ON LEAVE REQUESTS");
        System.out.println("=========================================================================");

        System.out.println("\n[CRUD: CREATE] Applying for a temporary test leave...");
        CasualLeave tempLeave = permanentFactory.createCasualLeave(101, "Dr. Anurag", 1, new EmailNotification());
        LeaveRequest tempReq = (LeaveRequest) tempLeave;
        int tempId = db.insertLeaveRequest(tempReq);
        System.out.println("Created test leave with ID: " + tempId);

        System.out.println("\n[CRUD: READ] Current database state before deletion:");
        db.displayAllRequests();

        System.out.println("\n[CRUD: UPDATE] Updating test leave ID " + tempId + " status to CANCELLED...");
        db.updateLeaveStatus(tempId, "CANCELLED", "Faculty");

        System.out.println("\n[CRUD: DELETE] Deleting test leave request ID: " + tempId);
        boolean deleted = db.deleteLeaveRequest(tempId);
        System.out.println("Delete successful: " + deleted);

        System.out.println("\n=========================================================================");
        System.out.println(" FINAL DATABASE VERIFICATION & AUDIT LOGS");
        System.out.println("=========================================================================");
        db.displayFaculty();
        db.displayAllRequests();
        db.displayHRAndAccountsLogs();
    }
}