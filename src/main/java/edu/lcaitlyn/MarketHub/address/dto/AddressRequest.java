package edu.lcaitlyn.MarketHub.address.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.NonNull;

// todo подумать над неймингом. ИЛи все на DTO заканчиваются или просто Request/Response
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
