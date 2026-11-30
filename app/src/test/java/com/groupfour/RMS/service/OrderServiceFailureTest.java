package com.groupfour.RMS.service;

import com.groupfour.RMS.dao.MenuItemDAO;
import com.groupfour.RMS.dao.OrderDAO;
import com.groupfour.RMS.dao.PaymentDAO;
import com.groupfour.RMS.model.MenuItem;
import com.groupfour.RMS.model.Order;
import com.groupfour.RMS.model.OrderItem;
import com.groupfour.RMS.model.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceFailureTest {

    private final MenuItem dish = new MenuItem(1, "Jollof", "Main",
            new BigDecimal("1200"), 10, 2, true, null);
    private final User manager = new User(1, "manager", "",
            User.UserRole.MANAGER, true, null);

    private OrderService serviceWithFailingInsert() {
        OrderDAO failingOrders = new OrderDAO() {
            @Override
            public int createOrder(Order order) {
                return -1;
            }
        };
        MenuItemDAO menuItems = new MenuItemDAO() {
            @Override
            public MenuItem getMenuItemById(int id) {
                return dish;
            }
        };
        return new OrderService(failingOrders, menuItems, new PaymentDAO());
    }

    @Test
    void failedInsertThrowsInsteadOfReturningMinusOne() {
        Order order = new Order();
        order.setOrderType(Order.OrderType.TABLE);
        order.setTableNumber("T1");
        order.addOrderItem(new OrderItem(1, "Jollof", 2, dish.getPrice()));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> serviceWithFailingInsert().createOrder(order, manager));

        assertTrue(error.getMessage().contains("could not be saved"));
    }

    @Test
    void placeOrderPropagatesTheFailure() {
        assertThrows(IllegalStateException.class, () -> serviceWithFailingInsert()
                .placeOrder(Map.of(1, 2), "T1", null, Order.OrderType.TABLE, manager));
    }
}
