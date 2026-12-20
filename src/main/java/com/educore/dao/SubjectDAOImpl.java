package com.educore.dao;

import com.educore.exception.DuplicateRecordException;
import com.educore.exception.NotFoundException;
import com.educore.model.Subject;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAOImpl implements SubjectDAO {

    @Override
    public void add(Subject subject) {
        String sql = "INSERT INTO subjects (subject_id, name) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, subject.getSubjectId());
            statement.setString(2, subject.getName());
            statement.executeUpdate();

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE") || e.getMessage().contains("PRIMARY KEY")) {
                throw new DuplicateRecordException("Subject ID already exists: " + subject.getSubjectId());
            }
            throw new RuntimeException("Cannot add subject", e);
        }
    }

    @Override
    public Subject findById(String subjectId) {
        String sql = "SELECT * FROM subjects WHERE subject_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, subjectId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return new Subject(
                        resultSet.getString("subject_id"),
                        resultSet.getString("name"));
            }
            throw new NotFoundException("Subject not found: " + subjectId);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find subject", e);
        }
    }

    @Override
    public List<Subject> findAll() {
        String sql = "SELECT * FROM subjects";
        List<Subject> subjects = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                subjects.add(new Subject(
                        resultSet.getString("subject_id"),
                        resultSet.getString("name")));
            }
            return subjects;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load subjects", e);
        }
    }

    @Override
    public void update(Subject subject) {
        String sql = "UPDATE subjects SET name = ? WHERE subject_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, subject.getName());
            statement.setString(2, subject.getSubjectId());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Subject not found: " + subject.getSubjectId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot update subject", e);
        }
    }

    @Override
    public void delete(String subjectId) {
        String sql = "DELETE FROM subjects WHERE subject_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, subjectId);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Subject not found: " + subjectId);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete subject", e);
        }
    }
}