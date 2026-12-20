package com.educore.model;

public class Exam {
    private String examId;
    private String classId;
    private String subjectId;
    private String title;
    private String examDate;
    private double maxScore;

    public Exam(String examId, String classId, String subjectId,
                String title, String examDate, double maxScore) {
        setExamId(examId);
        setClassId(classId);
        setSubjectId(subjectId);
        setTitle(title);
        setExamDate(examDate);
        setMaxScore(maxScore);
    }

    public String getExamId() {
        return examId;
    }

    public String getClassId() {
        return classId;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public String getTitle() {
        return title;
    }

    public String getExamDate() {
        return examDate;
    }

    public double getMaxScore() {
        return maxScore;
    }

    public void setExamId(String examId) {
        checkNotEmpty(examId, "Exam ID");
        this.examId = examId;
    }

    public void setClassId(String classId) {
        checkNotEmpty(classId, "Class ID");
        this.classId = classId;
    }

    public void setSubjectId(String subjectId) {
        checkNotEmpty(subjectId, "Subject ID");
        this.subjectId = subjectId;
    }

    public void setTitle(String title) {
        checkNotEmpty(title, "Title");
        this.title = title;
    }

    public void setExamDate(String examDate) {
        checkNotEmpty(examDate, "Exam date");
        this.examDate = examDate;
    }

    public void setMaxScore(double maxScore) {
        if (maxScore <= 0) {
            throw new IllegalArgumentException("Max score must be greater than 0");
        }
        this.maxScore = maxScore;
    }

    private void checkNotEmpty(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty");
        }
    }
}