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

    public PostgresOrderRepository(Connection connection) throws SQLException {
        this.connection = connection;
        try (Statement st = connection.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS orders (id BIGINT PRIMARY KEY, user_id BIGINT REFERENCES users(id), price DOUBLE PRECISION, status VARCHAR(50))");
        }
    }

    @Override
    public Optional<Order> findById(long id) {
        try (PreparedStatement ps = connection.prepareStatement("SELECT id, user_id, price, status FROM orders WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Order(
                        rs.getLong("id"),
                        rs.getLong("user_id"),
                        rs.getDouble("price"),
                        OrderStatus.valueOf(rs.getString("status"))
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Order save(Order order) {
        String sql = "INSERT INTO orders (id, user_id, price, status) VALUES (?, ?, ?, ?) ON CONFLICT (id) DO UPDATE SET user_id = EXCLUDED.user_id, price = EXCLUDED.price, status = EXCLUDED.status";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, order.getId());
            ps.setLong(2, order.getUserId());
            ps.setDouble(3, order.getPrice());
            ps.setString(4, order.getStatus().name());
            ps.executeUpdate();
            return order;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}