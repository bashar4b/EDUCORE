package com.educore.model;

import java.util.ArrayList;
import java.util.List;

public class Parent extends Person implements Notifiable {
    private String parentId;
    private List<String> studentIds = new ArrayList<>();

    public Parent(String firstName, String lastName, String email, String phone, String parentId) {
        super(firstName, lastName, email, phone);
        setParentId(parentId);
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        if (parentId == null || parentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Parent ID cannot be empty");
        }
        this.parentId = parentId;
    }

    public List<String> getStudentIds() {
        return new ArrayList<>(studentIds);
    }

    public void addStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty");
        }
        if (studentIds.contains(studentId)) {
            throw new IllegalArgumentException("Student already added");
        }
        studentIds.add(studentId);
    }

    public void removeStudentId(String studentId) {
        studentIds.remove(studentId);
    }

    // الإشعارات تُرسل باسم رقم ولي الأمر
    @Override
    public String getNotificationTargetId() {
        return parentId;
    }

    @Override
    public String getRole() {
        return "PARENT";
    }
}