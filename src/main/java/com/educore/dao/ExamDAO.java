package com.educore.dao;

import com.educore.model.Exam;

import java.util.List;

public interface ExamDAO {

    void add(Exam exam);

    Exam findById(String examId);

    List<Exam> findAll();

    List<Exam> findByClass(String classId);

    void update(Exam exam);

    void delete(String examId);
}