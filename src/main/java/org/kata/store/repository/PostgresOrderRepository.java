package org.kata.store.repository;

import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class PostgresOrderRepository implements OrderRepository {

    private final Connection connection;

    public PostgresOrderRepository(Connection connection) {
        this.connection = connection;
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = """
                CREATE TABLE IF NOT EXISTS orders (
                    id BIGINT PRIMARY KEY,
                    user_id BIGINT NOT NULL REFERENCES users(id),
                    price DOUBLE PRECISION NOT NULL,
                    status VARCHAR(50) NOT NULL
                )
                """;
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize orders table", e);
        }
    }

    @Override
    public Optional<Order> findById(long id) {
        String sql = "SELECT id, user_id, price, status FROM orders WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Order(
                        resultSet.getLong("id"),
                        resultSet.getLong("user_id"),
                        resultSet.getDouble("price"),
                        OrderStatus.valueOf(resultSet.getString("status"))
                ));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find order with id " + id, e);
        }
    }

    @Override
    public Order save(Order order) {
        String sql = """
                INSERT INTO orders (id, user_id, price, status)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET
                    user_id = EXCLUDED.user_id,
                    price = EXCLUDED.price,
                    status = EXCLUDED.status
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, order.getId());
            statement.setLong(2, order.getUserId());
            statement.setDouble(3, order.getPrice());
            statement.setString(4, order.getStatus().name());
            statement.executeUpdate();
            return order;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save order with id " + order.getId(), e);
        }
    }
}