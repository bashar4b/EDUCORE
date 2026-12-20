package com.educore.dao;

import com.educore.exception.DuplicateRecordException;
import com.educore.exception.NotFoundException;
import com.educore.model.Exam;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExamDAOImpl implements ExamDAO {

    @Override
    public void add(Exam exam) {
        String sql = "INSERT INTO exams "
                + "(exam_id, class_id, subject_id, title, exam_date, max_score) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, exam.getExamId());
            statement.setString(2, exam.getClassId());
            statement.setString(3, exam.getSubjectId());
            statement.setString(4, exam.getTitle());
            statement.setString(5, exam.getExamDate());
            statement.setDouble(6, exam.getMaxScore());
            statement.executeUpdate();

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE") || e.getMessage().contains("PRIMARY KEY")) {
                throw new DuplicateRecordException("Exam ID already exists: " + exam.getExamId());
            }
            throw new RuntimeException("Cannot add exam", e);
        }
    }

    @Override
    public Exam findById(String examId) {
        String sql = "SELECT * FROM exams WHERE exam_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, examId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return buildExam(resultSet);
            }
            throw new NotFoundException("Exam not found: " + examId);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find exam", e);
        }
    }

    @Override
    public List<Exam> findAll() {
        return queryList("SELECT * FROM exams ORDER BY exam_date", null);
    }

    @Override
    public List<Exam> findByClass(String classId) {
        return queryList("SELECT * FROM exams WHERE class_id = ? ORDER BY exam_date", classId);
    }

    @Override
    public void update(Exam exam) {
        String sql = "UPDATE exams SET class_id = ?, subject_id = ?, title = ?, "
                + "exam_date = ?, max_score = ? WHERE exam_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, exam.getClassId());
            statement.setString(2, exam.getSubjectId());
            statement.setString(3, exam.getTitle());
            statement.setString(4, exam.getExamDate());
            statement.setDouble(5, exam.getMaxScore());
            statement.setString(6, exam.getExamId());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Exam not found: " + exam.getExamId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot update exam", e);
        }
    }

    @Override
    public void delete(String examId) {
        String sql = "DELETE FROM exams WHERE exam_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, examId);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Exam not found: " + examId);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete exam", e);
        }
    }

    private List<Exam> queryList(String sql, String param) {
        List<Exam> list = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (param != null) {
                statement.setString(1, param);
            }
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                list.add(buildExam(resultSet));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load exams", e);
        }
    }

    private Exam buildExam(ResultSet resultSet) throws SQLException {
        return new Exam(
                resultSet.getString("exam_id"),
                resultSet.getString("class_id"),
                resultSet.getString("subject_id"),
                resultSet.getString("title"),
                resultSet.getString("exam_date"),
                resultSet.getDouble("max_score"));
    }
}