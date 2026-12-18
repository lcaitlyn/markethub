package edu.lcaitlyn.MarketHub.user.dto;

public record AuthResponse(
        Long id,
        String email,
        String name
) {
}
