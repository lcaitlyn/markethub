package edu.lcaitlyn.MarketHub.product.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(Long productId, int available) {
        super("Product '" + productId + "' has only " + available + " item(s) available");
    }
}
