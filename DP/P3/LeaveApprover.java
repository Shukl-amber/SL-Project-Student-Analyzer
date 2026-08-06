package com.example.approver;

import com.example.model.LeaveRequest;

public abstract class LeaveApprover {

    protected LeaveApprover nextApprover;

    public void setNextApprover(LeaveApprover nextApprover) {
        this.nextApprover = nextApprover;
    }

    public abstract void approveLeave(LeaveRequest request);
}
