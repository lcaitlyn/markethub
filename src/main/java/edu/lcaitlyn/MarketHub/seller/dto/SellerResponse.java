package edu.lcaitlyn.MarketHub.seller.dto;

import java.time.LocalDateTime;

public record SellerResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createdAt
) {
}
