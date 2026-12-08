package org.kata.store.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.domain.User;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 *
 *
 * UserRepository y OrderRepository son dependencias: se sustituyen por dobles de prueba.
 *
 * Ideas de tests:
 *   - shouldCreateOrderInDraftForExistingUser      -> stub del usuario existente + verify del save
 *   - shouldRejectOrderForUnknownUser              -> stub: existe = false + assertThrows
 *   - shouldNotSaveOrderWhenUserDoesNotExist       -> verify(orderRepository, never()).save(any())
 *   - shouldRejectOrderWithInvalidPrice
 *   - shouldAdvanceOrderToNextStatus
 *   - shouldRejectInvalidStatusTransition
 *
 * Recuerda la diferencia:
 *   - Stub: la dependencia devuelve un valor fijo y compruebas el resultado (estado).
 *   - Mock: compruebas con verify que el servicio llamó a la dependencia (comportamiento).
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    private static final long ORDER_ID = 1L;
    private static final long USER_ID = 10L;
    private static final double VALID_PRICE = 49.99;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void shouldSaveNewOrder() {
        // Arrange
        Order order = createValidOrder();
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(orderRepository.save(order)).thenReturn(order);

        // Act
        Order savedOrder = orderService.save(order);

        // Assert
        assertEquals(order, savedOrder);
        verify(userRepository).existsById(USER_ID);
        verify(orderRepository).save(order);
    }

    @Test
    void shouldRejectOrderWhenUserDoesNotExist() {
        // Arrange
        Order order = createValidOrder();
        when(userRepository.existsById(USER_ID)).thenReturn(false);

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.save(order)
        );

        // Assert
        assertTrue(exception.getMessage().contains(String.valueOf(USER_ID)));
        verify(userRepository).existsById(USER_ID);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldRejectNullOrderWhenSaving() {
        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.save(null)
        );

        // Assert
        assertTrue(exception.getMessage().toLowerCase().contains("order"));
        verifyNoInteractions(userRepository, orderRepository);
    }

    @Test
    void shouldFindOrderById() {
        // Arrange
        Order expectedOrder = createValidOrder();
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(expectedOrder));

        // Act
        Order foundOrder = orderService.findById(ORDER_ID);

        // Assert
        assertEquals(expectedOrder, foundOrder);
        verify(orderRepository).findById(ORDER_ID);
    }

    @Test
    void shouldThrowExceptionWhenOrderNotFoundById() {
        // Arrange
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.findById(ORDER_ID)
        );

        // Assert
        assertTrue(exception.getMessage().contains(String.valueOf(ORDER_ID)));
        verify(orderRepository).findById(ORDER_ID);
    }

    @Test
    void shouldAdvanceOrderStatus() {
        // Arrange
        Order order = createValidOrder();
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);

        // Act
        Order updatedOrder = orderService.advanceStatus(ORDER_ID);

        // Assert
        assertEquals(OrderStatus.PROCESSED, updatedOrder.getStatus());
        verify(orderRepository).findById(ORDER_ID);
        verify(orderRepository).save(order);
    }

    @Test
    void shouldNotSaveOrderWhenAdvanceFailsOnDeliveredOrder() {
        // Arrange
        Order deliveredOrder = createDeliveredOrder();
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(deliveredOrder));

        // Act
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> orderService.advanceStatus(ORDER_ID)
        );

        // Assert
        assertTrue(exception.getMessage().contains("DELIVERED"));
        verify(orderRepository).findById(ORDER_ID);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldChangeOrderStatus() {
        // Arrange
        Order order = createValidOrder();
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);

        // Act
        Order updatedOrder = orderService.changeStatus(ORDER_ID, OrderStatus.PROCESSED);

        // Assert
        assertEquals(OrderStatus.PROCESSED, updatedOrder.getStatus());
        verify(orderRepository).findById(ORDER_ID);
        verify(orderRepository).save(order);
    }

    private Order createValidOrder() {
        return new Order(ORDER_ID, USER_ID, VALID_PRICE);
    }

    private Order createDeliveredOrder() {
        Order order = createValidOrder();
        order.advance();
        order.advance();
        order.advance();
        return order;
    }
}
