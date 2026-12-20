package com.educore.dao;

import com.educore.model.Schedule;

import java.util.List;

public interface ScheduleDAO {

    void add(Schedule schedule);

    Schedule findById(String scheduleId);

    List<Schedule> findAll();

    List<Schedule> findByClass(String classId);

    void update(Schedule schedule);

    void delete(String scheduleId);
}