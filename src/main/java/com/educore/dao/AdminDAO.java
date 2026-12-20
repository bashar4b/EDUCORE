package com.educore.dao;

import com.educore.model.Administrator;

import java.util.List;

public interface AdminDAO {

    void add(Administrator admin);

    Administrator findById(String adminId);

    List<Administrator> findAll();

    void update(Administrator admin);

    void delete(String adminId);
}