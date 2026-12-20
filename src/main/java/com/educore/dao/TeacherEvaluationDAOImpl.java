package com.educore.dao;

import com.educore.exception.NotFoundException;
import com.educore.model.TeacherEvaluation;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TeacherEvaluationDAOImpl implements TeacherEvaluationDAO {

    @Override
    public void add(TeacherEvaluation evaluation) {
        String sql = "INSERT INTO teacher_evaluations "
                + "(teacher_id, score, comment, evaluation_date) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, evaluation.getTeacherId());
            statement.setInt(2, evaluation.getScore());
            statement.setString(3, evaluation.getComment());
            statement.setString(4, evaluation.getEvaluationDate().toString());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    evaluation.setId(keys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot add teacher evaluation", e);
        }
    }

    @Override
    public TeacherEvaluation findById(int id) {
        String sql = "SELECT * FROM teacher_evaluations WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return mapRow(resultSet);
            }
            throw new NotFoundException("Teacher evaluation not found: " + id);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find teacher evaluation", e);
        }
    }

    @Override
    public List<TeacherEvaluation> findAll() {
        String sql = "SELECT * FROM teacher_evaluations ORDER BY evaluation_date DESC";
        List<TeacherEvaluation> list = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                list.add(mapRow(resultSet));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load teacher evaluations", e);
        }
    }

    @Override
    public List<TeacherEvaluation> findByTeacherId(String teacherId) {
        String sql = "SELECT * FROM teacher_evaluations WHERE teacher_id = ? "
                + "ORDER BY evaluation_date DESC";
        List<TeacherEvaluation> list = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, teacherId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                list.add(mapRow(resultSet));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load evaluations for teacher", e);
        }
    }

    @Override
    public double getAverageScore(String teacherId) {
        String sql = "SELECT AVG(score) AS average_score FROM teacher_evaluations "
                + "WHERE teacher_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, teacherId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getDouble("average_score");
            }
            return 0.0;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot calculate average score", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM teacher_evaluations WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Teacher evaluation not found: " + id);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete teacher evaluation", e);
        }
    }

    private TeacherEvaluation mapRow(ResultSet resultSet) throws SQLException {
        return new TeacherEvaluation(
                resultSet.getInt("id"),
                resultSet.getString("teacher_id"),
                resultSet.getInt("score"),
                resultSet.getString("comment"),
                LocalDate.parse(resultSet.getString("evaluation_date")));
    }
}