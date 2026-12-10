package edu.lcaitlyn.MarketHub.checkout.dto;

import edu.lcaitlyn.MarketHub.address.dto.AddressResponse;
import edu.lcaitlyn.MarketHub.enums.CheckoutStatus;
import edu.lcaitlyn.MarketHub.order.dto.OrderResponse;
import edu.lcaitlyn.MarketHub.product.dto.ResponseProductDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CheckoutResponse (
        Long id,
//         todo или тут оставить UserPesponseDto?
        Long userId,
//         todo тут анологично. id или dto?,
        List<OrderResponse> orders,
        AddressResponse addressResponse,
        CheckoutStatus status,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime expiresAt
) {
}
