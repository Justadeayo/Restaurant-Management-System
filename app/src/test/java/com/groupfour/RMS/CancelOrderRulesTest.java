package com.groupfour.RMS;

import com.groupfour.RMS.model.User;
import com.groupfour.RMS.model.User.UserRole;
import com.groupfour.RMS.service.OrderService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

// These checks run before any database call, so they need no MySQL connection.
class CancelOrderRulesTest {

    private final OrderService service = new OrderService();

    private static User user(UserRole role) {
        return new User(1, "tester", "hash", role, true, LocalDateTime.now());
    }

    @Test void customersCannotCancelOrders() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> service.cancelOrder(1, "changed mind", user(UserRole.CUSTOMER)));
        assertEquals("Only the manager or a cashier can cancel an order", ex.getMessage());
    }

    @Test void kitchenAndRiderCannotCancelOrders() {
        assertThrows(IllegalArgumentException.class,
            () -> service.cancelOrder(1, "changed mind", user(UserRole.KITCHEN)));
        assertThrows(IllegalArgumentException.class,
            () -> service.cancelOrder(1, "changed mind", user(UserRole.RIDER)));
    }

    @Test void reasonIsRequired() {
        IllegalArgumentException blank = assertThrows(IllegalArgumentException.class,
            () -> service.cancelOrder(1, "   ", user(UserRole.CASHIER)));
        assertEquals("Give a reason for cancelling the order", blank.getMessage());

        assertThrows(IllegalArgumentException.class,
            () -> service.cancelOrder(1, null, user(UserRole.MANAGER)));
    }

    @Test void reasonIsLimitedTo255Characters() {
        String tooLong = "x".repeat(256);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> service.cancelOrder(1, tooLong, user(UserRole.CASHIER)));
        assertEquals("The reason must be 255 characters or fewer", ex.getMessage());
    }
}
