package edu.lcaitlyn.MarketHub.cart.service;

import edu.lcaitlyn.MarketHub.cart.dto.CartItemResponse;
import edu.lcaitlyn.MarketHub.cart.dto.CartResponse;
import edu.lcaitlyn.MarketHub.cart.dto.CreateCartItemRequest;
import edu.lcaitlyn.MarketHub.cart.dto.UpdateCartItemRequest;
import edu.lcaitlyn.MarketHub.cart.entity.Cart;
import edu.lcaitlyn.MarketHub.cart.entity.CartItem;
import edu.lcaitlyn.MarketHub.cart.exception.CartItemNotFoundException;
import edu.lcaitlyn.MarketHub.cart.repository.CartItemRepository;
import edu.lcaitlyn.MarketHub.cart.repository.CartRepository;
import edu.lcaitlyn.MarketHub.cart.utils.CartMapper;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.product.entity.Product;
import edu.lcaitlyn.MarketHub.product.exception.ProductNotFoundException;
import edu.lcaitlyn.MarketHub.product.repository.ProductRepository;
import edu.lcaitlyn.MarketHub.user.entity.User;
import edu.lcaitlyn.MarketHub.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    private static final Long USER_ID = 1L;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CustomUserDetails userDetails;

    private CartServiceImpl cartService;

    private User user;
    private Cart cart;
    private Product product;
    private CartItem cartItem;

    @BeforeEach
    void setUp() {
        cartService = new CartServiceImpl(
                cartRepository, cartItemRepository, userRepository, new CartMapper(), productRepository);

        user = new User();
        user.setId(USER_ID);

        LocalDateTime past = LocalDateTime.now().minusDays(1);

        cart = new Cart();
        cart.setId(10L);
        cart.setUser(user);
        cart.setCreatedAt(past);
        cart.setUpdatedAt(past);

        product = new Product();
        product.setId(100L);
        product.setName("Phone");
        product.setPrice(new BigDecimal("999.99"));
        product.setStockQuantity(10);

        cartItem = new CartItem();
        cartItem.setId(1000L);
        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);
        cartItem.setCreatedAt(past);
        cartItem.setUpdatedAt(past);

        when(userDetails.getId()).thenReturn(USER_ID);
    }

    @Test
    void getCart_shouldReturnCartWithItems() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findAllByCartOrderByIdAsc(cart)).thenReturn(List.of(cartItem));

        CartResponse result = cartService.getCart(userDetails);

        assertThat(result.id()).isEqualTo(10L);
        assertThat(result.items()).hasSize(1);
        assertThat(result.items().getFirst().productName()).isEqualTo("Phone");
        assertThat(result.items().getFirst().quantity()).isEqualTo(2);
        assertThat(result.totalPrice()).isEqualByComparingTo("1999.98");
    }

    @Test
    void getCart_shouldCreateCart_whenCartDoesNotExist() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
        when(userRepository.getReferenceById(USER_ID)).thenReturn(user);
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(cartItemRepository.findAllByCartOrderByIdAsc(any(Cart.class))).thenReturn(List.of());

        CartResponse result = cartService.getCart(userDetails);

        ArgumentCaptor<Cart> cartCaptor = ArgumentCaptor.forClass(Cart.class);
        verify(cartRepository).save(cartCaptor.capture());
        assertThat(cartCaptor.getValue().getUser()).isEqualTo(user);
        assertThat(cartCaptor.getValue().getCreatedAt()).isNotNull();
        assertThat(cartCaptor.getValue().getUpdatedAt()).isNotNull();
        assertThat(result.items()).isEmpty();
        assertThat(result.totalPrice()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void deleteCart_shouldDeleteItemsAndCart() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));

        cartService.deleteCart(userDetails);

        verify(cartItemRepository).deleteAllByCart(cart);
        verify(cartRepository).delete(cart);
    }

    @Test
    void deleteCart_shouldDoNothing_whenCartNotFound() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

        cartService.deleteCart(userDetails);

        verify(cartItemRepository, never()).deleteAllByCart(any());
        verify(cartRepository, never()).delete(any());
    }

    @Test
    void addItemToCart_shouldCreateNewItem() {
        CreateCartItemRequest request = new CreateCartItemRequest(100L, 3);
        when(productRepository.findById(100L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByProductAndCart(product, cart)).thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartItemResponse result = cartService.addItemToCart(userDetails, request);

        assertThat(result.productId()).isEqualTo(100L);
        assertThat(result.productName()).isEqualTo("Phone");
        assertThat(result.quantity()).isEqualTo(3);
        assertThat(result.totalPrice()).isEqualByComparingTo("2999.97");
        verify(cartItemRepository).save(any(CartItem.class));
    }

    @Test
    void addItemToCart_shouldReturnExistingItem_whenProductAlreadyInCart() {
        CreateCartItemRequest request = new CreateCartItemRequest(100L, 5);
        when(productRepository.findById(100L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByProductAndCart(product, cart)).thenReturn(Optional.of(cartItem));

        CartItemResponse result = cartService.addItemToCart(userDetails, request);

        assertThat(result.quantity()).isEqualTo(2);
        verify(cartItemRepository, never()).save(any());
    }

    @Test
    void addItemToCart_shouldCreateCart_whenCartDoesNotExist() {
        CreateCartItemRequest request = new CreateCartItemRequest(100L, 1);
        when(productRepository.findById(100L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
        when(userRepository.getReferenceById(USER_ID)).thenReturn(user);
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(cartItemRepository.findByProductAndCart(eq(product), any(Cart.class)))
                .thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartItemResponse result = cartService.addItemToCart(userDetails, request);

        verify(cartRepository).save(any(Cart.class));
        assertThat(result.quantity()).isEqualTo(1);
    }

    @Test
    void addItemToCart_shouldThrow_whenProductNotFound() {
        CreateCartItemRequest request = new CreateCartItemRequest(999L, 1);
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.addItemToCart(userDetails, request))
                .isInstanceOf(ProductNotFoundException.class);

        verifyNoInteractions(cartRepository, cartItemRepository);
    }

    @Test
    void updateItemInCart_shouldUpdateQuantity() {
        UpdateCartItemRequest request = new UpdateCartItemRequest(5);
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findById(1000L)).thenReturn(Optional.of(cartItem));
        when(cartItemRepository.save(any(CartItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartItemResponse result = cartService.updateItemInCart(userDetails, 1000L, request);

        assertThat(result.quantity()).isEqualTo(5);
        assertThat(result.totalPrice()).isEqualByComparingTo("4999.95");
        verify(cartItemRepository).save(cartItem);
    }

    @Test
    void updateItemInCart_shouldThrow_whenItemNotFound() {
        UpdateCartItemRequest request = new UpdateCartItemRequest(5);
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.updateItemInCart(userDetails, 999L, request))
                .isInstanceOf(CartItemNotFoundException.class);

        verify(cartItemRepository, never()).save(any());
    }

    @Test
    void deleteItemInCart_shouldDeleteItem() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));

        cartService.deleteItemInCart(userDetails, 1000L);

        verify(cartItemRepository).deleteCartItemByIdAndCart_Id(1000L, 10L);
    }

    @Test
    void deleteItemInCart_shouldDoNothing_whenCartNotFound() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

        cartService.deleteItemInCart(userDetails, 1000L);

        verify(cartItemRepository, never()).deleteCartItemByIdAndCart_Id(any(), any());
    }
}
