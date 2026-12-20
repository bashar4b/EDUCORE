package com.educore.dao;

import com.educore.exception.DuplicateRecordException;
import com.educore.exception.NotFoundException;
import com.educore.model.Classroom;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClassroomDAOImpl implements ClassroomDAO {

    @Override
    public void add(Classroom classroom) {
        String sql = "INSERT INTO classrooms (class_id, name) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, classroom.getClassId());
            statement.setString(2, classroom.getName());
            statement.executeUpdate();

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE") || e.getMessage().contains("PRIMARY KEY")) {
                throw new DuplicateRecordException("Class ID already exists: " + classroom.getClassId());
            }
            throw new RuntimeException("Cannot add classroom", e);
        }
    }

    @Override
    public Classroom findById(String classId) {
        String sql = "SELECT * FROM classrooms WHERE class_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, classId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return new Classroom(
                        resultSet.getString("class_id"),
                        resultSet.getString("name"));
            }
            throw new NotFoundException("Classroom not found: " + classId);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find classroom", e);
        }
    }

    @Override
    public List<Classroom> findAll() {
        String sql = "SELECT * FROM classrooms";
        List<Classroom> classrooms = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                classrooms.add(new Classroom(
                        resultSet.getString("class_id"),
                        resultSet.getString("name")));
            }
            return classrooms;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load classrooms", e);
        }
    }

    @Override
    public void update(Classroom classroom) {
        String sql = "UPDATE classrooms SET name = ? WHERE class_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, classroom.getName());
            statement.setString(2, classroom.getClassId());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Classroom not found: " + classroom.getClassId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot update classroom", e);
        }
    }

    @Override
    public void delete(String classId) {
        String sql = "DELETE FROM classrooms WHERE class_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, classId);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Classroom not found: " + classId);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete classroom", e);
        }
    }
}