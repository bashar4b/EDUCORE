package com.educore.model;

public class Classroom {
    private String classId;
    private String name;

    public Classroom(String classId, String name) {
        setClassId(classId);
        setName(name);
    }

    public String getClassId() {
        return classId;
    }

    public String getName() {
        return name;
    }

    public void setClassId(String classId) {
        if (classId == null || classId.trim().isEmpty()) {
            throw new IllegalArgumentException("Class ID cannot be empty");
        }
        this.classId = classId;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Class name cannot be empty");
        }
        this.name = name;
    }
}