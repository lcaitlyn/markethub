package edu.lcaitlyn.MarketHub.cart.controller;

import edu.lcaitlyn.MarketHub.cart.dto.CreateCartItemRequest;
import edu.lcaitlyn.MarketHub.cart.dto.CartItemResponse;
import edu.lcaitlyn.MarketHub.cart.dto.CartResponse;
import edu.lcaitlyn.MarketHub.cart.dto.UpdateCartItemRequest;
import edu.lcaitlyn.MarketHub.cart.service.CartService;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@AllArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping()
    public ResponseEntity<?> getCart(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        CartResponse cart = cartService.getCart(userDetails);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(cart);
    }

    @DeleteMapping
    public ResponseEntity<?> deleteCart(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        cartService.deleteCart(userDetails);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }

    @PostMapping("/items")
    public ResponseEntity<?> addItemToCart(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid CreateCartItemRequest requestDto
    ) {
        CartItemResponse response = cartService.addItemToCart(userDetails, requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PatchMapping("/items/{id}")
    public ResponseEntity<?> updateItemInCart(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid UpdateCartItemRequest requestDto
    ) {
        CartItemResponse response = cartService.updateItemInCart(userDetails, id, requestDto);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<?> deleteItemInCart(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        cartService.deleteItemInCart(userDetails, id);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }

}
