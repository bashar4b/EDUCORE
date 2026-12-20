package com.educore.dao;

import com.educore.model.EarlyDeparture;

import java.util.List;

public interface EarlyDepartureDAO {

    void add(EarlyDeparture earlyDeparture);

    EarlyDeparture findById(int id);

    List<EarlyDeparture> findAll();

    List<EarlyDeparture> findByStudentId(String studentId);

    List<EarlyDeparture> findByStatus(String status);

    void update(EarlyDeparture earlyDeparture);

    void delete(int id);
}