package edu.lcaitlyn.MarketHub.checkout.exception;

public class OutOfStockException extends RuntimeException {
    public OutOfStockException(Long productId) {
        super("Product '" + productId + "' is out of stock");
    }
}
