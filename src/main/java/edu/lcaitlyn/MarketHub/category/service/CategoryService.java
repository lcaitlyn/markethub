package edu.lcaitlyn.MarketHub.category.service;

import edu.lcaitlyn.MarketHub.category.dto.CategoryResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CategoryService {
    List<CategoryResponse> getCategories();
}
