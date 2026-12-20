package com.educore.model;

public class Student extends Person implements Reportable {
    private String studentId;
    private String className;

    public Student(String firstName, String lastName, String email, String phone,
                   String studentId, String className) {
        super(firstName, lastName, email, phone);
        setStudentId(studentId);
        setClassName(className);
    }

    public String getStudentId() {
        return studentId;
    }

    public String getClassName() {
        return className;
    }

    public void setStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty");
        }
        this.studentId = studentId;
    }

    public void setClassName(String className) {
        if (className == null || className.trim().isEmpty()) {
            throw new IllegalArgumentException("Class name cannot be empty");
        }
        this.className = className;
    }

    // الجزء الشخصي من التقرير (العلامات والحضور بتضيفهم ReportService)
    @Override
    public String generateReport() {
        return "Student: " + getFirstName() + " " + getLastName() + " (" + studentId + ")\n"
                + "Class: " + className + "\n"
                + "Email: " + getEmail() + "\n"
                + "Phone: " + getPhone();
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }
}