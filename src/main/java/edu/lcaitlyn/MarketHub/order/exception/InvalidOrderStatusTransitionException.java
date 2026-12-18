package edu.lcaitlyn.MarketHub.order.exception;

import edu.lcaitlyn.MarketHub.enums.OrderStatus;

public class InvalidOrderStatusTransitionException extends RuntimeException {
    public InvalidOrderStatusTransitionException(OrderStatus from, OrderStatus to) {
        super("Order status cannot transition from " + from + " to " + to);
    }
}
