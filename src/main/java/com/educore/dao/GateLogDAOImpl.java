package com.educore.dao;

import com.educore.exception.NotFoundException;
import com.educore.model.GateLog;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GateLogDAOImpl implements GateLogDAO {

    @Override
    public void add(GateLog gateLog) {
        String sql = "INSERT INTO gate_logs (student_id, event_type, event_time) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, gateLog.getStudentId());
            statement.setString(2, gateLog.getEventType());
            statement.setString(3, gateLog.getEventTime().toString());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    gateLog.setId(keys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot add gate log", e);
        }
    }

    @Override
    public GateLog findById(int id) {
        String sql = "SELECT * FROM gate_logs WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return mapRow(resultSet);
            }
            throw new NotFoundException("Gate log not found: " + id);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find gate log", e);
        }
    }

    @Override
    public List<GateLog> findAll() {
        String sql = "SELECT * FROM gate_logs ORDER BY event_time DESC";
        List<GateLog> logs = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                logs.add(mapRow(resultSet));
            }
            return logs;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load gate logs", e);
        }
    }

    @Override
    public List<GateLog> findByStudentId(String studentId) {
        String sql = "SELECT * FROM gate_logs WHERE student_id = ? "
                + "ORDER BY event_time DESC";
        List<GateLog> logs = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, studentId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                logs.add(mapRow(resultSet));
            }
            return logs;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load gate logs for student", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM gate_logs WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Gate log not found: " + id);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete gate log", e);
        }
    }

    // يحوّل صف واحد من الجدول إلى كائن GateLog
    private GateLog mapRow(ResultSet resultSet) throws SQLException {
        return new GateLog(
                resultSet.getInt("id"),
                resultSet.getString("student_id"),
                resultSet.getString("event_type"),
                LocalDateTime.parse(resultSet.getString("event_time")));
    }
}