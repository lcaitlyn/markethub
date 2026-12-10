package edu.lcaitlyn.MarketHub.category.dto;

public record CategoryResponse(
        Long id,
        String name,
        Long parentId
) {
}
