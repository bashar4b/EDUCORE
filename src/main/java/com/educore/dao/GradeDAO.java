package com.educore.dao;

import com.educore.model.Grade;

import java.util.List;

public interface GradeDAO {

    void add(Grade grade);

    Grade findById(String gradeId);

    List<Grade> findAll();

    List<Grade> findByStudent(String studentId);

    List<Grade> findByExam(String examId);

    void update(Grade grade);

    void delete(String gradeId);
}