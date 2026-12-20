package com.educore.dao;

import com.educore.exception.DuplicateRecordException;
import com.educore.exception.NotFoundException;
import com.educore.model.Parent;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ParentDAOImpl implements ParentDAO {

    @Override
    public void add(Parent parent) {
        String sql = "INSERT INTO parents "
                + "(parent_id, first_name, last_name, email, phone) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, parent.getParentId());
            statement.setString(2, parent.getFirstName());
            statement.setString(3, parent.getLastName());
            statement.setString(4, parent.getEmail());
            statement.setString(5, parent.getPhone());
            statement.executeUpdate();

            saveChildren(connection, parent);

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE") || e.getMessage().contains("PRIMARY KEY")) {
                throw new DuplicateRecordException("Parent ID already exists: " + parent.getParentId());
            }
            throw new RuntimeException("Cannot add parent", e);
        }
    }

    @Override
    public Parent findById(String parentId) {
        String sql = "SELECT * FROM parents WHERE parent_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, parentId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                Parent parent = new Parent(
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("email"),
                        resultSet.getString("phone"),
                        resultSet.getString("parent_id"));
                loadChildren(connection, parent);
                return parent;
            }
            throw new NotFoundException("Parent not found: " + parentId);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find parent", e);
        }
    }

    @Override
    public List<Parent> findAll() {
        String sql = "SELECT parent_id FROM parents";
        List<String> ids = new ArrayList<>();
        List<Parent> parents = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                ids.add(resultSet.getString("parent_id"));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load parents", e);
        }

        for (String id : ids) {
            parents.add(findById(id));
        }
        return parents;
    }

    @Override
    public void update(Parent parent) {
        String sql = "UPDATE parents SET first_name = ?, last_name = ?, "
                + "email = ?, phone = ? WHERE parent_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, parent.getFirstName());
            statement.setString(2, parent.getLastName());
            statement.setString(3, parent.getEmail());
            statement.setString(4, parent.getPhone());
            statement.setString(5, parent.getParentId());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Parent not found: " + parent.getParentId());
            }

            deleteChildren(connection, parent.getParentId());
            saveChildren(connection, parent);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot update parent", e);
        }
    }

    @Override
    public void delete(String parentId) {
        String sql = "DELETE FROM parents WHERE parent_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            deleteChildren(connection, parentId);

            statement.setString(1, parentId);
            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Parent not found: " + parentId);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete parent", e);
        }
    }

    private void saveChildren(Connection connection, Parent parent) throws SQLException {
        String sql = "INSERT INTO parent_students (parent_id, student_id) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (String studentId : parent.getStudentIds()) {
                statement.setString(1, parent.getParentId());
                statement.setString(2, studentId);
                statement.executeUpdate();
            }
        }
    }

    private void loadChildren(Connection connection, Parent parent) throws SQLException {
        String sql = "SELECT student_id FROM parent_students WHERE parent_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, parent.getParentId());
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                parent.addStudentId(resultSet.getString("student_id"));
            }
        }
    }

    private void deleteChildren(Connection connection, String parentId) throws SQLException {
        String sql = "DELETE FROM parent_students WHERE parent_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, parentId);
            statement.executeUpdate();
        }
    }
}