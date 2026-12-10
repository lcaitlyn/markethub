package edu.lcaitlyn.MarketHub.payment.utils;

import edu.lcaitlyn.MarketHub.payment.dto.PaymentResponse;
import edu.lcaitlyn.MarketHub.payment.entity.Payment;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public PaymentResponse toDto(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getCheckout().getId(),
                payment.getPaymentStatus(),
                payment.getAmount(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}
