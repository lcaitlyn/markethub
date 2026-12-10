package edu.lcaitlyn.MarketHub.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponseDto (
        Long id,
        List<CartItemResponse> items,
        BigDecimal totalPrice
) {
}
