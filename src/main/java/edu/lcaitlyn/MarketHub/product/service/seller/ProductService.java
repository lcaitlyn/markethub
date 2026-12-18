package edu.lcaitlyn.MarketHub.product.service.seller;

import edu.lcaitlyn.MarketHub.product.dto.CreateProductRequest;
import edu.lcaitlyn.MarketHub.product.dto.ProductResponse;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ProductService {
    ProductResponse create(CreateProductRequest dto, UserDetails userDetails);

    List<ProductResponse> getProducts(UserDetails userDetails);

    ProductResponse getProduct(Long productId, UserDetails userDetails);

    ProductResponse updateProduct(Long productId, CreateProductRequest dto, UserDetails userDetails);

    boolean deleteProduct(Long productId, UserDetails userDetails);
}
