package org.kata.store.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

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
    private static final long ORDER_ID = 1L;
    private static final long USER_ID = 10L;
    private static final double VALID_PRICE = 49.99;

    @Test
    void shouldStartInDraftStatus() {
        // Arrange
        long orderId = ORDER_ID;
        long userId = USER_ID;
        double price = VALID_PRICE;

        // Act
        Order order = new Order(orderId, userId, price);

        // Assert
        assertEquals(OrderStatus.DRAFT, order.getStatus());
    }

    @Test
    void shouldMoveFromDraftToProcessed() {
        // Arrange
        Order order = new Order(ORDER_ID, USER_ID, VALID_PRICE);

        // Act
        order.advance();

        // Assert
        assertEquals(OrderStatus.PROCESSED, order.getStatus());
    }

    @Test
    void shouldMoveFromProcessedToDispatched() {
        // Arrange
        Order order = createOrderAfterAdvances(1);

        // Act
        order.advance();

        // Assert
        assertEquals(OrderStatus.DISPATCHED, order.getStatus());
    }

    @Test
    void shouldMoveFromDispatchedToDelivered() {
        // Arrange
        Order order = createOrderAfterAdvances(2);

        // Act
        order.advance();

        // Assert
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void shouldNotSkipFromDraftToDispatched() {
        // Arrange
        Order order = new Order(ORDER_ID, USER_ID, VALID_PRICE);

        // Act
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> order.changeStatus(OrderStatus.DISPATCHED)
        );

        // Assert
        assertTrue(exception.getMessage().contains("DRAFT") && exception.getMessage().contains("DISPATCHED"));
    }

    @Test
    void shouldChangeStatusToValidNextStatus() {
        // Arrange
        Order order = new Order(ORDER_ID, USER_ID, VALID_PRICE);

        // Act
        order.changeStatus(OrderStatus.PROCESSED);

        // Assert
        assertEquals(OrderStatus.PROCESSED, order.getStatus());
    }

    @Test
    void shouldNotChangeStatusWhenDelivered() {
        // Arrange
        Order order = createOrderAfterAdvances(3);

        // Act
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                order::advance
        );

        // Assert
        assertTrue(exception.getMessage().contains("DELIVERED"));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -0.01, -10.0})
    void shouldRejectPriceLowerOrEqualThanZero(double invalidPrice) {
        // Arrange
        long orderId = ORDER_ID;
        long userId = USER_ID;

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Order(orderId, userId, invalidPrice)
        );

        // Assert
        assertTrue(exception.getMessage().toLowerCase().contains("price"));
    }

    private Order createOrderAfterAdvances(int advances) {
        Order order = new Order(ORDER_ID, USER_ID, VALID_PRICE);
        for (int i = 0; i < advances; i++) {
            order.advance();
        }
        return order;
    }

}

