package com.example.main;

import com.example.factory.ContractFacultyFactory;
import com.example.factory.LeaveRequestAbstractFactory;
import com.example.factory.PermanentFacultyFactory;
import com.example.model.CasualLeave;
import com.example.model.LeaveRequest;
import com.example.model.MedicalLeave;
import com.example.model.OnDutyLeave;
import com.example.notification.EmailNotification;
import com.example.notification.MobileAppNotification;
import com.example.notification.SMSNotification;
import com.example.service.LeaveManagementService;
import com.example.service.ProxyLeaveManagementSystem;

public class Main {

    public static void main(String[] args) {

        LeaveManagementService proxyService = new ProxyLeaveManagementSystem("admin", "1234");

        System.out.println("=================================================");
        System.out.println("   ABSTRACT FACTORY + BRIDGE PATTERN DEMO");
        System.out.println("=================================================");

        LeaveRequestAbstractFactory permanentFactory = new PermanentFacultyFactory();
        LeaveRequestAbstractFactory contractFactory = new ContractFacultyFactory();

        // 1. Permanent Faculty Leave Requests
        System.out.println("\n--- Permanent Faculty Leave Requests ---");
        CasualLeave permCasual = permanentFactory.createCasualLeave("Dr. Anurag", 2, new EmailNotification());
        proxyService.submitLeave((LeaveRequest) permCasual);

        System.out.println("\n-------------------------------------------------\n");

        MedicalLeave permMedical = permanentFactory.createMedicalLeave("Dr. Rahul", 5, new SMSNotification());
        proxyService.submitLeave((LeaveRequest) permMedical);

        System.out.println("\n-------------------------------------------------\n");

        // 2. Contract Faculty Leave Requests
        System.out.println("\n--- Contract Faculty Leave Requests ---");
        OnDutyLeave contractOnDuty = contractFactory.createOnDutyLeave("Prof. Neha", 8, new MobileAppNotification());
        proxyService.submitLeave((LeaveRequest) contractOnDuty);

        System.out.println("\n-------------------------------------------------\n");

        // Attempting Medical Leave for Contract Faculty (Policy restriction check)
        try {
            System.out.println("Attempting Medical Leave for Contract Faculty (Prof. Neha)...");
            contractFactory.createMedicalLeave("Prof. Neha", 3, new EmailNotification());
        } catch (UnsupportedOperationException e) {
            System.out.println("Policy Restriction: " + e.getMessage());
        }

        // 3. Dynamic Notification Channel Switching (Bridge Pattern)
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