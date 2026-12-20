package com.educore.model;

public class Homework {
    private String homeworkId;
    private String classId;
    private String subjectId;
    private String teacherId;
    private String title;
    private String description;
    private String dueDate;

    public Homework(String homeworkId, String classId, String subjectId, String teacherId,
                    String title, String description, String dueDate) {
        setHomeworkId(homeworkId);
        setClassId(classId);
        setSubjectId(subjectId);
        setTeacherId(teacherId);
        setTitle(title);
        setDescription(description);
        setDueDate(dueDate);
    }

    public String getHomeworkId() {
        return homeworkId;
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

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setHomeworkId(String homeworkId) {
        checkNotEmpty(homeworkId, "Homework ID");
        this.homeworkId = homeworkId;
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

    public void setTitle(String title) {
        checkNotEmpty(title, "Title");
        this.title = title;
    }

    public void setDescription(String description) {
        checkNotEmpty(description, "Description");
        this.description = description;
    }

    public void setDueDate(String dueDate) {
        checkNotEmpty(dueDate, "Due date");
        this.dueDate = dueDate;
    }

    private void checkNotEmpty(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty");
        }
    }
}