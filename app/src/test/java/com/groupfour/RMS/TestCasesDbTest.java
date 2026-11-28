package com.groupfour.RMS;

import com.groupfour.RMS.config.DBConfig;
import com.groupfour.RMS.dao.MenuItemDAO;
import com.groupfour.RMS.dao.UserDAO;
import com.groupfour.RMS.model.MenuItem;
import com.groupfour.RMS.model.Order;
import com.groupfour.RMS.model.Payment;
import com.groupfour.RMS.model.User;
import com.groupfour.RMS.service.AuthService;
import com.groupfour.RMS.service.OrderService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

// Database test cases from the project document (Section 11.2). Skipped unless
// RMS_TEST_DB_URL is set. TC-11 and TC-12 need a failure injected into a live
// database, so they are run by hand from docs/test-cases.md.
class TestCasesDbTest {

    private final OrderService orders = new OrderService();
    private final MenuItemDAO menuItems = new MenuItemDAO();

    @BeforeAll
    static void requireTestDatabase() {
        assumeTrue(TestDb.available(), "Set RMS_TEST_DB_URL to run the database test cases");
    }

    private int newMenuItem(String name, int stock, String price) {
        MenuItem item = new MenuItem(0, name, "Test", new BigDecimal(price), stock, 1, true, LocalDateTime.now());
        assertTrue(menuItems.addMenuItem(item), "could not create test menu item");
        try {
            return TestDb.menuItemId(name);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    // TC-01: correct details open the role's screens.
    @Test void tc01_loginWithCorrectDetails() throws SQLException {
        String name = TestDb.unique("cashier");
        new UserDAO().createUser(name, TestDb.PASSWORD, User.UserRole.CASHIER);
        AuthService auth = new AuthService();
        assertTrue(auth.login(name, TestDb.PASSWORD));
        assertEquals(User.UserRole.CASHIER, auth.getCurrentUser().getRole());
    }

    // TC-02: a wrong password is refused.
    @Test void tc02_loginWithWrongPassword() throws SQLException {
        String name = TestDb.unique("cashier");
        new UserDAO().createUser(name, TestDb.PASSWORD, User.UserRole.CASHIER);
        assertFalse(new AuthService().login(name, "not-the-password"));
    }

    // TC-03: an inactive account is refused even with the right password.
    @Test void tc03_inactiveAccountCannotLogIn() throws SQLException {
        User user = TestDb.createUser("CASHIER");
        new UserDAO().updateUserStatus(user.getId(), false);
        assertFalse(new AuthService().login(user.getUsername(), TestDb.PASSWORD));
    }

    // TC-06: an item whose name already exists is rejected.
    @Test void tc06_duplicateItemNameIsRejected() {
        String name = TestDb.unique("Jollof");
        newMenuItem(name, 5, "1000.00");
        MenuItem duplicate = new MenuItem(0, name.toUpperCase(), "Test", new BigDecimal("900.00"), 5, 1, true, LocalDateTime.now());
        assertFalse(menuItems.addMenuItem(duplicate));
        assertTrue(menuItems.nameTaken(name, 0));
    }

    // TC-08: ordering more than the stock is refused and the stock on hand is stated.
    @Test void tc08_orderMoreThanStockIsRefused() throws SQLException {
        String name = TestDb.unique("Rice");
        int id = newMenuItem(name, 2, "500.00");
        User cashier = TestDb.createUser("CASHIER");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> orders.placeOrder(Map.of(id, 3), "T1", null, Order.OrderType.TABLE, cashier));
        assertTrue(ex.getMessage().startsWith("Insufficient stock"));
    }

    // TC-09: paying a confirmed table order by cash saves the payment and reduces stock once.
    @Test void tc09_cashPaymentCompletesOrderAndReducesStockOnce() throws SQLException {
        String name = TestDb.unique("Chicken");
        int id = newMenuItem(name, 10, "2000.00");
        User manager = TestDb.createUser("MANAGER");
        int orderId = orders.placeOrder(Map.of(id, 2), "T9", null, Order.OrderType.TABLE, manager);
        orders.advanceStatus(orderId, manager);
        orders.advanceStatus(orderId, manager);

        assertTrue(orders.processPayment(orderId, Payment.PaymentMethod.CASH, manager));

        // The table order moves straight to COMPLETED on payment (see Order.nextStatus and the payment rules).
        assertEquals("COMPLETED", TestDb.scalarString("SELECT status FROM orders WHERE id = ?", orderId));
        assertEquals(1, TestDb.scalarInt("SELECT COUNT(*) FROM payments WHERE order_id = ?", orderId));
        assertEquals(8, TestDb.scalarInt("SELECT stock_quantity FROM menu_items WHERE id = ?", id));
    }

    // TC-10: paying the same order a second time is refused, with no second record and no stock change.
    @Test void tc10_secondPaymentIsRefused() throws SQLException {
        String name = TestDb.unique("Fish");
        int id = newMenuItem(name, 10, "1500.00");
        User manager = TestDb.createUser("MANAGER");
        int orderId = orders.placeOrder(Map.of(id, 1), "T2", null, Order.OrderType.TABLE, manager);
        orders.advanceStatus(orderId, manager);
        orders.advanceStatus(orderId, manager);
        assertTrue(orders.processPayment(orderId, Payment.PaymentMethod.CASH, manager));

        assertFalse(orders.processPayment(orderId, Payment.PaymentMethod.CASH, manager));
        assertEquals(1, TestDb.scalarInt("SELECT COUNT(*) FROM payments WHERE order_id = ?", orderId));
        assertEquals(9, TestDb.scalarInt("SELECT stock_quantity FROM menu_items WHERE id = ?", id));
    }

    // TC-13: changing a menu price after an order is paid leaves the order's price unchanged.
    @Test void tc13_menuPriceChangeDoesNotAlterPaidOrder() throws SQLException {
        String name = TestDb.unique("Beans");
        int id = newMenuItem(name, 10, "700.00");
        User manager = TestDb.createUser("MANAGER");
        int orderId = orders.placeOrder(Map.of(id, 1), "T3", null, Order.OrderType.TABLE, manager);
        orders.advanceStatus(orderId, manager);
        orders.advanceStatus(orderId, manager);
        assertTrue(orders.processPayment(orderId, Payment.PaymentMethod.CASH, manager));

        MenuItem current = menuItems.getMenuItemById(id);
        current.setPrice(new BigDecimal("999.00"));
        assertTrue(menuItems.updateMenuItem(current));

        assertEquals(0, new BigDecimal("700.00").compareTo(new BigDecimal(
            TestDb.scalarString("SELECT unit_price FROM order_items WHERE order_id = ?", orderId))));
    }

    // TC-15: a stock adjustment that would make stock negative is refused and stock is unchanged.
    @Test void tc15_stockAdjustmentCannotGoNegative() throws SQLException {
        int id = newMenuItem(TestDb.unique("Plantain"), 5, "300.00");
        assertFalse(menuItems.updateStock(id, -6));
        assertEquals(5, TestDb.scalarInt("SELECT stock_quantity FROM menu_items WHERE id = ?", id));
    }

    // TC-16: a direct SQL change to negative stock or price is refused by the database.
    @Test void tc16_databaseRefusesNegativeStockAndPrice() throws SQLException {
        int id = newMenuItem(TestDb.unique("Yam"), 5, "400.00");
        try (Connection c = DBConfig.getConnection()) {
            assertThrows(SQLException.class, () -> {
                try (PreparedStatement s = c.prepareStatement("UPDATE menu_items SET stock_quantity = -1 WHERE id = ?")) {
                    s.setInt(1, id);
                    s.executeUpdate();
                }
            });
            assertThrows(SQLException.class, () -> {
                try (PreparedStatement s = c.prepareStatement("UPDATE menu_items SET price = -1 WHERE id = ?")) {
                    s.setInt(1, id);
                    s.executeUpdate();
                }
            });
        }
    }

    // TC-19 (database): cancelling an order after it has been paid is refused.
    @Test void tc19_cancelAfterPaymentIsRefused() throws SQLException {
        int id = newMenuItem(TestDb.unique("Moi"), 10, "800.00");
        User manager = TestDb.createUser("MANAGER");
        int orderId = orders.placeOrder(Map.of(id, 1), "T4", null, Order.OrderType.TABLE, manager);
        orders.advanceStatus(orderId, manager);
        orders.advanceStatus(orderId, manager);
        assertTrue(orders.processPayment(orderId, Payment.PaymentMethod.CASH, manager));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> orders.cancelOrder(orderId, "changed mind", manager));
        assertEquals("Only unpaid orders that have not left for delivery can be cancelled", ex.getMessage());
    }
}
