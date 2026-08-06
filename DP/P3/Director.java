package com.example.approver;

import com.example.model.LeaveRequest;

public class Director extends LeaveApprover {

    @Override
    public void approveLeave(LeaveRequest request) {
        System.out.println("Director Approved leave for " + request.getFacultyName());
        request.sendApproval("Your leave request for " + request.getLeaveDays() + " day(s) has been approved by Director.");
    }
}
