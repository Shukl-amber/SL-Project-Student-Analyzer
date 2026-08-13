public class Main {

    public static void main(String[] args) {

        LeaveManagementService proxyService = new ProxyLeaveManagementSystem("admin", "1234");

        System.out.println("=================================================");
        System.out.println("   ABSTRACT FACTORY + BRIDGE PATTERN DEMO");
        System.out.println("=================================================");

        LeaveRequestAbstractFactory permanentFactory = new PermanentFacultyFactory();
        LeaveRequestAbstractFactory contractFactory = new ContractFacultyFactory();

        System.out.println("\n--- Permanent Faculty Leave Requests ---");
        CasualLeave permCasual = permanentFactory.createCasualLeave("Dr. Anurag", 2, new EmailNotification());
        proxyService.submitLeave((LeaveRequest) permCasual);

        System.out.println("\n-------------------------------------------------\n");

        MedicalLeave permMedical = permanentFactory.createMedicalLeave("Dr. Rahul", 5, new SMSNotification());
        proxyService.submitLeave((LeaveRequest) permMedical);

        System.out.println("\n-------------------------------------------------\n");

        System.out.println("\n--- Contract Faculty Leave Requests ---");
        OnDutyLeave contractOnDuty = contractFactory.createOnDutyLeave("Prof. Neha", 8, new MobileAppNotification());
        proxyService.submitLeave((LeaveRequest) contractOnDuty);

        System.out.println("\n-------------------------------------------------\n");

        try {
            System.out.println("Attempting Medical Leave for Contract Faculty (Prof. Neha)...");
            contractFactory.createMedicalLeave("Prof. Neha", 3, new EmailNotification());
        } catch (UnsupportedOperationException e) {
            System.out.println("Policy Restriction: " + e.getMessage());
        }

        System.out.println("\n=================================================");
        System.out.println("   DYNAMIC NOTIFICATION CHANNEL SWITCHING (BRIDGE)");
        System.out.println("=================================================");

        LeaveRequest request = (LeaveRequest) permCasual;
        System.out.println("Original Notification Channel: Email");
        System.out.println("Switching notification channel to SMS...");
        request.setNotifier(new SMSNotification());
        request.sendApproval("Resent approval via SMS notification.");

        System.out.println("\nSwitching notification channel to Mobile App...");
        request.setNotifier(new MobileAppNotification());
        request.sendApproval("Resent approval via Mobile App notification.");
    }
}