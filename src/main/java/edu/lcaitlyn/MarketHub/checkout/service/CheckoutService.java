package edu.lcaitlyn.MarketHub.checkout.service;

import edu.lcaitlyn.MarketHub.checkout.dto.CheckoutRequest;
import edu.lcaitlyn.MarketHub.checkout.dto.CheckoutResponse;
import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CheckoutService {
    CheckoutResponse createCheckout(CheckoutRequest checkoutRequest, String idempotencyKey, CustomUserDetails userDetails);
    CheckoutResponse getCheckout(Long checkoutId, CustomUserDetails userDetails);
    List<CheckoutResponse> getCheckouts(CustomUserDetails userDetails);
    CheckoutResponse cancelCheckout(Long checkoutId, CustomUserDetails userDetails);
}
