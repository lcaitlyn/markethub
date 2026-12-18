package edu.lcaitlyn.MarketHub.product.controller.catalog;

import edu.lcaitlyn.MarketHub.product.dto.ProductResponse;
import edu.lcaitlyn.MarketHub.product.service.catalog.CatalogService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api/products")
public class CatalogController {

    private final CatalogService catalogService;

    @GetMapping
    public Page<ProductResponse> getProducts(
//            todo тут насчёт sort = "id" вообще хуй знает. так то по updatedAt надо как-будто... хотя по Id тоже норм, но что если айди не по порядку будут
//            todo добавить еще фильтры на (по цене, дате и прочие)
//            todo сделать чтобы просто page было и всё и пустой body на запрос
            @PageableDefault(size = 50, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return catalogService.getProducts(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(
            @PathVariable Long id
    ) {
        ProductResponse product = catalogService.getProduct(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(product);
    }
}
