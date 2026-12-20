package com.educore.model;

public class Subject {
    private String subjectId;
    private String name;

    public Subject(String subjectId, String name) {
        setSubjectId(subjectId);
        setName(name);
    }

    public String getSubjectId() {
        return subjectId;
    }

    public String getName() {
        return name;
    }

    public void setSubjectId(String subjectId) {
        if (subjectId == null || subjectId.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject ID cannot be empty");
        }
        this.subjectId = subjectId;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject name cannot be empty");
        }
        this.name = name;
    }
}