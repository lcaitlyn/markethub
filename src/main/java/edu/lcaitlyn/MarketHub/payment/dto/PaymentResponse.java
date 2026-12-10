package edu.lcaitlyn.MarketHub.payment.dto;

import edu.lcaitlyn.MarketHub.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long checkoutId,
        PaymentStatus paymentStatus,
        BigDecimal amount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
