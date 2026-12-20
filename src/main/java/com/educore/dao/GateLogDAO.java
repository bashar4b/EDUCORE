package com.educore.dao;

import com.educore.model.GateLog;

import java.util.List;

public interface GateLogDAO {

    void add(GateLog gateLog);

    GateLog findById(int id);

    List<GateLog> findAll();

    List<GateLog> findByStudentId(String studentId);

    void delete(int id);
}