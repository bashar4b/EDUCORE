package com.educore.dao;

import com.educore.exception.DuplicateRecordException;
import com.educore.exception.NotFoundException;
import com.educore.model.Student;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAOImpl implements StudentDAO {

    @Override
    public void add(Student student) {
        String sql = "INSERT INTO students "
                + "(student_id, first_name, last_name, email, phone, class_name) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, student.getStudentId());
            statement.setString(2, student.getFirstName());
            statement.setString(3, student.getLastName());
            statement.setString(4, student.getEmail());
            statement.setString(5, student.getPhone());
            statement.setString(6, student.getClassName());
            statement.executeUpdate();

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE") || e.getMessage().contains("PRIMARY KEY")) {
                throw new DuplicateRecordException("Student ID already exists: " + student.getStudentId());
            }
            throw new RuntimeException("Cannot add student", e);
        }
    }

    @Override
    public Student findById(String studentId) {
        String sql = "SELECT * FROM students WHERE student_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, studentId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return new Student(
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("email"),
                        resultSet.getString("phone"),
                        resultSet.getString("student_id"),
                        resultSet.getString("class_name"));
            }
            throw new NotFoundException("Student not found: " + studentId);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find student", e);
        }
    }

    @Override
    public List<Student> findAll() {
        String sql = "SELECT * FROM students";
        List<Student> students = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Student student = new Student(
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("email"),
                        resultSet.getString("phone"),
                        resultSet.getString("student_id"),
                        resultSet.getString("class_name"));
                students.add(student);
            }
            return students;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load students", e);
        }
    }

    @Override
    public void update(Student student) {
        String sql = "UPDATE students SET first_name = ?, last_name = ?, "
                + "email = ?, phone = ?, class_name = ? WHERE student_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, student.getFirstName());
            statement.setString(2, student.getLastName());
            statement.setString(3, student.getEmail());
            statement.setString(4, student.getPhone());
            statement.setString(5, student.getClassName());
            statement.setString(6, student.getStudentId());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Student not found: " + student.getStudentId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot update student", e);
        }
    }

    @Override
    public void delete(String studentId) {
        String sql = "DELETE FROM students WHERE student_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, studentId);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Student not found: " + studentId);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete student", e);
        }
    }
}