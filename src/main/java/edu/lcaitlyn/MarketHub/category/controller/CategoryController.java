package edu.lcaitlyn.MarketHub.category.controller;

import edu.lcaitlyn.MarketHub.category.dto.CategoryResponse;
import edu.lcaitlyn.MarketHub.category.service.CategoryService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@AllArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<?> getCategories() {
        List<CategoryResponse> categories = categoryService.getCategories();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(categories);
    }
}
