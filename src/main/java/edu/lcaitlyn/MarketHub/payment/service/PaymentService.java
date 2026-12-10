package edu.lcaitlyn.MarketHub.payment.service;

import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.payment.dto.PaymentResponse;
import org.springframework.stereotype.Service;

@Service
public interface PaymentService {
    PaymentResponse pay(Long checkoutId, CustomUserDetails userDetails);
}
