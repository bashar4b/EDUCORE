package com.educore.dao;

import com.educore.model.Student;

import java.util.List;

public interface StudentDAO {

    void add(Student student);

    Student findById(String studentId);

    List<Student> findAll();

    void update(Student student);

    void delete(String studentId);
}