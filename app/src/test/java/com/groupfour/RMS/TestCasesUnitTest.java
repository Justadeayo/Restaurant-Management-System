package com.groupfour.RMS;

import com.groupfour.RMS.model.Order;
import com.groupfour.RMS.model.User;
import com.groupfour.RMS.service.OrderService;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

// Test cases from the project document that run without a database (Section 11.2).
class TestCasesUnitTest {

    // TC-07: a quantity of 0 or -2 is rejected. (1.5 never reaches the service: the
    // screens accept whole numbers only, so it is covered by the manual script.)
    @Test void tc07_zeroOrNegativeQuantityIsRejected() {
        OrderService service = new OrderService();
        User cashier = new User(1, "cashier", "hash", User.UserRole.CASHIER, true, null);

        IllegalArgumentException zero = assertThrows(IllegalArgumentException.class,
            () -> service.placeOrder(Map.of(1, 0), "T1", null, Order.OrderType.TABLE, cashier));
        assertEquals("Add at least one item to the order.", zero.getMessage());

        IllegalArgumentException negative = assertThrows(IllegalArgumentException.class,
            () -> service.placeOrder(Map.of(1, -2), "T1", null, Order.OrderType.TABLE, cashier));
        assertEquals("Add at least one item to the order.", negative.getMessage());
    }

    // TC-19: an order that has been paid cannot be cancelled (rule level).
    @Test void tc19_paidOrderCannotBeCancelled() {
        Order paid = new Order();
        paid.setOrderType(Order.OrderType.TABLE);
        paid.setStatus(Order.OrderStatus.PAID);
        assertFalse(paid.canBeCancelled());

        Order completed = new Order();
        completed.setOrderType(Order.OrderType.TABLE);
        completed.setStatus(Order.OrderStatus.COMPLETED);
        assertFalse(completed.canBeCancelled());
    }
}
