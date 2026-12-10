package edu.lcaitlyn.MarketHub.checkout.service;

import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.checkout.repository.CheckoutRepository;
import edu.lcaitlyn.MarketHub.enums.CheckoutStatus;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class CheckoutExpirationService {

    private final CheckoutRepository checkoutRepository;

    private final CheckoutCompensationService compensationService;

    @Transactional
    public void expireOverdueCheckouts() {
        List<Checkout> expiredCheckouts = checkoutRepository.findAllByStatusAndExpiresAtBefore(CheckoutStatus.PENDING_PAYMENT, LocalDateTime.now());

        expiredCheckouts.forEach(checkout -> {
            int updatedRows = checkoutRepository.tryUpdateStatus(
                    checkout.getId(), CheckoutStatus.PENDING_PAYMENT, CheckoutStatus.EXPIRED, LocalDateTime.now());
            if (updatedRows == 0) return;
            compensationService.cancelOrdersAndReleaseStock(checkout);
        });
    }
}
