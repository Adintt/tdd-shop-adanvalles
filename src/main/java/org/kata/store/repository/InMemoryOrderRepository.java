package org.kata.store.repository;

import org.kata.store.domain.Order;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryOrderRepository implements OrderRepository {

    private final Map<Long, Order> storage = new HashMap<>();

    @Override
    public Optional<Order> findById(long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Order save(Order order) {
        storage.put(order.getId(), order);
        return order;
    }
}