package com.educore.dao;

import com.educore.exception.DuplicateRecordException;
import com.educore.exception.NotFoundException;
import com.educore.model.Homework;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HomeworkDAOImpl implements HomeworkDAO {

    @Override
    public void add(Homework homework) {
        String sql = "INSERT INTO homework "
                + "(homework_id, class_id, subject_id, teacher_id, title, description, due_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, homework.getHomeworkId());
            statement.setString(2, homework.getClassId());
            statement.setString(3, homework.getSubjectId());
            statement.setString(4, homework.getTeacherId());
            statement.setString(5, homework.getTitle());
            statement.setString(6, homework.getDescription());
            statement.setString(7, homework.getDueDate());
            statement.executeUpdate();

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE") || e.getMessage().contains("PRIMARY KEY")) {
                throw new DuplicateRecordException("Homework ID already exists: " + homework.getHomeworkId());
            }
            throw new RuntimeException("Cannot add homework", e);
        }
    }

    @Override
    public Homework findById(String homeworkId) {
        String sql = "SELECT * FROM homework WHERE homework_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, homeworkId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return buildHomework(resultSet);
            }
            throw new NotFoundException("Homework not found: " + homeworkId);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find homework", e);
        }
    }

    @Override
    public List<Homework> findAll() {
        return queryList("SELECT * FROM homework ORDER BY due_date", null);
    }

    @Override
    public List<Homework> findByClass(String classId) {
        return queryList("SELECT * FROM homework WHERE class_id = ? ORDER BY due_date", classId);
    }

    @Override
    public List<Homework> findByTeacher(String teacherId) {
        return queryList("SELECT * FROM homework WHERE teacher_id = ? ORDER BY due_date", teacherId);
    }

    @Override
    public void update(Homework homework) {
        String sql = "UPDATE homework SET class_id = ?, subject_id = ?, teacher_id = ?, "
                + "title = ?, description = ?, due_date = ? WHERE homework_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, homework.getClassId());
            statement.setString(2, homework.getSubjectId());
            statement.setString(3, homework.getTeacherId());
            statement.setString(4, homework.getTitle());
            statement.setString(5, homework.getDescription());
            statement.setString(6, homework.getDueDate());
            statement.setString(7, homework.getHomeworkId());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Homework not found: " + homework.getHomeworkId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot update homework", e);
        }
    }

    @Override
    public void delete(String homeworkId) {
        String sql = "DELETE FROM homework WHERE homework_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, homeworkId);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Homework not found: " + homeworkId);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete homework", e);
        }
    }

    private List<Homework> queryList(String sql, String param) {
        List<Homework> list = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (param != null) {
                statement.setString(1, param);
            }
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                list.add(buildHomework(resultSet));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load homework", e);
        }
    }

    private Homework buildHomework(ResultSet resultSet) throws SQLException {
        return new Homework(
                resultSet.getString("homework_id"),
                resultSet.getString("class_id"),
                resultSet.getString("subject_id"),
                resultSet.getString("teacher_id"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                resultSet.getString("due_date"));
    }
}