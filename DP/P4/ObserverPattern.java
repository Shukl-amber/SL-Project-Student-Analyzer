import java.util.ArrayList;
import java.util.List;

interface LeaveObserver {
    void update(LeaveRequest request, String eventType);
}

interface LeaveSubject {
    void registerObserver(LeaveObserver observer);
    void removeObserver(LeaveObserver observer);
    void notifyObservers(LeaveRequest request, String eventType);
}

class LeaveCoordinator implements LeaveSubject {
    private static LeaveCoordinator instance;
    private final List<LeaveObserver> observers = new ArrayList<>();
    private final DatabaseManager dbManager = DatabaseManager.getInstance();

    private LeaveCoordinator() {}

    public static synchronized LeaveCoordinator getInstance() {
        if (instance == null) {
            instance = new LeaveCoordinator();
        }
        return instance;
    }

    @Override
    public void registerObserver(LeaveObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(LeaveObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(LeaveRequest request, String eventType) {
        for (LeaveObserver observer : observers) {
            observer.update(request, eventType);
        }
    }

    public void onLeaveStateChanged(LeaveRequest request, String newStatus, String approver) {
        request.setStatus(newStatus);
        dbManager.updateLeaveStatus(request.getId(), newStatus, approver);
        System.out.println("\n[LEAVE COORDINATOR] Event: Leave " + newStatus + " for " + request.getFacultyName() + " by " + approver);
        notifyObservers(request, newStatus);
    }
}

class HRDepartment implements LeaveObserver {
    private final DatabaseManager dbManager = DatabaseManager.getInstance();

    @Override
    public void update(LeaveRequest request, String eventType) {
        if ("APPROVED".equalsIgnoreCase(eventType)) {
            System.out.println("  -> [HR DEPT] Updating leave records and quota for " + request.getFacultyName() + " (" + request.getLeaveDays() + " days " + request.getLeaveType() + ")");
            dbManager.updateFacultyBalance(request.getFacultyId(), request.getLeaveType(), request.getLeaveDays());
            dbManager.insertHRRecord(request.getId(), request.getFacultyId(), "Leave Approved & Quota Deducted: " + request.getLeaveDays() + " days");
        } else if ("REJECTED".equalsIgnoreCase(eventType)) {
            System.out.println("  -> [HR DEPT] Logging rejection for " + request.getFacultyName());
            dbManager.insertHRRecord(request.getId(), request.getFacultyId(), "Leave Rejected");
        }
    }
}

class AccountsDepartment implements LeaveObserver {
    private final DatabaseManager dbManager = DatabaseManager.getInstance();

    @Override
    public void update(LeaveRequest request, String eventType) {
        if ("APPROVED".equalsIgnoreCase(eventType)) {
            double deduction = 0.0;
            String reason = "Normal Approved Leave";

            if (request.getLeaveDays() > 5) {
                deduction = (request.getLeaveDays() - 5) * 500.0;
                reason = "Loss of Pay (LOP) for " + (request.getLeaveDays() - 5) + " excess days";
            }

            if (deduction > 0) {
                System.out.printf("  -> [ACCOUNTS DEPT] Salary deduction processed: $%.2f (%s) for %s\n",
                        deduction, reason, request.getFacultyName());
                dbManager.insertSalaryDeduction(request.getId(), request.getFacultyId(), deduction, reason);
            } else {
                System.out.println("  -> [ACCOUNTS DEPT] No salary deduction required for " + request.getFacultyName() + " (within paid leave quota).");
            }
        }
    }
}
