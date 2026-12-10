package edu.lcaitlyn.MarketHub.product.service.catalog;

import edu.lcaitlyn.MarketHub.enums.ProductStatus;
import edu.lcaitlyn.MarketHub.product.dto.ResponseProductDto;
import edu.lcaitlyn.MarketHub.product.entity.Product;
import edu.lcaitlyn.MarketHub.product.exception.ProductNotFoundException;
import edu.lcaitlyn.MarketHub.product.repository.ProductRepository;
import edu.lcaitlyn.MarketHub.product.utils.ProductMapper;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CatalogServiceImpl implements CatalogService {

    private final ProductRepository productRepository;

    private final ProductMapper productMapper;

    @Override
    public Page<ResponseProductDto> getProducts(Pageable pageable) {
        return productRepository
                .findAllByStatus(ProductStatus.ACTIVE, pageable)
                .map(productMapper::toDto);
    }

    @Override
    public ResponseProductDto getProduct(Long id) {
        return productRepository
                .findByIdAndStatus(id, ProductStatus.ACTIVE)
                .map(productMapper::toDto)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}
