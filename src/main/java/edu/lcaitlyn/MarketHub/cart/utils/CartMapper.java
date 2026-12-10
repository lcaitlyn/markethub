package edu.lcaitlyn.MarketHub.cart.utils;

import edu.lcaitlyn.MarketHub.cart.dto.CartItemResponse;
import edu.lcaitlyn.MarketHub.cart.dto.CartResponseDto;
import edu.lcaitlyn.MarketHub.cart.entity.Cart;
import edu.lcaitlyn.MarketHub.cart.entity.CartItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CartMapper {

    public CartItemResponse toDto(CartItem cartItem) {
        return new CartItemResponse(
                cartItem.getId(),
                cartItem.getProduct().getId(),
                cartItem.getProduct().getName(),
                cartItem.getProduct().getPrice(),
                cartItem.getQuantity(),
                cartItem.getProduct().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())),
                cartItem.getProduct().getAvailableQuantity()
        );
    }

    public List<CartItemResponse> toDtoList(List<CartItem> cartItems) {
        return cartItems.stream()
                .map(this::toDto)
                .toList();
    }

    public CartResponseDto toDto(Cart cart, List<CartItem> cartItems) {
        List<CartItemResponse> list = toDtoList(cartItems);

        BigDecimal totalPrice = list.stream()
                .map(CartItemResponse::totalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponseDto(
                cart.getId(),
                list,
                totalPrice
        );
    }
}
