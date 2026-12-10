package edu.lcaitlyn.MarketHub.payment.service;

import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.checkout.exception.CheckoutExpiredException;
import edu.lcaitlyn.MarketHub.checkout.exception.CheckoutNotFound;
import edu.lcaitlyn.MarketHub.checkout.repository.CheckoutRepository;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.enums.CheckoutStatus;
import edu.lcaitlyn.MarketHub.enums.OrderStatus;
import edu.lcaitlyn.MarketHub.enums.PaymentStatus;
import edu.lcaitlyn.MarketHub.order.entity.Order;
import edu.lcaitlyn.MarketHub.order.entity.OrderItem;
import edu.lcaitlyn.MarketHub.order.repository.OrderItemRepository;
import edu.lcaitlyn.MarketHub.order.repository.OrderRepository;
import edu.lcaitlyn.MarketHub.payment.dto.PaymentResponse;
import edu.lcaitlyn.MarketHub.payment.entity.Payment;
import edu.lcaitlyn.MarketHub.payment.repository.PaymentRepository;
import edu.lcaitlyn.MarketHub.payment.utils.PaymentMapper;
import edu.lcaitlyn.MarketHub.product.entity.Product;
import edu.lcaitlyn.MarketHub.product.repository.ProductRepository;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    private static final Long USER_ID = 1L;
    private static final Long CHECKOUT_ID = 5L;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private CheckoutRepository checkoutRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomUserDetails userDetails;

    private PaymentServiceImpl paymentService;

    private User user;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentServiceImpl(
                paymentRepository, new PaymentMapper(), checkoutRepository,
                orderRepository, orderItemRepository, productRepository, userRepository);

        user = new User();
        user.setId(USER_ID);

        lenient().when(userDetails.getId()).thenReturn(USER_ID);
        lenient().when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
    }

    @Test
    void pay_shouldConfirmPaymentAndSale() {
        Checkout checkout = checkout(CheckoutStatus.PENDING_PAYMENT, LocalDateTime.now().plusMinutes(10));
        Order order = order(10L, checkout);
        OrderItem item = orderItem(100L, order, 1000L, 2);

        when(checkoutRepository.findByIdAndUser(CHECKOUT_ID, user)).thenReturn(Optional.of(checkout));
        when(checkoutRepository.tryUpdateStatus(eq(CHECKOUT_ID), eq(CheckoutStatus.PENDING_PAYMENT), eq(CheckoutStatus.PAID), any(LocalDateTime.class)))
                .thenReturn(1);
        when(orderRepository.findAllByCheckout(checkout)).thenReturn(List.of(order));
        when(orderItemRepository.findAllByOrder(order)).thenReturn(List.of(item));
        when(productRepository.confirmSale(1000L, 2)).thenReturn(1);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response = paymentService.pay(CHECKOUT_ID, userDetails);

        assertThat(response.paymentStatus()).isEqualTo(PaymentStatus.SUCCEEDED);
        assertThat(response.checkoutId()).isEqualTo(CHECKOUT_ID);
        assertThat(response.amount()).isEqualByComparingTo("100.00");
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.PAID);
        verify(productRepository).confirmSale(1000L, 2);
    }

    @Test
    void pay_shouldReturnExistingPaymentWhenAlreadyPaid() {
        Checkout checkout = checkout(CheckoutStatus.PAID, LocalDateTime.now().plusMinutes(10));
        Payment payment = payment(checkout);

        when(checkoutRepository.findByIdAndUser(CHECKOUT_ID, user)).thenReturn(Optional.of(checkout));
        when(paymentRepository.findByCheckout(checkout)).thenReturn(Optional.of(payment));

        PaymentResponse response = paymentService.pay(CHECKOUT_ID, userDetails);

        assertThat(response.paymentStatus()).isEqualTo(PaymentStatus.SUCCEEDED);
        verify(checkoutRepository, never()).tryUpdateStatus(any(), any(), any(), any());
        verifyNoInteractions(productRepository, orderRepository, orderItemRepository);
    }

    @Test
    void pay_shouldThrowWhenCheckoutExpiredByTime() {
        Checkout checkout = checkout(CheckoutStatus.PENDING_PAYMENT, LocalDateTime.now().minusMinutes(1));

        when(checkoutRepository.findByIdAndUser(CHECKOUT_ID, user)).thenReturn(Optional.of(checkout));

        assertThatThrownBy(() -> paymentService.pay(CHECKOUT_ID, userDetails))
                .isInstanceOf(CheckoutExpiredException.class);

        verify(checkoutRepository, never()).tryUpdateStatus(any(), any(), any(), any());
        verifyNoInteractions(productRepository, orderRepository, orderItemRepository);
    }

    @Test
    void pay_shouldThrowWhenStatusUpdateLostRace() {
        Checkout checkout = checkout(CheckoutStatus.PENDING_PAYMENT, LocalDateTime.now().plusMinutes(10));

        when(checkoutRepository.findByIdAndUser(CHECKOUT_ID, user)).thenReturn(Optional.of(checkout));
        when(checkoutRepository.tryUpdateStatus(eq(CHECKOUT_ID), eq(CheckoutStatus.PENDING_PAYMENT), eq(CheckoutStatus.PAID), any(LocalDateTime.class)))
                .thenReturn(0);

        assertThatThrownBy(() -> paymentService.pay(CHECKOUT_ID, userDetails))
                .isInstanceOf(CheckoutExpiredException.class);

        verifyNoInteractions(productRepository, orderRepository, orderItemRepository);
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void pay_shouldThrowWhenCheckoutNotFound() {
        when(checkoutRepository.findByIdAndUser(CHECKOUT_ID, user)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.pay(CHECKOUT_ID, userDetails))
                .isInstanceOf(CheckoutNotFound.class);

        verifyNoInteractions(productRepository, orderRepository, orderItemRepository, paymentRepository);
    }

    private Checkout checkout(CheckoutStatus status, LocalDateTime expiresAt) {
        Checkout checkout = new Checkout();
        checkout.setId(CHECKOUT_ID);
        checkout.setStatus(status);
        checkout.setTotalAmount(new BigDecimal("100.00"));
        checkout.setIdempotencyKey("key-1");
        checkout.setExpiresAt(expiresAt);
        return checkout;
    }

    private Order order(Long id, Checkout checkout) {
        Order order = new Order();
        order.setId(id);
        order.setCheckout(checkout);
        order.setOrderStatus(OrderStatus.PENDING_PAYMENT);
        return order;
    }

    private OrderItem orderItem(Long id, Order order, Long productId, int quantity) {
        Product product = new Product();
        product.setId(productId);

        OrderItem orderItem = new OrderItem();
        orderItem.setId(id);
        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(quantity);
        return orderItem;
    }

    private Payment payment(Checkout checkout) {
        Payment payment = new Payment();
        payment.setId(50L);
        payment.setCheckout(checkout);
        payment.setPaymentStatus(PaymentStatus.SUCCEEDED);
        payment.setAmount(checkout.getTotalAmount());
        payment.setIdempotencyKey(checkout.getIdempotencyKey());
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());
        return payment;
    }
}
