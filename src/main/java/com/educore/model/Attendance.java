package com.educore.model;

public class Attendance {
    private String attendanceId;
    private String studentId;
    private String date;
    private String status;

    public Attendance(String attendanceId, String studentId, String date, String status) {
        setAttendanceId(attendanceId);
        setStudentId(studentId);
        setDate(date);
        setStatus(status);
    }

    public String getAttendanceId() {
        return attendanceId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    public void setAttendanceId(String attendanceId) {
        checkNotEmpty(attendanceId, "Attendance ID");
        this.attendanceId = attendanceId;
    }

    public void setStudentId(String studentId) {
        checkNotEmpty(studentId, "Student ID");
        this.studentId = studentId;
    }

    public void setDate(String date) {
        checkNotEmpty(date, "Date");
        this.date = date;
    }

    public void setStatus(String status) {
        checkNotEmpty(status, "Status");
        String value = status.trim().toUpperCase();
        if (!value.equals("PRESENT") && !value.equals("ABSENT") && !value.equals("LATE")) {
            throw new IllegalArgumentException("Status must be PRESENT, ABSENT or LATE");
        }
        this.status = value;
    }

    private void checkNotEmpty(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty");
        }
    }
}