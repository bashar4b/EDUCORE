package com.educore.model;

import java.time.LocalDateTime;

public class EarlyDeparture {
    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";

    private int id;
    private String studentId;
    private String reason;
    private LocalDateTime departureTime;
    private String status;

    // لطلب جديد (الحالة الابتدائية = PENDING)
    public EarlyDeparture(String studentId, String reason, LocalDateTime departureTime) {
        this(0, studentId, reason, departureTime, PENDING);
    }

    // لقراءة سجل من قاعدة البيانات
    public EarlyDeparture(int id, String studentId, String reason,
                          LocalDateTime departureTime, String status) {
        setId(id);
        setStudentId(studentId);
        setReason(reason);
        setDepartureTime(departureTime);
        setStatus(status);
    }

    public int getId() {
        return id;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public String getStatus() {
        return status;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID cannot be negative");
        }
        this.id = id;
    }

    public void setStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty");
        }
        this.studentId = studentId;
    }

    public void setReason(String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Reason cannot be empty");
        }
        this.reason = reason;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        if (departureTime == null) {
            throw new IllegalArgumentException("Departure time cannot be null");
        }
        this.departureTime = departureTime;
    }

    public void setStatus(String status) {
        if (!PENDING.equals(status) && !APPROVED.equals(status) && !REJECTED.equals(status)) {
            throw new IllegalArgumentException("Status must be PENDING, APPROVED or REJECTED");
        }
        this.status = status;
    }
}