package com.example.system;

import com.example.approver.LeaveApprover;
import com.example.model.LeaveRequest;

public class LeaveManagementSystem {

    private static LeaveManagementSystem instance;

    private LeaveManagementSystem() {}

    public static LeaveManagementSystem getInstance() {
        if (instance == null) {
            instance = new LeaveManagementSystem();
        }
        return instance;
    }

    public void processLeave(LeaveApprover approver, LeaveRequest request) {
        approver.approveLeave(request);
    }
}
