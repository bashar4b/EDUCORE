package com.educore.dao;

import com.educore.model.UserAccount;

import java.util.List;

public interface UserAccountDAO {

    void add(UserAccount account);

    UserAccount findById(int id);

    UserAccount findByUsername(String username);

    List<UserAccount> findAll();

    void update(UserAccount account);

    void delete(int id);
}