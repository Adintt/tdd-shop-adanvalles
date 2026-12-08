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
    private final UserRepository userRepository = new InMemoryUserRepository();
    private final OrderRepository orderRepository = new InMemoryOrderRepository();
    private final UserService userService = new UserService(userRepository);
    private final OrderService orderService = new OrderService(orderRepository, userRepository);

    private long currentOrderId = 100L;

    @Given("un usuario con id {long} llamado {string} {string}")
    public void givenUser(long id, String name, String surname) {
        userService.save(new User(id, name, surname));
    }

    @When("el usuario {long} crea un pedido de {double} euros")
    public void whenUserCreatesOrder(long userId, double price) {
        orderService.save(new Order(currentOrderId, userId, price));
    }

    @Given("un pedido en estado {string}")
    public void givenOrderInStatus(String status) {
        userService.save(new User(1L, "Ana", "García"));
        orderService.save(new Order(currentOrderId, 1L, 50.0));
        OrderStatus target = OrderStatus.valueOf(status);
        while (orderService.findById(currentOrderId).getStatus() != target) {
            orderService.advanceStatus(currentOrderId);
        }
    }

    @When("avanzo el pedido")
    public void whenAdvanceOrder() {
        orderService.advanceStatus(currentOrderId);
    }

    @Then("el pedido está en estado {string}")
    public void thenOrderHasStatus(String expectedStatus) {
        Order order = orderService.findById(currentOrderId);
        assertEquals(OrderStatus.valueOf(expectedStatus), order.getStatus());
    }
}
