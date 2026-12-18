package edu.lcaitlyn.MarketHub.product.controller.seller;

import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.product.dto.CreateProductRequest;
import edu.lcaitlyn.MarketHub.product.dto.ProductResponse;
import edu.lcaitlyn.MarketHub.product.service.seller.ProductService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/seller/products")
public class ProductController {

    private final ProductService productService;

    @PostMapping("/create")
    public ResponseEntity<?> create(
            @RequestBody @Valid CreateProductRequest dto,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ProductResponse response = productService.create(dto, userDetails);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

//    todo тут наверное тоже нужно Pageable сделать
    @GetMapping
    public ResponseEntity<?> products(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        List<ProductResponse> products = productService.getProducts(userDetails);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> product(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ProductResponse response = productService.getProduct(id, userDetails);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody @Valid CreateProductRequest dto,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ProductResponse response = productService.updateProduct(id, dto, userDetails);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        boolean bool = productService.deleteProduct(id, userDetails);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(bool);
    }
}
