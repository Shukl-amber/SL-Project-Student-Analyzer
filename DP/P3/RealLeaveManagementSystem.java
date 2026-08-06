package com.example.service;

import com.example.approver.Director;
import com.example.approver.HOD;
import com.example.approver.Principal;
import com.example.model.LeaveRequest;
import com.example.system.LeaveManagementSystem;

public class RealLeaveManagementSystem implements LeaveManagementService {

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