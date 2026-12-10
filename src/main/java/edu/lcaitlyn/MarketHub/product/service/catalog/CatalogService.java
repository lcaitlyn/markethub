package edu.lcaitlyn.MarketHub.product.service.catalog;

import edu.lcaitlyn.MarketHub.product.dto.ResponseProductDto;
import edu.lcaitlyn.MarketHub.product.repository.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CatalogService {

    Page<ResponseProductDto> getProducts(Pageable pageable);

    ResponseProductDto getProduct(Long id);

}
