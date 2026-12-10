package edu.lcaitlyn.MarketHub.payment.controller;

import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.payment.dto.PaymentResponse;
import edu.lcaitlyn.MarketHub.payment.service.PaymentService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/checkout")
@AllArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/{checkoutId}/pay")
    public ResponseEntity<?> pay(
            @PathVariable Long checkoutId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        PaymentResponse payment = paymentService.pay(checkoutId, userDetails);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(payment);
    }
}
