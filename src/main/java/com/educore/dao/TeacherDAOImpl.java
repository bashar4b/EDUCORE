package com.educore.dao;

import com.educore.exception.DuplicateRecordException;
import com.educore.exception.NotFoundException;
import com.educore.model.Teacher;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TeacherDAOImpl implements TeacherDAO {

    @Override
    public void add(Teacher teacher) {
        String sql = "INSERT INTO teachers "
                + "(teacher_id, first_name, last_name, email, phone, subject) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, teacher.getTeacherId());
            statement.setString(2, teacher.getFirstName());
            statement.setString(3, teacher.getLastName());
            statement.setString(4, teacher.getEmail());
            statement.setString(5, teacher.getPhone());
            statement.setString(6, teacher.getSubject());

            statement.executeUpdate();

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE") || e.getMessage().contains("PRIMARY KEY")) {
                throw new DuplicateRecordException("Teacher ID already exists: " + teacher.getTeacherId());
            }
            throw new RuntimeException("Cannot add teacher", e);
        }
    }

    @Override
    public Teacher findById(String teacherId) {
        String sql = "SELECT * FROM teachers WHERE teacher_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, teacherId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return new Teacher(
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("email"),
                        resultSet.getString("phone"),
                        resultSet.getString("teacher_id"),
                        resultSet.getString("subject"));
            }
            throw new NotFoundException("Teacher not found: " + teacherId);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find teacher", e);
        }
    }

    @Override
    public List<Teacher> findAll() {
        String sql = "SELECT * FROM teachers";
        List<Teacher> teachers = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Teacher teacher = new Teacher(
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("email"),
                        resultSet.getString("phone"),
                        resultSet.getString("teacher_id"),
                        resultSet.getString("subject"));
                teachers.add(teacher);
            }
            return teachers;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load teachers", e);
        }
    }

    @Override
    public void update(Teacher teacher) {
        String sql = "UPDATE teachers SET first_name = ?, last_name = ?, "
                + "email = ?, phone = ?, subject = ? WHERE teacher_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, teacher.getFirstName());
            statement.setString(2, teacher.getLastName());
            statement.setString(3, teacher.getEmail());
            statement.setString(4, teacher.getPhone());
            statement.setString(5, teacher.getSubject());
            statement.setString(6, teacher.getTeacherId());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Teacher not found: " + teacher.getTeacherId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot update teacher", e);
        }
    }

    @Override
    public void delete(String teacherId) {
        String sql = "DELETE FROM teachers WHERE teacher_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, teacherId);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Teacher not found: " + teacherId);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete teacher", e);
        }
    }
}