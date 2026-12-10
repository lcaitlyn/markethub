package edu.lcaitlyn.MarketHub.checkout.exception;

public class CheckoutNotFound extends RuntimeException {
    public CheckoutNotFound(Long checkoutId) {
        super("Checkout '" + checkoutId + "' is not found");
    }
}
