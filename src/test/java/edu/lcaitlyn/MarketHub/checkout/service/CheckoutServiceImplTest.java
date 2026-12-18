package edu.lcaitlyn.MarketHub.checkout.service;

import edu.lcaitlyn.MarketHub.address.entity.Address;
import edu.lcaitlyn.MarketHub.address.exception.AddressNotFound;
import edu.lcaitlyn.MarketHub.address.repository.AddressRepository;
import edu.lcaitlyn.MarketHub.cart.entity.Cart;
import edu.lcaitlyn.MarketHub.cart.entity.CartItem;
import edu.lcaitlyn.MarketHub.cart.exception.CartNotFoundException;
import edu.lcaitlyn.MarketHub.cart.repository.CartItemRepository;
import edu.lcaitlyn.MarketHub.cart.repository.CartRepository;
import edu.lcaitlyn.MarketHub.cart.service.CartService;
import edu.lcaitlyn.MarketHub.checkout.config.CheckoutProperties;
import edu.lcaitlyn.MarketHub.checkout.dto.CheckoutRequest;
import edu.lcaitlyn.MarketHub.checkout.dto.CheckoutResponse;
import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.checkout.exception.CheckoutNotCancellableException;
import edu.lcaitlyn.MarketHub.checkout.exception.CheckoutNotFound;
import edu.lcaitlyn.MarketHub.checkout.exception.EmptyCartException;
import edu.lcaitlyn.MarketHub.checkout.exception.IdempotencyKeyConflictException;
import edu.lcaitlyn.MarketHub.checkout.exception.OutOfStockException;
import edu.lcaitlyn.MarketHub.checkout.repository.CheckoutRepository;
import edu.lcaitlyn.MarketHub.checkout.utils.CheckoutMapper;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.enums.CheckoutStatus;
import edu.lcaitlyn.MarketHub.enums.OrderStatus;
import edu.lcaitlyn.MarketHub.order.dto.OrderResponse;
import edu.lcaitlyn.MarketHub.order.service.OrderService;
import edu.lcaitlyn.MarketHub.product.entity.Product;
import edu.lcaitlyn.MarketHub.product.repository.ProductRepository;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import edu.lcaitlyn.MarketHub.user.entity.User;
import edu.lcaitlyn.MarketHub.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceImplTest {

    private static final Long USER_ID = 1L;
    private static final Long CHECKOUT_ID = 5L;
    private static final String KEY = "idem-key-1";

    @Mock
    private CheckoutRepository checkoutRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderService orderService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private CheckoutMapper checkoutMapper;

    @Mock
    private CartService cartService;

    @Mock
    private CheckoutCompensationService compensationService;

    @Mock
    private CustomUserDetails userDetails;

    private CheckoutServiceImpl checkoutService;

    private User user;

    @BeforeEach
    void setUp() {
        checkoutService = new CheckoutServiceImpl(
                checkoutRepository, cartRepository, cartItemRepository, productRepository,
                orderService, userRepository, addressRepository, checkoutMapper,
                cartService, compensationService, new CheckoutProperties());

        user = new User();
        user.setId(USER_ID);

        lenient().when(userDetails.getId()).thenReturn(USER_ID);
        lenient().when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        lenient().when(checkoutMapper.toDto(any(Checkout.class), anyList())).thenAnswer(invocation -> {
            Checkout checkout = invocation.getArgument(0);
            List<OrderResponse> orders = invocation.getArgument(1);
            return new CheckoutResponse(
                    checkout.getId(), checkout.getUser().getId(), orders, null,
                    checkout.getStatus(), checkout.getTotalAmount(),
                    checkout.getCreatedAt(), checkout.getUpdatedAt(), checkout.getExpiresAt());
        });
    }

    @Test
    void createCheckout_shouldCreateCheckoutWithOrdersAndReservations() {
        Cart cart = new Cart();
        cart.setId(20L);
        Address address = new Address();
        address.setId(10L);
        CartItem firstItem = cartItem(100L, cart, 1000L, 100L, "100.00", 2);
        CartItem secondItem = cartItem(101L, cart, 2000L, 200L, "50.00", 1);

        when(checkoutRepository.findByIdempotencyKey(KEY)).thenReturn(Optional.empty());
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(addressRepository.findByIdAndUser(10L, user)).thenReturn(Optional.of(address));
        when(cartItemRepository.findAllByCartWithProducts(cart)).thenReturn(List.of(firstItem, secondItem));
        when(productRepository.reserveStock(any(), eq(2))).thenReturn(1);
        when(productRepository.reserveStock(any(), eq(1))).thenReturn(1);
        when(checkoutRepository.save(any(Checkout.class))).thenAnswer(invocation -> {
            Checkout checkout = invocation.getArgument(0);
            checkout.setId(CHECKOUT_ID);
            return checkout;
        });
        when(orderService.createOrders(any(Checkout.class), any())).thenReturn(List.of());

        CheckoutResponse response = checkoutService.createCheckout(new CheckoutRequest(10L), KEY, userDetails);

        assertThat(response.id()).isEqualTo(CHECKOUT_ID);
        assertThat(response.userId()).isEqualTo(USER_ID);
        assertThat(response.status()).isEqualTo(CheckoutStatus.PENDING_PAYMENT);
        assertThat(response.totalAmount()).isEqualByComparingTo("250.00");
        verify(productRepository).reserveStock(1000L, 2);
        verify(productRepository).reserveStock(2000L, 1);
        verify(cartService).deleteCart(userDetails);
    }

    @Test
    void createCheckout_shouldReturnExistingCheckout_whenKeyAlreadyUsed() {
        Checkout existing = checkout(USER_ID, CheckoutStatus.PENDING_PAYMENT);

        when(checkoutRepository.findByIdempotencyKey(KEY)).thenReturn(Optional.of(existing));
        when(orderService.getOrders(existing)).thenReturn(List.of());

        CheckoutResponse response = checkoutService.createCheckout(new CheckoutRequest(10L), KEY, userDetails);

        assertThat(response.id()).isEqualTo(CHECKOUT_ID);
        verify(checkoutRepository, never()).save(any());
        verify(productRepository, never()).reserveStock(any(), eq(0));
        verify(orderService, never()).createOrders(any(), any());
        verify(cartService, never()).deleteCart(any());
        verifyNoInteractions(cartRepository, cartItemRepository, addressRepository);
    }

    @Test
    void createCheckout_shouldThrowConflict_whenKeyBelongsToAnotherUser() {
        Checkout foreign = checkout(99L, CheckoutStatus.PENDING_PAYMENT);

        when(checkoutRepository.findByIdempotencyKey(KEY)).thenReturn(Optional.of(foreign));

        assertThatThrownBy(() -> checkoutService.createCheckout(new CheckoutRequest(10L), KEY, userDetails))
                .isInstanceOf(IdempotencyKeyConflictException.class);

        verify(checkoutRepository, never()).save(any());
        verifyNoInteractions(cartRepository, orderService, cartService);
    }

    @Test
    void createCheckout_shouldThrow_whenCartNotFound() {
        when(checkoutRepository.findByIdempotencyKey(KEY)).thenReturn(Optional.empty());
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> checkoutService.createCheckout(new CheckoutRequest(10L), KEY, userDetails))
                .isInstanceOf(CartNotFoundException.class);

        verify(checkoutRepository, never()).save(any());
    }

    @Test
    void createCheckout_shouldThrow_whenAddressNotFound() {
        Cart cart = new Cart();
        cart.setId(20L);

        when(checkoutRepository.findByIdempotencyKey(KEY)).thenReturn(Optional.empty());
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(addressRepository.findByIdAndUser(10L, user)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> checkoutService.createCheckout(new CheckoutRequest(10L), KEY, userDetails))
                .isInstanceOf(AddressNotFound.class);

        verify(checkoutRepository, never()).save(any());
    }

    @Test
    void createCheckout_shouldThrow_whenCartIsEmpty() {
        Cart cart = new Cart();
        cart.setId(20L);
        Address address = new Address();
        address.setId(10L);

        when(checkoutRepository.findByIdempotencyKey(KEY)).thenReturn(Optional.empty());
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(addressRepository.findByIdAndUser(10L, user)).thenReturn(Optional.of(address));
        when(cartItemRepository.findAllByCartWithProducts(cart)).thenReturn(List.of());

        assertThatThrownBy(() -> checkoutService.createCheckout(new CheckoutRequest(10L), KEY, userDetails))
                .isInstanceOf(EmptyCartException.class);

        verify(productRepository, never()).reserveStock(any(), any(Integer.class));
        verify(checkoutRepository, never()).save(any());
    }

    @Test
    void createCheckout_shouldThrow_whenOutOfStock() {
        Cart cart = new Cart();
        cart.setId(20L);
        Address address = new Address();
        address.setId(10L);
        CartItem item = cartItem(100L, cart, 1000L, 100L, "100.00", 2);

        when(checkoutRepository.findByIdempotencyKey(KEY)).thenReturn(Optional.empty());
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(addressRepository.findByIdAndUser(10L, user)).thenReturn(Optional.of(address));
        when(cartItemRepository.findAllByCartWithProducts(cart)).thenReturn(List.of(item));
        when(productRepository.reserveStock(1000L, 2)).thenReturn(0);

        assertThatThrownBy(() -> checkoutService.createCheckout(new CheckoutRequest(10L), KEY, userDetails))
                .isInstanceOf(OutOfStockException.class);

        verify(checkoutRepository, never()).save(any());
        verify(orderService, never()).createOrders(any(), any());
        verify(cartService, never()).deleteCart(any());
    }

    @Test
    void getCheckout_shouldReturnCheckout() {
        Checkout checkout = checkout(USER_ID, CheckoutStatus.PENDING_PAYMENT);

        when(checkoutRepository.findByIdAndUser(CHECKOUT_ID, user)).thenReturn(Optional.of(checkout));
        when(orderService.getOrders(checkout)).thenReturn(List.of());

        CheckoutResponse response = checkoutService.getCheckout(CHECKOUT_ID, userDetails);

        assertThat(response.id()).isEqualTo(CHECKOUT_ID);
        assertThat(response.status()).isEqualTo(CheckoutStatus.PENDING_PAYMENT);
    }

    @Test
    void getCheckout_shouldThrow_whenNotFound() {
        when(checkoutRepository.findByIdAndUser(CHECKOUT_ID, user)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> checkoutService.getCheckout(CHECKOUT_ID, userDetails))
                .isInstanceOf(CheckoutNotFound.class);
    }

    @Test
    void getCheckouts_shouldGroupOrdersByCheckoutId() {
        Checkout first = checkout(USER_ID, CheckoutStatus.PENDING_PAYMENT);
        Checkout second = checkout(USER_ID, CheckoutStatus.PAID);
        second.setId(6L);

        List<Checkout> checkouts = List.of(first, second);
        List<OrderResponse> orders = List.of(
                new OrderResponse(8L, 5L, 1L, List.of(), OrderStatus.PENDING_PAYMENT, BigDecimal.TEN, null, null),
                new OrderResponse(9L, 5L, 2L, List.of(), OrderStatus.PENDING_PAYMENT, BigDecimal.ONE, null, null),
                new OrderResponse(3L, 6L, 1L, List.of(), OrderStatus.PAID, BigDecimal.ONE, null, null)
        );

        when(checkoutRepository.findAllByUserOrderByCreatedAtDesc(user)).thenReturn(checkouts);
        when(orderService.getOrdersByCheckouts(checkouts)).thenReturn(orders);

        List<CheckoutResponse> result = checkoutService.getCheckouts(userDetails);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).orders()).extracting(OrderResponse::id).containsExactly(8L, 9L);
        assertThat(result.get(1).orders()).extracting(OrderResponse::id).containsExactly(3L);
    }

    @Test
    void cancelCheckout_shouldCancelPendingCheckout() {
        Checkout checkout = checkout(USER_ID, CheckoutStatus.PENDING_PAYMENT);

        when(checkoutRepository.findByIdAndUser(CHECKOUT_ID, user)).thenReturn(Optional.of(checkout));
        when(checkoutRepository.tryUpdateStatus(eq(CHECKOUT_ID), eq(CheckoutStatus.PENDING_PAYMENT), eq(CheckoutStatus.CANCELLED), any(LocalDateTime.class)))
                .thenReturn(1);
        when(orderService.getOrders(checkout)).thenReturn(List.of());

        CheckoutResponse response = checkoutService.cancelCheckout(CHECKOUT_ID, userDetails);

        assertThat(response.status()).isEqualTo(CheckoutStatus.CANCELLED);
        verify(compensationService).cancelOrdersAndReleaseStock(checkout);
    }

    @Test
    void cancelCheckout_shouldReturnExistingState_whenAlreadyCancelled() {
        Checkout checkout = checkout(USER_ID, CheckoutStatus.CANCELLED);

        when(checkoutRepository.findByIdAndUser(CHECKOUT_ID, user)).thenReturn(Optional.of(checkout));
        when(orderService.getOrders(checkout)).thenReturn(List.of());

        CheckoutResponse response = checkoutService.cancelCheckout(CHECKOUT_ID, userDetails);

        assertThat(response.status()).isEqualTo(CheckoutStatus.CANCELLED);
        verify(checkoutRepository, never()).tryUpdateStatus(any(), any(), any(), any());
        verifyNoInteractions(compensationService);
    }

    @Test
    void cancelCheckout_shouldThrow_whenCheckoutIsPaid() {
        Checkout checkout = checkout(USER_ID, CheckoutStatus.PAID);

        when(checkoutRepository.findByIdAndUser(CHECKOUT_ID, user)).thenReturn(Optional.of(checkout));

        assertThatThrownBy(() -> checkoutService.cancelCheckout(CHECKOUT_ID, userDetails))
                .isInstanceOf(CheckoutNotCancellableException.class);

        verify(checkoutRepository, never()).tryUpdateStatus(any(), any(), any(), any());
        verifyNoInteractions(compensationService);
    }

    @Test
    void cancelCheckout_shouldThrow_whenStatusUpdateLostRace() {
        Checkout checkout = checkout(USER_ID, CheckoutStatus.PENDING_PAYMENT);

        when(checkoutRepository.findByIdAndUser(CHECKOUT_ID, user)).thenReturn(Optional.of(checkout));
        when(checkoutRepository.tryUpdateStatus(eq(CHECKOUT_ID), eq(CheckoutStatus.PENDING_PAYMENT), eq(CheckoutStatus.CANCELLED), any(LocalDateTime.class)))
                .thenReturn(0);

        assertThatThrownBy(() -> checkoutService.cancelCheckout(CHECKOUT_ID, userDetails))
                .isInstanceOf(CheckoutNotCancellableException.class);

        verifyNoInteractions(compensationService);
    }

    private Checkout checkout(Long userId, CheckoutStatus status) {
        User owner = new User();
        owner.setId(userId);

        Checkout checkout = new Checkout();
        checkout.setId(CHECKOUT_ID);
        checkout.setUser(owner);
        checkout.setStatus(status);
        checkout.setTotalAmount(new BigDecimal("100.00"));
        checkout.setIdempotencyKey(KEY);
        LocalDateTime now = LocalDateTime.now();
        checkout.setCreatedAt(now);
        checkout.setUpdatedAt(now);
        checkout.setExpiresAt(now.plusMinutes(15));
        return checkout;
    }

    private CartItem cartItem(Long id, Cart cart, Long productId, Long sellerId, String price, int quantity) {
        Seller seller = new Seller();
        seller.setId(sellerId);

        Product product = new Product();
        product.setId(productId);
        product.setSeller(seller);
        product.setPrice(new BigDecimal(price));

        CartItem cartItem = new CartItem();
        cartItem.setId(id);
        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(quantity);
        return cartItem;
    }
}
