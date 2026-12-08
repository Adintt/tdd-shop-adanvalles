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
    private static final long ORDER_ID = 1L;
    private static final long USER_ID = 10L;
    private static final double VALID_PRICE = 49.99;

    @Test
    void shouldStartInDraftStatus() {
        // Arrange -> Lo dejo comentado
        //  long orderId = ORDER_ID;
        //   long userId = USER_ID;
        //   double price = VALID_PRICE;

        // Act
        Order order = new Order(ORDER_ID,USER_ID,VALID_PRICE);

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
        Order order = new Order(ORDER_ID, USER_ID, VALID_PRICE);
        order.advance();

        // Act
        order.advance();

        // Assert
        assertEquals(OrderStatus.DISPATCHED, order.getStatus());
    }

    @Test
    void shouldMoveFromDispatchedToDelivered() {
        // Arrange
        Order order = new Order(ORDER_ID, USER_ID, VALID_PRICE);
        order.advance();
        order.advance();

        // Act
        order.advance();

        // Assert
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }
}

