package org.kata.store;

import org.junit.jupiter.api.Test;
import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.domain.User;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.PostgresOrderRepository;
import org.kata.store.repository.PostgresUserRepository;
import org.kata.store.repository.UserRepository;
import org.kata.store.service.OrderService;
import org.kata.store.service.UserService;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertEquals;

/*
 *
 *
 * A diferencia de los tests unitarios, aquí NO se usan mocks: se conectan las piezas reales
 * (servicios + repositorios) y se prueba un flujo completo. Por ejemplo:
 *
 *   dar de alta un usuario -> crear un pedido -> avanzarlo hasta DELIVERED -> comprobar su estado final
 *
 * Opciones:
 *   - Repositorios en memoria (lo mínimo).
 *   - Extra: repositorios con PostgreSQL probados con Testcontainers
 *     (@Testcontainers, @Container y PostgreSQLContainer; las dependencias ya están en el pom.xml).
 *
 * Las clases que terminan en IT las ejecuta maven-failsafe-plugin con `mvn verify`, no con `mvn test`.
 */
@Testcontainers
class OrderRegistryIT {
    private static final long USER_ID = 1L;
    private static final String VALID_NAME = "Pepito";
    private static final String VALID_SURNAME = "García";
    private static final long ORDER_ID = 100L;
    private static final double VALID_PRICE = 49.99;

    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @Test
    void shouldRegisterUserCreateOrderAndAdvanceLifecycle() throws Exception {
        try (Connection connection = POSTGRES.createConnection("")) {
            // Arrange
            UserRepository userRepository = new PostgresUserRepository(connection);
            OrderRepository orderRepository = new PostgresOrderRepository(connection);
            UserService userService = new UserService(userRepository);
            OrderService orderService = new OrderService(orderRepository, userRepository);

            // Act
            User savedUser = userService.save(new User(USER_ID, VALID_NAME, VALID_SURNAME));
            Order createdOrder = orderService.save(new Order(ORDER_ID, savedUser.getId(), VALID_PRICE));
            OrderStatus initialStatus = createdOrder.getStatus();

            orderService.advanceStatus(ORDER_ID);
            orderService.advanceStatus(ORDER_ID);
            Order deliveredOrder = orderService.advanceStatus(ORDER_ID);

            // Assert
            assertEquals(OrderStatus.DRAFT, initialStatus);
            assertEquals(OrderStatus.DELIVERED, deliveredOrder.getStatus());
            assertEquals(OrderStatus.DELIVERED, orderService.findById(ORDER_ID).getStatus());
        }
    }
}
