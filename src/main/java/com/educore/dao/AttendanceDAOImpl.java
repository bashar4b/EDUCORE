package com.educore.dao;

import com.educore.exception.DuplicateRecordException;
import com.educore.exception.NotFoundException;
import com.educore.model.Attendance;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAOImpl implements AttendanceDAO {

    @Override
    public void add(Attendance attendance) {
        String sql = "INSERT INTO attendance (attendance_id, student_id, date, status) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, attendance.getAttendanceId());
            statement.setString(2, attendance.getStudentId());
            statement.setString(3, attendance.getDate());
            statement.setString(4, attendance.getStatus());
            statement.executeUpdate();

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE") || e.getMessage().contains("PRIMARY KEY")) {
                throw new DuplicateRecordException("Attendance already exists (same ID, or this student already has a record on this date): "
                        + attendance.getAttendanceId());
            }
            throw new RuntimeException("Cannot add attendance", e);
        }
    }

    @Override
    public Attendance findById(String attendanceId) {
        String sql = "SELECT * FROM attendance WHERE attendance_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, attendanceId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return buildAttendance(resultSet);
            }
            throw new NotFoundException("Attendance not found: " + attendanceId);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find attendance", e);
        }
    }

    @Override
    public List<Attendance> findAll() {
        return queryList("SELECT * FROM attendance ORDER BY date", null);
    }

    @Override
    public List<Attendance> findByStudent(String studentId) {
        return queryList("SELECT * FROM attendance WHERE student_id = ? ORDER BY date", studentId);
    }

    @Override
    public List<Attendance> findByDate(String date) {
        return queryList("SELECT * FROM attendance WHERE date = ?", date);
    }

    @Override
    public void update(Attendance attendance) {
        String sql = "UPDATE attendance SET student_id = ?, date = ?, status = ? "
                + "WHERE attendance_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, attendance.getStudentId());
            statement.setString(2, attendance.getDate());
            statement.setString(3, attendance.getStatus());
            statement.setString(4, attendance.getAttendanceId());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Attendance not found: " + attendance.getAttendanceId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot update attendance", e);
        }
    }

    @Override
    public void delete(String attendanceId) {
        String sql = "DELETE FROM attendance WHERE attendance_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, attendanceId);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Attendance not found: " + attendanceId);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete attendance", e);
        }
    }

    private List<Attendance> queryList(String sql, String param) {
        List<Attendance> list = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (param != null) {
                statement.setString(1, param);
            }
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                list.add(buildAttendance(resultSet));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load attendance", e);
        }
    }

    private Attendance buildAttendance(ResultSet resultSet) throws SQLException {
        return new Attendance(
                resultSet.getString("attendance_id"),
                resultSet.getString("student_id"),
                resultSet.getString("date"),
                resultSet.getString("status"));
    }
}