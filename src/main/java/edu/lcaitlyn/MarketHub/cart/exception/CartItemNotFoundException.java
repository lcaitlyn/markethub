package edu.lcaitlyn.MarketHub.cart.exception;

public class CartItemNotFoundException extends RuntimeException {
    public CartItemNotFoundException(Long cartItemId) {
        super("CartItem '" + cartItemId + "' is not found");
    }
}
