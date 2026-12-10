package edu.lcaitlyn.MarketHub.cart.exception;

public class CartNotFoundException extends RuntimeException {
    public CartNotFoundException() {
        super("Cart is not found");
    }
}
