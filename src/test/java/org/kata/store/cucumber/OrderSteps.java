package org.kata.store.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.domain.User;
import org.kata.store.repository.InMemoryOrderRepository;
import org.kata.store.repository.InMemoryUserRepository;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;
import org.kata.store.service.OrderService;
import org.kata.store.service.UserService;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class OrderSteps {
    private static final long DEFAULT_USER_ID = 1L;
    private static final String DEFAULT_NAME = "Pepito";
    private static final String DEFAULT_SURNAME = "García";
    private static final long DEFAULT_ORDER_ID = 100L;
    private static final double DEFAULT_PRICE = 50.0;

    private final UserRepository userRepository = new InMemoryUserRepository();
    private final OrderRepository orderRepository = new InMemoryOrderRepository();
    private final UserService userService = new UserService(userRepository);
    private final OrderService orderService = new OrderService(orderRepository, userRepository);

    @Given("un usuario con id {long} llamado {string} {string}")
    public void givenUser(long id, String name, String surname) {
        userService.save(new User(id, name, surname));
    }

    @When("el usuario {long} crea un pedido de {double} euros")
    public void whenUserCreatesOrder(long userId, double price) {
        orderService.save(new Order(DEFAULT_ORDER_ID, userId, price));
    }

    @Given("un pedido en estado {string}")
    public void givenOrderInStatus(String status) {
        userService.save(new User(DEFAULT_USER_ID, DEFAULT_NAME, DEFAULT_SURNAME));
        orderService.save(new Order(DEFAULT_ORDER_ID, DEFAULT_USER_ID, DEFAULT_PRICE));
        OrderStatus target = OrderStatus.valueOf(status);
        while (orderService.findById(DEFAULT_ORDER_ID).getStatus() != target) {
            orderService.advanceStatus(DEFAULT_ORDER_ID);
        }
    }

    @When("avanzo el pedido")
    public void whenAdvanceOrder() {
        orderService.advanceStatus(DEFAULT_ORDER_ID);
    }

    @Then("el pedido está en estado {string}")
    public void thenOrderHasStatus(String expectedStatus) {
        Order order = orderService.findById(DEFAULT_ORDER_ID);
        assertEquals(OrderStatus.valueOf(expectedStatus), order.getStatus());
    }
}
