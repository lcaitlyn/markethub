package edu.lcaitlyn.MarketHub.cart.service;

import edu.lcaitlyn.MarketHub.cart.dto.CreateCartItemRequest;
import edu.lcaitlyn.MarketHub.cart.dto.CartItemResponse;
import edu.lcaitlyn.MarketHub.cart.dto.CartResponse;
import edu.lcaitlyn.MarketHub.cart.dto.UpdateCartItemRequest;
import edu.lcaitlyn.MarketHub.cart.entity.Cart;
import edu.lcaitlyn.MarketHub.cart.entity.CartItem;
import edu.lcaitlyn.MarketHub.cart.exception.CartItemNotFoundException;
import edu.lcaitlyn.MarketHub.cart.exception.CartLimitExceededException;
import edu.lcaitlyn.MarketHub.cart.repository.CartItemRepository;
import edu.lcaitlyn.MarketHub.cart.repository.CartRepository;
import edu.lcaitlyn.MarketHub.cart.utils.CartMapper;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.product.entity.Product;
import edu.lcaitlyn.MarketHub.product.exception.InsufficientStockException;
import edu.lcaitlyn.MarketHub.product.exception.ProductNotFoundException;
import edu.lcaitlyn.MarketHub.product.repository.ProductRepository;
import edu.lcaitlyn.MarketHub.user.entity.User;
import edu.lcaitlyn.MarketHub.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class CartServiceImpl implements CartService {

    private final int MAX_CART_ITEMS = 100;

    private final CartRepository cartRepository;

    private final CartItemRepository cartItemRepository;

    private final UserRepository userRepository;

    private final CartMapper cartMapper;

    private final ProductRepository productRepository;

    @Transactional
    @Override
    public CartResponse getCart(CustomUserDetails userDetails) {
        Long userId = userDetails.getId();

        Cart cart = getOrCreateCart(userId);

        List<CartItem> cartItems = cartItemRepository.findAllByCartOrderByIdAsc(cart);

        return cartMapper.toDto(cart, cartItems);
    }

    @Transactional
    @Override
    public void deleteCart(CustomUserDetails userDetails) {
        Optional<Cart> cartOptional = cartRepository
                .findByUserId(userDetails.getId());

        if (cartOptional.isEmpty()) return;

        Cart cart = cartOptional.get();
        cartItemRepository.deleteAllByCart(cart);
        cartRepository.delete(cart);
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository
                .findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.getReferenceById(userId);
                    return cartRepository.save(Cart.create(user));
                });
    }

    private CartItem getOrCreateCartItem(Product product, Cart cart, CreateCartItemRequest request) {
        return cartItemRepository
                .findByProductAndCart(product, cart)
                .orElseGet(() -> cartItemRepository.save(CartItem.create(cart, product, request.quantity())));
    }



    @Transactional
    @Override
    public CartItemResponse addItemToCart(CustomUserDetails userDetails, CreateCartItemRequest request) {
        Long userId = userDetails.getId();

        Product product = productRepository
                .findById(request.productId())
                .orElseThrow(() -> new ProductNotFoundException(request.productId()));

        validateStock(product, request.quantity());

        Cart cart = getOrCreateCart(userId);

        long cartSize = cartItemRepository.countByCart(cart);

        if (cartSize >= MAX_CART_ITEMS) {
            throw new CartLimitExceededException();
        }

        CartItem cartItem = getOrCreateCartItem(product, cart, request);

        return cartMapper.toDto(cartItem);
    }

    @Transactional
    @Override
    public CartItemResponse updateItemInCart(CustomUserDetails userDetails, Long cartItemId, UpdateCartItemRequest request) {
        Long userId = userDetails.getId();

        Cart cart = cartRepository
                .findByUserId(userId)
                .orElseThrow(() -> new CartItemNotFoundException(cartItemId));

        CartItem cartItem = cartItemRepository
                .findById(cartItemId)
                .orElseThrow(() -> new CartItemNotFoundException(cartItemId));

        validateStock(cartItem.getProduct(), request.quantity());

        cartItem.setQuantity(request.quantity());

        LocalDateTime localDateTime = LocalDateTime.now();
        cart.setUpdatedAt(localDateTime);
        cartItemRepository.save(cartItem);

        cart.setUpdatedAt(localDateTime);
        cartRepository.save(cart);

        return cartMapper.toDto(cartItem);
    }

    @Transactional
    @Override
    public void deleteItemInCart(CustomUserDetails userDetails, Long cartItemId) {
        Long userId = userDetails.getId();

        Optional<Cart> cart = cartRepository.findByUserId(userId);

        if (cart.isEmpty()) return;

        cartItemRepository.deleteCartItemByIdAndCart_Id(cartItemId, cart.get().getId());
    }

    private void validateStock(Product product, int quantity) {
        int available = product.getAvailableQuantity();
        if (quantity > available)
            throw new InsufficientStockException(product.getId(), available);
    }
}
