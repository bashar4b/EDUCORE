package com.educore.model;

import java.time.LocalDate;

public class TeacherEvaluation {        //هاد الكلاس بيمثل تقييم المعلم: درجة من 1 إلى 5 مع تعليق اختياري وتاريخ.
    private int id;
    private String teacherId;
    private int score;          // من 1 إلى 5
    private String comment;
    private LocalDate evaluationDate;

    // لتقييم جديد (التاريخ = اليوم)
    public TeacherEvaluation(String teacherId, int score, String comment) {
        this(0, teacherId, score, comment, LocalDate.now());
    }

    // لقراءة سجل من قاعدة البيانات
    public TeacherEvaluation(int id, String teacherId, int score,
                             String comment, LocalDate evaluationDate) {
        setId(id);
        setTeacherId(teacherId);
        setScore(score);
        setComment(comment);
        setEvaluationDate(evaluationDate);
    }

    public int getId() {
        return id;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public int getScore() {
        return score;
    }

    public String getComment() {
        return comment;
    }

    public LocalDate getEvaluationDate() {
        return evaluationDate;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID cannot be negative");
        }
        this.id = id;
    }

    public void setTeacherId(String teacherId) {
        if (teacherId == null || teacherId.trim().isEmpty()) {
            throw new IllegalArgumentException("Teacher ID cannot be empty");
        }
        this.teacherId = teacherId;
    }

    public void setScore(int score) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Score must be between 1 and 5");
        }
        this.score = score;
    }

    // التعليق اختياري، فإذا كان null نخزنه كنص فاضي
    public void setComment(String comment) {
        this.comment = (comment == null) ? "" : comment.trim();
    }

    public void setEvaluationDate(LocalDate evaluationDate) {
        if (evaluationDate == null) {
            throw new IllegalArgumentException("Evaluation date cannot be null");
        }
        this.evaluationDate = evaluationDate;
    }
}