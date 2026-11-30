package com.groupfour.RMS;

import com.groupfour.RMS.model.User;
import com.groupfour.RMS.model.User.UserRole;
import com.groupfour.RMS.service.OrderService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

// Manager-only cancellation of paid orders (FR-33). These checks run before any database call.
class CancelPaidOrderRulesTest {

    private final OrderService service = new OrderService();

    private static User user(UserRole role) {
        return new User(1, "tester", "hash", role, true, LocalDateTime.now());
    }

    @Test void onlyTheManagerCanCancelAPaidOrder() {
        for (UserRole role : new UserRole[]{UserRole.CASHIER, UserRole.KITCHEN, UserRole.RIDER, UserRole.CUSTOMER}) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.cancelPaidOrder(1, "wrong order", user(role)));
            assertEquals("Only the manager can cancel a paid order", ex.getMessage());
        }
    }

    @Test void aReasonIsRequired() {
        IllegalArgumentException blank = assertThrows(IllegalArgumentException.class,
            () -> service.cancelPaidOrder(1, "   ", user(UserRole.MANAGER)));
        assertEquals("Give a reason for cancelling the order", blank.getMessage());

        assertThrows(IllegalArgumentException.class,
            () -> service.cancelPaidOrder(1, null, user(UserRole.MANAGER)));
    }

    @Test void theReasonIsLimitedTo255Characters() {
        String tooLong = "x".repeat(256);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> service.cancelPaidOrder(1, tooLong, user(UserRole.MANAGER)));
        assertEquals("The reason must be 255 characters or fewer", ex.getMessage());
    }
}
