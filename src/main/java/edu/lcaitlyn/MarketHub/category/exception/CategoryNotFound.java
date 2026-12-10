package edu.lcaitlyn.MarketHub.category.exception;

public class CategoryNotFound extends RuntimeException {
    public CategoryNotFound() {
        super("Category is not found");
    }
}
