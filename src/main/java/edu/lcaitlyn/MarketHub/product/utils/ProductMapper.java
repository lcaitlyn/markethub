package edu.lcaitlyn.MarketHub.product.utils;

import edu.lcaitlyn.MarketHub.product.dto.ResponseProductDto;
import edu.lcaitlyn.MarketHub.product.entity.Product;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProductMapper {
    public ResponseProductDto toDto(Product product) {
        return new ResponseProductDto(
                product.getId(),
                product.getSeller().getShopName(),
                product.getCategory().getName(),
                product.getName(),
                product.getSku(),
                product.getDescription(),
                product.getPrice(),
                product.getAvailableQuantity(),
                product.getStatus(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    public List<ResponseProductDto> toDtoList(List<Product> products) {
        return products.stream()
                .map(this::toDto)
                .toList();
    }
}
