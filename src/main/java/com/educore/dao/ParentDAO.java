package com.educore.dao;

import com.educore.model.Parent;

import java.util.List;

public interface ParentDAO {

    void add(Parent parent);

    Parent findById(String parentId);

    List<Parent> findAll();

    void update(Parent parent);

    void delete(String parentId);
}