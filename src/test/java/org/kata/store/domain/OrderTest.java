package org.kata.store.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/*
 * TODO: Tests unitarios de Order y de su flujo de estados.
 *
 * Empieza aquí: es la parte sin dependencias, la más fácil para arrancar el ciclo Red -> Green -> Refactor.
 *
 * Ideas de tests (uno por comportamiento, de uno en uno):
 *   - shouldStartInDraftStatus
 *   - shouldMoveFromDraftToProcessed
 *   - shouldNotSkipFromDraftToDispatched
 *   - shouldNotChangeStatusWhenDelivered
 *   - shouldRejectPriceLowerOrEqualThanZero  (prueba con @ParameterizedTest y @ValueSource)
 *
 * Recuerda:
 *   - Patrón AAA: // Arrange, // Act, // Assert.
 *   - Haz un commit en rojo, otro en verde y otro tras refactorizar.
 */
class OrderTest {
    @Test
    void shouldStartInDraftStatus() {
        // Arrange
        long orderId = 1L;
        long userId = 10L;
        double price = 49.99;

        // Act
        Order order = new Order(orderId, userId, price);

        // Assert
        assertEquals(OrderStatus.DRAFT, order.getStatus());
    }

    @Test
    void shouldMoveFromDraftToProcessed() {
        // Arrange
        Order order = new Order(1L, 10L, 49.99);

        // Act
        order.advance();

        // Assert
        assertEquals(OrderStatus.PROCESSED, order.getStatus());
    }

    @Test
    void shouldMoveFromProcessedToDispatched() {
        // Arrange
        Order order = new Order(1L, 10L, 49.99);
        order.advance();

        // Act
        order.advance();

        // Assert
        assertEquals(OrderStatus.DISPATCHED, order.getStatus());
    }

    @Test
    void shouldMoveFromDispatchedToDelivered() {
        // Arrange
        Order order = new Order(1L, 10L, 49.99);
        order.advance();
        order.advance();

        // Act
        order.advance();

        // Assert
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }
}

