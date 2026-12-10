package edu.lcaitlyn.MarketHub.checkout.exception;

public class CheckoutNotCancellableException extends RuntimeException {
    public CheckoutNotCancellableException(Long checkoutId) {
        super("Checkout '" + checkoutId + "' cannot be cancelled");
    }
}
