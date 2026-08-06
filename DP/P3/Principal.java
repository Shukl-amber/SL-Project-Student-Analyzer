package com.example.approver;

import com.example.model.LeaveRequest;

public class Principal extends LeaveApprover {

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
