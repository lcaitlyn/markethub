package edu.lcaitlyn.MarketHub.product.dto;

import edu.lcaitlyn.MarketHub.category.entity.Category;
import edu.lcaitlyn.MarketHub.enums.ProductStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// todo переделать на ProductCreateDto мб?
public record CreateProductDto (
        Long categoryId,
        @NotBlank
        @Size(min = 2, max = 60)
        String name,
        @NotBlank
        String sku,
        String description,
        @PositiveOrZero
        Integer stockQuantity,
        @PositiveOrZero
        BigDecimal price,
        ProductStatus status
) {
}
