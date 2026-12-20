package com.educore.dao;

import com.educore.exception.DuplicateRecordException;
import com.educore.exception.NotFoundException;
import com.educore.model.Grade;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GradeDAOImpl implements GradeDAO {

    @Override
    public void add(Grade grade) {
        String sql = "INSERT INTO grades (grade_id, exam_id, student_id, score) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, grade.getGradeId());
            statement.setString(2, grade.getExamId());
            statement.setString(3, grade.getStudentId());
            statement.setDouble(4, grade.getScore());
            statement.executeUpdate();

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE") || e.getMessage().contains("PRIMARY KEY")) {
                throw new DuplicateRecordException("Grade already exists (same ID, or this student already has a grade in this exam): "
                        + grade.getGradeId());
            }
            throw new RuntimeException("Cannot add grade", e);
        }
    }

    @Override
    public Grade findById(String gradeId) {
        String sql = "SELECT * FROM grades WHERE grade_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, gradeId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return buildGrade(resultSet);
            }
            throw new NotFoundException("Grade not found: " + gradeId);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find grade", e);
        }
    }

    @Override
    public List<Grade> findAll() {
        return queryList("SELECT * FROM grades", null);
    }

    @Override
    public List<Grade> findByStudent(String studentId) {
        return queryList("SELECT * FROM grades WHERE student_id = ?", studentId);
    }

    @Override
    public List<Grade> findByExam(String examId) {
        return queryList("SELECT * FROM grades WHERE exam_id = ?", examId);
    }

    @Override
    public void update(Grade grade) {
        String sql = "UPDATE grades SET exam_id = ?, student_id = ?, score = ? WHERE grade_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, grade.getExamId());
            statement.setString(2, grade.getStudentId());
            statement.setDouble(3, grade.getScore());
            statement.setString(4, grade.getGradeId());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Grade not found: " + grade.getGradeId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot update grade", e);
        }
    }

    @Override
    public void delete(String gradeId) {
        String sql = "DELETE FROM grades WHERE grade_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, gradeId);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Grade not found: " + gradeId);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete grade", e);
        }
    }

    private List<Grade> queryList(String sql, String param) {
        List<Grade> list = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (param != null) {
                statement.setString(1, param);
            }
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                list.add(buildGrade(resultSet));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load grades", e);
        }
    }

    private Grade buildGrade(ResultSet resultSet) throws SQLException {
        return new Grade(
                resultSet.getString("grade_id"),
                resultSet.getString("exam_id"),
                resultSet.getString("student_id"),
                resultSet.getDouble("score"));
    }
}