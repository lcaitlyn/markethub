package edu.lcaitlyn.MarketHub.category.service;

import edu.lcaitlyn.MarketHub.category.dto.CategoryResponse;
import edu.lcaitlyn.MarketHub.category.entity.Category;
import edu.lcaitlyn.MarketHub.category.repository.CategoryRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    @Override
    public List<CategoryResponse> getCategories() {
        return categoryRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    private CategoryResponse toDto(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getParent() != null ? category.getParent().getId() : null
        );
    }
}
