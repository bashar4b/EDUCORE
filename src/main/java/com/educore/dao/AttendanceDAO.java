package com.educore.dao;

import com.educore.model.Attendance;

import java.util.List;

public interface AttendanceDAO {

    void add(Attendance attendance);

    Attendance findById(String attendanceId);

    List<Attendance> findAll();

    List<Attendance> findByStudent(String studentId);

    List<Attendance> findByDate(String date);

    void update(Attendance attendance);

    void delete(String attendanceId);
}