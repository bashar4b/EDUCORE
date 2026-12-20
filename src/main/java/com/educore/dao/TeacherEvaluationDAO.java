package com.educore.dao;

import com.educore.model.TeacherEvaluation;

import java.util.List;

public interface TeacherEvaluationDAO {

    void add(TeacherEvaluation evaluation);

    TeacherEvaluation findById(int id);

    List<TeacherEvaluation> findAll();

    List<TeacherEvaluation> findByTeacherId(String teacherId);

    double getAverageScore(String teacherId);

    void delete(int id);
}