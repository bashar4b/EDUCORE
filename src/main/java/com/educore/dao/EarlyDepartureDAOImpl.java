package com.educore.dao;

import com.educore.exception.NotFoundException;
import com.educore.model.EarlyDeparture;
import com.educore.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EarlyDepartureDAOImpl implements EarlyDepartureDAO {

    @Override
    public void add(EarlyDeparture earlyDeparture) {
        String sql = "INSERT INTO early_departures "
                + "(student_id, reason, departure_time, status) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, earlyDeparture.getStudentId());
            statement.setString(2, earlyDeparture.getReason());
            statement.setString(3, earlyDeparture.getDepartureTime().toString());
            statement.setString(4, earlyDeparture.getStatus());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    earlyDeparture.setId(keys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot add early departure", e);
        }
    }

    @Override
    public EarlyDeparture findById(int id) {
        String sql = "SELECT * FROM early_departures WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return mapRow(resultSet);
            }
            throw new NotFoundException("Early departure not found: " + id);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot find early departure", e);
        }
    }

    @Override
    public List<EarlyDeparture> findAll() {
        String sql = "SELECT * FROM early_departures ORDER BY departure_time DESC";
        List<EarlyDeparture> list = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                list.add(mapRow(resultSet));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load early departures", e);
        }
    }

    @Override
    public List<EarlyDeparture> findByStudentId(String studentId) {
        String sql = "SELECT * FROM early_departures WHERE student_id = ? "
                + "ORDER BY departure_time DESC";
        List<EarlyDeparture> list = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, studentId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                list.add(mapRow(resultSet));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load early departures for student", e);
        }
    }

    @Override
    public List<EarlyDeparture> findByStatus(String status) {
        String sql = "SELECT * FROM early_departures WHERE status = ? "
                + "ORDER BY departure_time DESC";
        List<EarlyDeparture> list = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                list.add(mapRow(resultSet));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot load early departures by status", e);
        }
    }

    @Override
    public void update(EarlyDeparture earlyDeparture) {
        String sql = "UPDATE early_departures SET student_id = ?, reason = ?, "
                + "departure_time = ?, status = ? WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, earlyDeparture.getStudentId());
            statement.setString(2, earlyDeparture.getReason());
            statement.setString(3, earlyDeparture.getDepartureTime().toString());
            statement.setString(4, earlyDeparture.getStatus());
            statement.setInt(5, earlyDeparture.getId());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Early departure not found: " + earlyDeparture.getId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot update early departure", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM early_departures WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new NotFoundException("Early departure not found: " + id);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete early departure", e);
        }
    }

    // يحوّل صف واحد من الجدول إلى كائن EarlyDeparture
    private EarlyDeparture mapRow(ResultSet resultSet) throws SQLException {
        return new EarlyDeparture(
                resultSet.getInt("id"),
                resultSet.getString("student_id"),
                resultSet.getString("reason"),
                LocalDateTime.parse(resultSet.getString("departure_time")),
                resultSet.getString("status"));
    }
}