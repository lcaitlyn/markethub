package edu.lcaitlyn.MarketHub.product.exception;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Long productId) {
        super("Product '" + productId + "' is not found");
    }
}
