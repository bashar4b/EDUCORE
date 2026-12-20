package com.educore.dao;

import com.educore.exception.DuplicateRecordException;
import com.educore.exception.NotFoundException;
import com.educore.model.UserAccount;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UserAccountDAOImpl implements UserAccountDAO {

    @Override
    public void add(UserAccount account) {
        String sql = "INSERT INTO user_accounts (username, password_hash, role, person_id) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, account.getUsername());
            statement.setString(2, account.getPasswordHash());
            statement.setString(3, account.getRole());
            statement.setString(4, account.getPersonId());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    account.setId(keys.getInt(1));
                }
            }

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) {
                throw new DuplicateRecordException("Username already exists: " + account.getUsername());
            }
            throw new RuntimeException("Cannot add account", e);
        }
    }

    @Override
    public UserAccount findById(int id) {
        String sql = "SELECT * FROM user_accounts WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return buildAccount(resultSet);
            }
            throw new NotFoundException("Account not found: " + id);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find account", e);
        }
    }

    @Override
    public UserAccount findByUsername(String username) {
        String sql = "SELECT * FROM user_accounts WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return buildAccount(resultSet);
            }
            throw new NotFoundException("Account not found: " + username);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find account", e);
        }
    }

    @Override
    public List<UserAccount> findAll() {
        String sql = "SELECT * FROM user_accounts";
        List<UserAccount> accounts = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                accounts.add(buildAccount(resultSet));
            }
            return accounts;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load accounts", e);
        }
    }

    @Override
    public void update(UserAccount account) {
        String sql = "UPDATE user_accounts SET username = ?, password_hash = ?, "
                + "role = ?, person_id = ? WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, account.getUsername());
            statement.setString(2, account.getPasswordHash());
            statement.setString(3, account.getRole());
            statement.setString(4, account.getPersonId());
            statement.setInt(5, account.getId());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Account not found: " + account.getId());
            }

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) {
                throw new DuplicateRecordException("Username already exists: " + account.getUsername());
            }
            throw new RuntimeException("Cannot update account", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM user_accounts WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Account not found: " + id);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete account", e);
        }
    }

    private UserAccount buildAccount(ResultSet resultSet) throws SQLException {
        return new UserAccount(
                resultSet.getInt("id"),
                resultSet.getString("username"),
                resultSet.getString("password_hash"),
                resultSet.getString("role"),
                resultSet.getString("person_id"));
    }
}