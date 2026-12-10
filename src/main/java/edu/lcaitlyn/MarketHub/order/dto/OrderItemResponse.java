package edu.lcaitlyn.MarketHub.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderItemResponse (
    Long id,
    Long orderId,
    Long productId,
    String productName,
    String productSKU,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal lineTotal,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
