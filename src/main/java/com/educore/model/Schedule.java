package com.educore.model;

public class Schedule {
    private String scheduleId;
    private String classId;
    private String subjectId;
    private String teacherId;
    private String day;
    private String startTime;
    private String endTime;

    public Schedule(String scheduleId, String classId, String subjectId, String teacherId,
                    String day, String startTime, String endTime) {
        setScheduleId(scheduleId);
        setClassId(classId);
        setSubjectId(subjectId);
        setTeacherId(teacherId);
        setDay(day);
        setStartTime(startTime);
        setEndTime(endTime);
    }

    public String getScheduleId() {
        return scheduleId;
    }

    public String getClassId() {
        return classId;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public String getDay() {
        return day;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setScheduleId(String scheduleId) {
        checkNotEmpty(scheduleId, "Schedule ID");
        this.scheduleId = scheduleId;
    }

    public void setClassId(String classId) {
        checkNotEmpty(classId, "Class ID");
        this.classId = classId;
    }

    public void setSubjectId(String subjectId) {
        checkNotEmpty(subjectId, "Subject ID");
        this.subjectId = subjectId;
    }

    public void setTeacherId(String teacherId) {
        checkNotEmpty(teacherId, "Teacher ID");
        this.teacherId = teacherId;
    }

    public void setDay(String day) {
        checkNotEmpty(day, "Day");
        this.day = day;
    }

    public void setStartTime(String startTime) {
        checkNotEmpty(startTime, "Start time");
        this.startTime = startTime;
    }

    public void setEndTime(String endTime) {
        checkNotEmpty(endTime, "End time");
        this.endTime = endTime;
    }

    private void checkNotEmpty(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty");
        }
    }
}