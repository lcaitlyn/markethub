package edu.lcaitlyn.MarketHub.address.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record AddressResponse(
        Long id,
        Long userId,
        String country,
        String city,
        String street,
        String zipCode,
        Boolean isDefault,
        LocalDateTime createdAt
) {
}
