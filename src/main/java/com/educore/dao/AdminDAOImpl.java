package com.educore.dao;

import com.educore.exception.DuplicateRecordException;
import com.educore.exception.NotFoundException;
import com.educore.model.Administrator;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminDAOImpl implements AdminDAO {

    @Override
    public void add(Administrator admin) {
        String sql = "INSERT INTO admins "
                + "(admin_id, first_name, last_name, email, phone) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, admin.getAdminId());
            statement.setString(2, admin.getFirstName());
            statement.setString(3, admin.getLastName());
            statement.setString(4, admin.getEmail());
            statement.setString(5, admin.getPhone());
            statement.executeUpdate();

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE") || e.getMessage().contains("PRIMARY KEY")) {
                throw new DuplicateRecordException("Admin ID already exists: " + admin.getAdminId());
            }
            throw new RuntimeException("Cannot add admin", e);
        }
    }

    @Override
    public Administrator findById(String adminId) {
        String sql = "SELECT * FROM admins WHERE admin_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, adminId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return new Administrator(
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("email"),
                        resultSet.getString("phone"),
                        resultSet.getString("admin_id"));
            }
            throw new NotFoundException("Admin not found: " + adminId);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find admin", e);
        }
    }

    @Override
    public List<Administrator> findAll() {
        String sql = "SELECT * FROM admins";
        List<Administrator> admins = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                admins.add(new Administrator(
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("email"),
                        resultSet.getString("phone"),
                        resultSet.getString("admin_id")));
            }
            return admins;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load admins", e);
        }
    }

    @Override
    public void update(Administrator admin) {
        String sql = "UPDATE admins SET first_name = ?, last_name = ?, "
                + "email = ?, phone = ? WHERE admin_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, admin.getFirstName());
            statement.setString(2, admin.getLastName());
            statement.setString(3, admin.getEmail());
            statement.setString(4, admin.getPhone());
            statement.setString(5, admin.getAdminId());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Admin not found: " + admin.getAdminId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot update admin", e);
        }
    }

    @Override
    public void delete(String adminId) {
        String sql = "DELETE FROM admins WHERE admin_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, adminId);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Admin not found: " + adminId);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete admin", e);
        }
    }
}