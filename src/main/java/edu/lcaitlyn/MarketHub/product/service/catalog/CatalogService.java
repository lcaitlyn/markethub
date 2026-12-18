package edu.lcaitlyn.MarketHub.product.service.catalog;

import edu.lcaitlyn.MarketHub.product.dto.ProductResponse;
import edu.lcaitlyn.MarketHub.product.repository.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CatalogService {

    Page<ProductResponse> getProducts(Pageable pageable);

    ProductResponse getProduct(Long id);

}
