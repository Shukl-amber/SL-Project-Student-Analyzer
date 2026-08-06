package com.example.approver;

import com.example.model.LeaveRequest;

public class HOD extends LeaveApprover {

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