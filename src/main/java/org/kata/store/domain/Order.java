package org.kata.store.domain;

/*
 * TODO: Pedido de la tienda.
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
    private OrderStatus status;

    public Order(long id, long userId, double price) {
        this.status = OrderStatus.DRAFT;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void advance() {
        if (this.status == OrderStatus.DRAFT) {
            this.status = OrderStatus.PROCESSED;
        } else if (this.status == OrderStatus.PROCESSED) {
            this.status = OrderStatus.DISPATCHED;
        } else {
            this.status = OrderStatus.DELIVERED;
        }
    }
}
