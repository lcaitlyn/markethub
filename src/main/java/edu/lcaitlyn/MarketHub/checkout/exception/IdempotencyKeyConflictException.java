package edu.lcaitlyn.MarketHub.checkout.exception;

public class IdempotencyKeyConflictException extends RuntimeException {
    public IdempotencyKeyConflictException() {
        super("Idempotency key is already used");
    }
}
