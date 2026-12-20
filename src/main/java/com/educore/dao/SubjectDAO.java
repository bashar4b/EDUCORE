package com.educore.dao;

import com.educore.model.Subject;

import java.util.List;

public interface SubjectDAO {

    void add(Subject subject);

    Subject findById(String subjectId);

    List<Subject> findAll();

    void update(Subject subject);

    void delete(String subjectId);
}