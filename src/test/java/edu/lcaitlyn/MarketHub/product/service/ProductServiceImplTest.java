package edu.lcaitlyn.MarketHub.product.service;

import edu.lcaitlyn.MarketHub.category.entity.Category;
import edu.lcaitlyn.MarketHub.category.exception.CategoryNotFound;
import edu.lcaitlyn.MarketHub.category.repository.CategoryRepository;
import edu.lcaitlyn.MarketHub.enums.ProductStatus;
import edu.lcaitlyn.MarketHub.product.dto.CreateProductRequest;
import edu.lcaitlyn.MarketHub.product.dto.ProductResponse;
import edu.lcaitlyn.MarketHub.product.entity.Product;
import edu.lcaitlyn.MarketHub.product.exception.ProductNotFoundException;
import edu.lcaitlyn.MarketHub.product.repository.ProductRepository;
import edu.lcaitlyn.MarketHub.product.service.seller.ProductServiceImpl;
import edu.lcaitlyn.MarketHub.product.utils.ProductMapper;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import edu.lcaitlyn.MarketHub.seller.exceptions.UserIsNotSellerException;
import edu.lcaitlyn.MarketHub.seller.repository.SellerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    private static final String SELLER_EMAIL = "seller@example.com";

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private SellerRepository sellerRepository;

    @Mock
    private UserDetails userDetails;

    private ProductServiceImpl productService;

    private Seller seller;
    private Category category;
    private Product product;
    private CreateProductRequest dto;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(
                productRepository, categoryRepository, sellerRepository, new ProductMapper());

        seller = new Seller();
        seller.setId(1L);
        seller.setShopName("Test Shop");

        category = new Category();
        category.setId(10L);
        category.setName("Electronics");

        LocalDateTime past = LocalDateTime.now().minusDays(1);
        product = new Product();
        product.setId(100L);
        product.setSeller(seller);
        product.setCategory(category);
        product.setName("Phone");
        product.setSku("SKU-1");
        product.setDescription("Nice phone");
        product.setPrice(new BigDecimal("999.99"));
        product.setStatus(ProductStatus.ACTIVE);
        product.setCreatedAt(past);
        product.setUpdatedAt(past);

        dto = new CreateProductRequest(
                10L, "Phone", "SKU-1", "Nice phone", 10, new BigDecimal("999.99"), ProductStatus.ACTIVE);
    }

    private void stubSellerFound() {
        when(userDetails.getUsername()).thenReturn(SELLER_EMAIL);
        when(sellerRepository.findByUserEmail(SELLER_EMAIL)).thenReturn(Optional.of(seller));
    }

    private void stubSellerNotFound() {
        when(userDetails.getUsername()).thenReturn(SELLER_EMAIL);
        when(sellerRepository.findByUserEmail(SELLER_EMAIL)).thenReturn(Optional.empty());
    }

    @Test
    void create_shouldReturnMappedDto() {
        stubSellerFound();
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse result = productService.create(dto, userDetails);

        assertThat(result.shopName()).isEqualTo("Test Shop");
        assertThat(result.categoryName()).isEqualTo("Electronics");
        assertThat(result.name()).isEqualTo("Phone");
        assertThat(result.sku()).isEqualTo("SKU-1");
        assertThat(result.price()).isEqualByComparingTo("999.99");
        assertThat(result.status()).isEqualTo(ProductStatus.ACTIVE);
        assertThat(result.createdAt()).isNotNull().isEqualTo(result.updatedAt());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void create_shouldThrow_whenUserIsNotSeller() {
        stubSellerNotFound();

        assertThatThrownBy(() -> productService.create(dto, userDetails))
                .isInstanceOf(UserIsNotSellerException.class);

        verifyNoInteractions(categoryRepository, productRepository);
    }

    @Test
    void create_shouldThrow_whenCategoryNotFound() {
        stubSellerFound();
        when(categoryRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.create(dto, userDetails))
                .isInstanceOf(CategoryNotFound.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    void getProducts_shouldReturnSellerProducts() {
        stubSellerFound();
        when(productRepository.findAllBySeller(seller)).thenReturn(List.of(product, product));

        List<ProductResponse> result = productService.getProducts(userDetails);

        assertThat(result).hasSize(2);
        assertThat(result.getFirst().name()).isEqualTo("Phone");
    }

    @Test
    void getProducts_shouldThrow_whenUserIsNotSeller() {
        stubSellerNotFound();

        assertThatThrownBy(() -> productService.getProducts(userDetails))
                .isInstanceOf(UserIsNotSellerException.class);

        verifyNoInteractions(productRepository);
    }

    @Test
    void getProduct_shouldReturnDto() {
        stubSellerFound();
        when(productRepository.findByIdAndSeller(100L, seller)).thenReturn(Optional.of(product));

        ProductResponse result = productService.getProduct(100L, userDetails);

        assertThat(result.id()).isEqualTo(100L);
        assertThat(result.name()).isEqualTo("Phone");
        assertThat(result.shopName()).isEqualTo("Test Shop");
    }

    @Test
    void getProduct_shouldThrow_whenProductNotFound() {
        stubSellerFound();
        when(productRepository.findByIdAndSeller(999L, seller)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProduct(999L, userDetails))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void updateProduct_shouldUpdateFields() {
        stubSellerFound();
        when(productRepository.findByIdAndSeller(100L, seller)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateProductRequest updateDto = new CreateProductRequest(
                10L, "New name", "SKU-2", "New description",
                10, new BigDecimal("49.90"), ProductStatus.ARCHIVED);

        ProductResponse result = productService.updateProduct(100L, updateDto, userDetails);

        assertThat(result.name()).isEqualTo("New name");
        assertThat(result.sku()).isEqualTo("SKU-2");
        assertThat(result.description()).isEqualTo("New description");
        assertThat(result.price()).isEqualByComparingTo("49.90");
        assertThat(result.status()).isEqualTo(ProductStatus.ARCHIVED);
        assertThat(product.getCreatedAt()).isBefore(product.getUpdatedAt());
        verify(productRepository).save(product);
    }

    @Test
    void updateProduct_shouldThrow_whenProductNotFound() {
        stubSellerFound();
        when(productRepository.findByIdAndSeller(999L, seller)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateProduct(999L, dto, userDetails))
                .isInstanceOf(ProductNotFoundException.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    void updateProduct_shouldThrow_whenCategoryNotFound() {
        stubSellerFound();
        when(productRepository.findByIdAndSeller(100L, seller)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateProduct(100L, dto, userDetails))
                .isInstanceOf(CategoryNotFound.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    void deleteProduct_shouldDeleteAndReturnTrue() {
        stubSellerFound();
        when(productRepository.findByIdAndSeller(100L, seller)).thenReturn(Optional.of(product));

        boolean result = productService.deleteProduct(100L, userDetails);

        assertThat(result).isTrue();
        verify(productRepository).delete(product);
    }

    @Test
    void deleteProduct_shouldThrow_whenProductNotFound() {
        stubSellerFound();
        when(productRepository.findByIdAndSeller(999L, seller)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.deleteProduct(999L, userDetails))
                .isInstanceOf(ProductNotFoundException.class);

        verify(productRepository, never()).delete(any());
    }
}
