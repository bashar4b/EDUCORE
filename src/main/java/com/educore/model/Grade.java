package com.educore.model;

public class Grade {
    private String gradeId;
    private String examId;
    private String studentId;
    private double score;

    public Grade(String gradeId, String examId, String studentId, double score) {
        setGradeId(gradeId);
        setExamId(examId);
        setStudentId(studentId);
        setScore(score);
    }

    public String getGradeId() {
        return gradeId;
    }

    public String getExamId() {
        return examId;
    }

    public String getStudentId() {
        return studentId;
    }

    public double getScore() {
        return score;
    }

    public void setGradeId(String gradeId) {
        checkNotEmpty(gradeId, "Grade ID");
        this.gradeId = gradeId;
    }

    public void setExamId(String examId) {
        checkNotEmpty(examId, "Exam ID");
        this.examId = examId;
    }

    public void setStudentId(String studentId) {
        checkNotEmpty(studentId, "Student ID");
        this.studentId = studentId;
    }

    public void setScore(double score) {
        if (score < 0) {
            throw new IllegalArgumentException("Score cannot be negative");
        }
        this.score = score;
    }

    private void checkNotEmpty(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty");
        }
    }
}