package edu.lcaitlyn.MarketHub.product.dto;

import edu.lcaitlyn.MarketHub.category.entity.Category;
import edu.lcaitlyn.MarketHub.enums.ProductStatus;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ResponseProductDto(
        Long id,
        String shopName,
        String categoryName,
        String name,
        String sku,
        String description,
        BigDecimal price,
        Integer availableQuantity,
        ProductStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
