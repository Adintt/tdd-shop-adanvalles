package org.kata.store.repository;

import org.kata.store.domain.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class PostgresUserRepository implements UserRepository {

    private final Connection connection;

    public PostgresUserRepository(Connection connection) {
        this.connection = connection;
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = """
                CREATE TABLE IF NOT EXISTS users (
                    id BIGINT PRIMARY KEY,
                    name VARCHAR(255) NOT NULL,
                    surname VARCHAR(255) NOT NULL
                )
                """;
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize users table", e);
        }
    }

    @Override
    public boolean existsById(long id) {
        String sql = "SELECT 1 FROM users WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to check user existence for id " + id, e);
        }
    }

    @Override
    public Optional<User> findById(long id) {
        String sql = "SELECT id, name, surname FROM users WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(new User(
                        resultSet.getLong("id"),
                        resultSet.getString("name"),
                        resultSet.getString("surname")
                ));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find user with id " + id, e);
        }
    }

    @Override
    public User save(User user) {
        String sql = """
                INSERT INTO users (id, name, surname)
                VALUES (?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET
                    name = EXCLUDED.name,
                    surname = EXCLUDED.surname
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, user.getId());
            statement.setString(2, user.getName());
            statement.setString(3, user.getSurname());
            statement.executeUpdate();
            return user;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save user with id " + user.getId(), e);
        }
    }
}