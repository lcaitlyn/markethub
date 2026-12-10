package edu.lcaitlyn.MarketHub.cart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdateCartItemDto (
        @NotNull
        @Positive
        Integer quantity
) {
}
