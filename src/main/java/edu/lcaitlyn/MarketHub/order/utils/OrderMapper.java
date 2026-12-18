package edu.lcaitlyn.MarketHub.order.utils;

import edu.lcaitlyn.MarketHub.order.dto.OrderItemResponse;
import edu.lcaitlyn.MarketHub.order.dto.OrderResponse;
import edu.lcaitlyn.MarketHub.order.entity.Order;
import edu.lcaitlyn.MarketHub.order.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {
    public OrderItemResponse toDto(OrderItem orderItem) {
        return new OrderItemResponse(
                orderItem.getId(),
                orderItem.getOrder().getId(),
                orderItem.getProduct().getId(),
                orderItem.getProductName(),
                orderItem.getProductSKU(),
                orderItem.getQuantity(),
                orderItem.getUnitPrice(),
                orderItem.getLineTotal(),
                orderItem.getCreatedAt(),
                orderItem.getUpdatedAt()
        );
    }

    public List<OrderItemResponse> toDtoList(List<OrderItem> orderItems) {
        return orderItems.stream().map(this::toDto).toList();
    }

    public OrderResponse toDto(Order order, Long sellerId, List<OrderItem> orderItems) {
        return new OrderResponse(
                order.getId(),
                order.getCheckout().getId(),
//                    todo сделать sellerShortResponseDto
                sellerId,
                toDtoList(orderItems),
                order.getOrderStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
