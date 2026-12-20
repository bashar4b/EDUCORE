package com.educore.dao;

import com.educore.model.Homework;

import java.util.List;

public interface HomeworkDAO {

    void add(Homework homework);

    Homework findById(String homeworkId);

    List<Homework> findAll();

    List<Homework> findByClass(String classId);

    List<Homework> findByTeacher(String teacherId);

    void update(Homework homework);

    void delete(String homeworkId);
}