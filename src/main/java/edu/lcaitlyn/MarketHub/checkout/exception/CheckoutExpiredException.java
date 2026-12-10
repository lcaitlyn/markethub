package edu.lcaitlyn.MarketHub.checkout.exception;

public class CheckoutExpiredException extends RuntimeException {
    public CheckoutExpiredException(Long checkoutId) {
        super("Checkout '" + checkoutId + "' is expired");
    }
}
