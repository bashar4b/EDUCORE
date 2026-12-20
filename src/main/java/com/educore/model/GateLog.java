package com.educore.model;

import java.time.LocalDateTime;

public class GateLog {
    public static final String ENTRY = "ENTRY";
    public static final String EXIT = "EXIT";

    private int id;
    private String studentId;
    private String eventType;
    private LocalDateTime eventTime;

    // لتسجيل حركة جديدة (الوقت = الآن)
    public GateLog(String studentId, String eventType) {
        this(0, studentId, eventType, LocalDateTime.now());
    }

    // لقراءة سجل من قاعدة البيانات
    public GateLog(int id, String studentId, String eventType, LocalDateTime eventTime) {
        setId(id);
        setStudentId(studentId);
        setEventType(eventType);
        setEventTime(eventTime);
    }

    public int getId() {
        return id;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getEventType() {
        return eventType;
    }

    public LocalDateTime getEventTime() {
        return eventTime;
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

    public void setEventType(String eventType) {
        if (!ENTRY.equals(eventType) && !EXIT.equals(eventType)) {
            throw new IllegalArgumentException("Event type must be ENTRY or EXIT");
        }
        this.eventType = eventType;
    }

    public void setEventTime(LocalDateTime eventTime) {
        if (eventTime == null) {
            throw new IllegalArgumentException("Event time cannot be null");
        }
        this.eventTime = eventTime;
    }
}