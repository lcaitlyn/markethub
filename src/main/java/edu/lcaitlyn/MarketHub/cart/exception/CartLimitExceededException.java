package edu.lcaitlyn.MarketHub.cart.exception;

public class CartLimitExceededException extends RuntimeException {
    public CartLimitExceededException() {
        super("Cart item limit exceeded");
    }
}
