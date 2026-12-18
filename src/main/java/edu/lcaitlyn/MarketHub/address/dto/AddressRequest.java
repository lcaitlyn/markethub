package edu.lcaitlyn.MarketHub.address.dto;

import jakarta.validation.constraints.NotBlank;

public record AddressRequest(
        @NotBlank
        String country,
        @NotBlank
        String city,
        @NotBlank
        String street,
        @NotBlank
        String zipCode,

        Boolean isDefault
) {
}
