package edu.lcaitlyn.MarketHub.order.dto;

import edu.lcaitlyn.MarketHub.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long checkoutId,
        Long sellerId,
        List<OrderItemResponse> orderItems,
        OrderStatus orderStatus,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
