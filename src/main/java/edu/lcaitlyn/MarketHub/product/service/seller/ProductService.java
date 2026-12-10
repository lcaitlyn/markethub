package edu.lcaitlyn.MarketHub.product.service.seller;

import edu.lcaitlyn.MarketHub.product.dto.CreateProductDto;
import edu.lcaitlyn.MarketHub.product.dto.ResponseProductDto;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ProductService {
    ResponseProductDto create(CreateProductDto dto, UserDetails userDetails);

    List<ResponseProductDto> getProducts(UserDetails userDetails);

    ResponseProductDto getProduct(Long productId, UserDetails userDetails);

    ResponseProductDto updateProduct(Long productId, CreateProductDto dto, UserDetails userDetails);

    boolean deleteProduct(Long productId, UserDetails userDetails);
}
