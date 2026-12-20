package com.educore.dao;

import com.educore.model.Classroom;

import java.util.List;

public interface ClassroomDAO {

    void add(Classroom classroom);

    Classroom findById(String classId);

    List<Classroom> findAll();

    void update(Classroom classroom);

    void delete(String classId);
}