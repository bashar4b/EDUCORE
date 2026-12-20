package com.educore.dao;

import com.educore.exception.NotFoundException;
import com.educore.model.Notification;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAOImpl implements NotificationDAO {

    @Override
    public void add(Notification notification) {
        String sql = "INSERT INTO notifications (parent_id, message, created_at, is_read) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, notification.getParentId());
            statement.setString(2, notification.getMessage());
            statement.setString(3, notification.getCreatedAt().toString());
            statement.setInt(4, notification.isRead() ? 1 : 0);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    notification.setId(keys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot add notification", e);
        }
    }

    @Override
    public Notification findById(int id) {
        String sql = "SELECT * FROM notifications WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return mapRow(resultSet);
            }
            throw new NotFoundException("Notification not found: " + id);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find notification", e);
        }
    }

    @Override
    public List<Notification> findByParentId(String parentId) {
        String sql = "SELECT * FROM notifications WHERE parent_id = ? "
                + "ORDER BY created_at DESC";
        List<Notification> list = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, parentId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                list.add(mapRow(resultSet));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load notifications", e);
        }
    }

    @Override
    public List<Notification> findUnreadByParentId(String parentId) {
        String sql = "SELECT * FROM notifications WHERE parent_id = ? AND is_read = 0 "
                + "ORDER BY created_at DESC";
        List<Notification> list = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, parentId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                list.add(mapRow(resultSet));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load unread notifications", e);
        }
    }

    @Override
    public void markAsRead(int id) {
        String sql = "UPDATE notifications SET is_read = 1 WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Notification not found: " + id);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot mark notification as read", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM notifications WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Notification not found: " + id);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete notification", e);
        }
    }

    // يحوّل صف واحد من الجدول إلى كائن Notification
    private Notification mapRow(ResultSet resultSet) throws SQLException {
        return new Notification(
                resultSet.getInt("id"),
                resultSet.getString("parent_id"),
                resultSet.getString("message"),
                LocalDateTime.parse(resultSet.getString("created_at")),
                resultSet.getInt("is_read") == 1);
    }
}