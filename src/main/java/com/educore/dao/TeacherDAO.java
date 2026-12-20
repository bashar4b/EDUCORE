package com.educore.dao;

import com.educore.model.Teacher;

import java.util.List;

public interface TeacherDAO {

    void add(Teacher teacher);

    Teacher findById(String teacherId);

    List<Teacher> findAll();

    void update(Teacher teacher);

    void delete(String teacherId);
}