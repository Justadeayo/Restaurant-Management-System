package com.groupfour.RMS;

import com.groupfour.RMS.model.Order;
import com.groupfour.RMS.model.Order.OrderStatus;
import com.groupfour.RMS.model.Order.OrderType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderRulesTest {

    private static Order order(OrderType type, OrderStatus status) {
        Order o = new Order();
        o.setOrderType(type);
        o.setStatus(status);
        return o;
    }

    @Test void unpaidOrdersBeforeDeliveryCanBeCancelled() {
        assertTrue(order(OrderType.TABLE, OrderStatus.PLACED).canBeCancelled());
        assertTrue(order(OrderType.TABLE, OrderStatus.SENT_TO_KITCHEN).canBeCancelled());
        assertTrue(order(OrderType.TABLE, OrderStatus.READY).canBeCancelled());
        assertTrue(order(OrderType.REMOTE, OrderStatus.READY).canBeCancelled());
    }

    @Test void ordersOutForDeliveryPaidCompletedOrCancelledCannotBeCancelled() {
        assertFalse(order(OrderType.REMOTE, OrderStatus.OUT_FOR_DELIVERY).canBeCancelled());
        assertFalse(order(OrderType.REMOTE, OrderStatus.PAID).canBeCancelled());
        assertFalse(order(OrderType.TABLE, OrderStatus.PAID).canBeCancelled());
        assertFalse(order(OrderType.TABLE, OrderStatus.COMPLETED).canBeCancelled());
        assertFalse(order(OrderType.TABLE, OrderStatus.CANCELLED).canBeCancelled());
    }

    @Test void tableOrderIsPayableOnlyWhenReady() {
        assertTrue(order(OrderType.TABLE, OrderStatus.READY).canBePaid());
        assertFalse(order(OrderType.TABLE, OrderStatus.PLACED).canBePaid());
        assertFalse(order(OrderType.TABLE, OrderStatus.SENT_TO_KITCHEN).canBePaid());
        assertFalse(order(OrderType.TABLE, OrderStatus.PAID).canBePaid());
    }

    @Test void remoteOrderIsPayableOnlyOnceOutForDelivery() {
        assertTrue(order(OrderType.REMOTE, OrderStatus.OUT_FOR_DELIVERY).canBePaid());
        assertFalse(order(OrderType.REMOTE, OrderStatus.READY).canBePaid());
        assertFalse(order(OrderType.REMOTE, OrderStatus.PAID).canBePaid());
    }

    @Test void tableOrderStepsFromPlacedToReady() {
        assertEquals(OrderStatus.SENT_TO_KITCHEN, order(OrderType.TABLE, OrderStatus.PLACED).nextStatus());
        assertEquals(OrderStatus.READY, order(OrderType.TABLE, OrderStatus.SENT_TO_KITCHEN).nextStatus());
        assertNull(order(OrderType.TABLE, OrderStatus.READY).nextStatus());
    }

    @Test void remoteOrderStepsThroughDeliveryThenCompletion() {
        assertEquals(OrderStatus.OUT_FOR_DELIVERY, order(OrderType.REMOTE, OrderStatus.READY).nextStatus());
        assertEquals(OrderStatus.COMPLETED, order(OrderType.REMOTE, OrderStatus.PAID).nextStatus());
        assertNull(order(OrderType.REMOTE, OrderStatus.OUT_FOR_DELIVERY).nextStatus());
    }
}
