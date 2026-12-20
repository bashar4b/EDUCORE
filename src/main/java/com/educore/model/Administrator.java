package com.educore.model;

public class Administrator extends Person {
   private String adminId ;

    public Administrator(String firstName, String lastName, String email, String phone, String adminId) {
        super(firstName, lastName, email, phone);
        setAdminId(adminId);
    }

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        if (adminId == null || adminId.trim().isEmpty()) {
            throw new IllegalArgumentException("Admin ID cannot be empty");
        }
        this.adminId = adminId;
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}

