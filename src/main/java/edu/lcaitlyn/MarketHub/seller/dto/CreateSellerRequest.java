package edu.lcaitlyn.MarketHub.seller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateSellerRequest(

        @NotBlank
        @Size(min = 2, max = 30)
        String shopName,

        String description
) {
}
