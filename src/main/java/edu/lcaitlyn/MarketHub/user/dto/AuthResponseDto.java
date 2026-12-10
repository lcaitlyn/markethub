package edu.lcaitlyn.MarketHub.user.dto;

public record AuthResponseDto(
        Long id,
        String email,
        String name
) {
}
