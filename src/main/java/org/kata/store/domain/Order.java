package org.kata.store.domain;

/*
 *
 *
 * Datos: id de pedido, id de usuario, estado (OrderStatus) y precio.
 *
 * Requisitos (escribe primero el test de cada uno):
 *   - Un pedido nuevo empieza en estado DRAFT.
 *   - El precio tiene que ser mayor que 0.
 *   - Cambia de estado siguiendo el flujo descrito en OrderStatus.
 *
 * Pista: para el precio, piensa en los casos límite (0, negativo, decimales).
 * Un @ParameterizedTest te ahorra repetir tests casi iguales.
 */
public class Order {
    private final long id;
    private final long userId;
    private final double price;
    private OrderStatus status;

    public Order(long id, long userId, double price) {
        this(id, userId, price, OrderStatus.DRAFT);
    }

    public Order(long id, long userId, double price, OrderStatus status) {
        if (price <= 0) {
            throw new IllegalArgumentException("Order price must be greater than zero");
        }
        this.id = id;
        this.userId = userId;
        this.price = price;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public double getPrice() {
        return price;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void advance() {
        this.status = this.status.next();
    }

    public void changeStatus(OrderStatus newStatus) {
        if (!this.status.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                    "Cannot transition order from " + this.status + " to " + newStatus
            );
        }
        this.status = newStatus;
    }
}
