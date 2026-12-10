package edu.lcaitlyn.MarketHub.order.exception;

public class OrderNotFound extends RuntimeException {
    public OrderNotFound(Long orderId) {
        super("Order '" + orderId + "' is not found");
    }
}
