package com.educore.dao;

import com.educore.exception.DuplicateRecordException;
import com.educore.exception.NotFoundException;
import com.educore.model.Schedule;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ScheduleDAOImpl implements ScheduleDAO {

    @Override
    public void add(Schedule schedule) {
        String sql = "INSERT INTO schedules "
                + "(schedule_id, class_id, subject_id, teacher_id, day, start_time, end_time) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, schedule.getScheduleId());
            statement.setString(2, schedule.getClassId());
            statement.setString(3, schedule.getSubjectId());
            statement.setString(4, schedule.getTeacherId());
            statement.setString(5, schedule.getDay());
            statement.setString(6, schedule.getStartTime());
            statement.setString(7, schedule.getEndTime());
            statement.executeUpdate();

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE") || e.getMessage().contains("PRIMARY KEY")) {
                throw new DuplicateRecordException("Schedule ID already exists: " + schedule.getScheduleId());
            }
            throw new RuntimeException("Cannot add schedule", e);
        }
    }

    @Override
    public Schedule findById(String scheduleId) {
        String sql = "SELECT * FROM schedules WHERE schedule_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, scheduleId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return buildSchedule(resultSet);
            }
            throw new NotFoundException("Schedule not found: " + scheduleId);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find schedule", e);
        }
    }

    @Override
    public List<Schedule> findAll() {
        String sql = "SELECT * FROM schedules";
        List<Schedule> schedules = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                schedules.add(buildSchedule(resultSet));
            }
            return schedules;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load schedules", e);
        }
    }

    @Override
    public List<Schedule> findByClass(String classId) {
        String sql = "SELECT * FROM schedules WHERE class_id = ? ORDER BY start_time";
        List<Schedule> schedules = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, classId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                schedules.add(buildSchedule(resultSet));
            }
            return schedules;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load class schedule", e);
        }
    }

    @Override
    public void update(Schedule schedule) {
        String sql = "UPDATE schedules SET class_id = ?, subject_id = ?, teacher_id = ?, "
                + "day = ?, start_time = ?, end_time = ? WHERE schedule_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, schedule.getClassId());
            statement.setString(2, schedule.getSubjectId());
            statement.setString(3, schedule.getTeacherId());
            statement.setString(4, schedule.getDay());
            statement.setString(5, schedule.getStartTime());
            statement.setString(6, schedule.getEndTime());
            statement.setString(7, schedule.getScheduleId());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Schedule not found: " + schedule.getScheduleId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot update schedule", e);
        }
    }

    @Override
    public void delete(String scheduleId) {
        String sql = "DELETE FROM schedules WHERE schedule_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, scheduleId);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Schedule not found: " + scheduleId);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete schedule", e);
        }
    }

    private Schedule buildSchedule(ResultSet resultSet) throws SQLException {
        return new Schedule(
                resultSet.getString("schedule_id"),
                resultSet.getString("class_id"),
                resultSet.getString("subject_id"),
                resultSet.getString("teacher_id"),
                resultSet.getString("day"),
                resultSet.getString("start_time"),
                resultSet.getString("end_time"));
    }
}