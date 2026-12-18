package edu.lcaitlyn.MarketHub.cart.service;

import edu.lcaitlyn.MarketHub.cart.dto.CreateCartItemRequest;
import edu.lcaitlyn.MarketHub.cart.dto.CartItemResponse;
import edu.lcaitlyn.MarketHub.cart.dto.CartResponse;
import edu.lcaitlyn.MarketHub.cart.dto.UpdateCartItemRequest;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import org.springframework.stereotype.Service;

@Service
public interface CartService {

    CartResponse getCart(CustomUserDetails userDetails);

    void deleteCart(CustomUserDetails userDetails);

    CartItemResponse addItemToCart(CustomUserDetails userDetails, CreateCartItemRequest request);

    CartItemResponse updateItemInCart(CustomUserDetails userDetails, Long cartItemId, UpdateCartItemRequest request);

    void deleteItemInCart(CustomUserDetails userDetails, Long cartItemId);

}
