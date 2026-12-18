package edu.lcaitlyn.MarketHub.checkout.controller;

import edu.lcaitlyn.MarketHub.checkout.dto.CheckoutRequest;
import edu.lcaitlyn.MarketHub.checkout.dto.CheckoutResponse;
import edu.lcaitlyn.MarketHub.checkout.service.CheckoutService;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/checkout")
@AllArgsConstructor
@Validated
public class CheckoutController {

    private final CheckoutService checkoutService;

    @PostMapping
    public ResponseEntity<?> checkout(
            @RequestBody
            @Valid
            CheckoutRequest checkoutRequest,

            @RequestHeader("Idempotency-Key")
            @Size(max = 64, message = "Idempotency-Key не должен превышать 64 символа")
            String idempotencyKey,

            @AuthenticationPrincipal
            CustomUserDetails userDetails
    ) {
        CheckoutResponse checkout = checkoutService.createCheckout(checkoutRequest, idempotencyKey, userDetails);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(checkout);
    }

//    todo бля тут ведь не Pageable
    @GetMapping
    public ResponseEntity<?> getCheckouts(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        List<CheckoutResponse> checkouts = checkoutService.getCheckouts(userDetails);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(checkouts);
    }

    @GetMapping("/{checkoutId}")
    public ResponseEntity<?> getCheckout(
            @PathVariable Long checkoutId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        CheckoutResponse checkout = checkoutService.getCheckout(checkoutId, userDetails);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(checkout);
    }

    @PostMapping("/{checkoutId}/cancel")
    public ResponseEntity<?> cancelCheckout(
            @PathVariable Long checkoutId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        CheckoutResponse checkout = checkoutService.cancelCheckout(checkoutId, userDetails);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(checkout);
    }
}
