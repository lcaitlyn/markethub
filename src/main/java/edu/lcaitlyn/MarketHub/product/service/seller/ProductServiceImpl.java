package edu.lcaitlyn.MarketHub.product.service.seller;

import edu.lcaitlyn.MarketHub.category.entity.Category;
import edu.lcaitlyn.MarketHub.category.exception.CategoryNotFound;
import edu.lcaitlyn.MarketHub.category.repository.CategoryRepository;
import edu.lcaitlyn.MarketHub.product.dto.CreateProductDto;
import edu.lcaitlyn.MarketHub.product.dto.ResponseProductDto;
import edu.lcaitlyn.MarketHub.product.entity.Product;
import edu.lcaitlyn.MarketHub.product.exception.ProductNotFoundException;
import edu.lcaitlyn.MarketHub.product.repository.ProductRepository;
import edu.lcaitlyn.MarketHub.product.utils.ProductMapper;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import edu.lcaitlyn.MarketHub.seller.exceptions.UserIsNotSellerException;
import edu.lcaitlyn.MarketHub.seller.repository.SellerRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    private final CategoryRepository categoryRepository;

    private final SellerRepository sellerRepository;

    private final ProductMapper productMapper;

    @Transactional
    @Override
    public ResponseProductDto create(CreateProductDto dto, UserDetails userDetails) {
        Seller seller = sellerRepository
                .findByUserEmail(userDetails.getUsername())
                .orElseThrow(UserIsNotSellerException::new);

        Category category = categoryRepository
                .findById(dto.categoryId())
                .orElseThrow(CategoryNotFound::new);

        Product product = new Product();
        product.setSeller(seller);
        product.setCategory(category);
        product.setName(dto.name());
        product.setSku(dto.sku());
        product.setDescription(dto.description());
        product.setStockQuantity(dto.stockQuantity());
        product.setReservedQuantity(0);
        product.setPrice(dto.price());
        product.setStatus(dto.status());
        LocalDateTime localDateTime = LocalDateTime.now();
        product.setCreatedAt(localDateTime);
        product.setUpdatedAt(localDateTime);

        product = productRepository.save(product);

        return productMapper.toDto(product);
    }

    @Override
    public List<ResponseProductDto> getProducts(UserDetails userDetails) {
        Seller seller = sellerRepository
                .findByUserEmail(userDetails.getUsername())
                .orElseThrow(UserIsNotSellerException::new);

        List<Product> products = productRepository.findAllBySeller(seller);
        return productMapper.toDtoList(products);
    }

    @Override
    public ResponseProductDto getProduct(Long productId, UserDetails userDetails) {
        Seller seller = sellerRepository
                .findByUserEmail(userDetails.getUsername())
                .orElseThrow(UserIsNotSellerException::new);

        Product product = productRepository
                .findByIdAndSeller(productId, seller)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        return productMapper.toDto(product);
    }

    @Override
    public ResponseProductDto updateProduct(Long productId, CreateProductDto dto, UserDetails userDetails) {
        Seller seller = sellerRepository
                .findByUserEmail(userDetails.getUsername())
                .orElseThrow(UserIsNotSellerException::new);

        Product product = productRepository
                .findByIdAndSeller(productId, seller)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        Category category = categoryRepository
                .findById(dto.categoryId())
                .orElseThrow(CategoryNotFound::new);

        product.setCategory(category);
        product.setName(dto.name());
        product.setSku(dto.sku());
        product.setDescription(dto.description());
        product.setStockQuantity(dto.stockQuantity());
        product.setPrice(dto.price());
        product.setStatus(dto.status());
        LocalDateTime localDateTime = LocalDateTime.now();
        product.setUpdatedAt(localDateTime);

        product = productRepository.save(product);

        return productMapper.toDto(product);
    }

    @Override
    public boolean deleteProduct(Long productId, UserDetails userDetails) {
        Seller seller = sellerRepository
                .findByUserEmail(userDetails.getUsername())
                .orElseThrow(UserIsNotSellerException::new);

        Product product = productRepository
                .findByIdAndSeller(productId, seller)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        productRepository.delete(product);

        return true;
    }
}
