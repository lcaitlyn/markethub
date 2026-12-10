package edu.lcaitlyn.MarketHub.cart.dto;

import java.math.BigDecimal;

public record CartItemResponse(
        Long id,
        Long productId,
        String productName,
        BigDecimal price,
        int quantity,
        BigDecimal totalPrice,
        Integer availableQuantity
) {
}
