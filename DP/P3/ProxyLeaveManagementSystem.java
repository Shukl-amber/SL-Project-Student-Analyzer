package com.example.service;

import com.example.model.LeaveRequest;

public class ProxyLeaveManagementSystem implements LeaveManagementService {

    private String username;
    private String password;
    private RealLeaveManagementSystem realSystem;

    public ProxyLeaveManagementSystem(String username, String password) {
        this.username = username;
        this.password = password;
    }

    private boolean authenticate() {
        return username.equals("admin") && password.equals("1234");
    }

    @Override
    public void submitLeave(LeaveRequest request) {

        System.out.println("Authenticating User...");

        if (authenticate()) {
            System.out.println("Authentication Successful!");
            System.out.println("----------------------------------------------");

            if (realSystem == null) {
                realSystem = new RealLeaveManagementSystem();
            }

            realSystem.submitLeave(request);

        } else {
            System.out.println("Authentication Failed! Access Denied.");
        }
    }
}
