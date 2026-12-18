package edu.lcaitlyn.MarketHub.order.service;

import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.enums.OrderStatus;
import edu.lcaitlyn.MarketHub.order.dto.OrderResponse;
import edu.lcaitlyn.MarketHub.order.entity.Order;
import edu.lcaitlyn.MarketHub.order.exception.InvalidOrderStatusTransitionException;
import edu.lcaitlyn.MarketHub.order.repository.OrderItemRepository;
import edu.lcaitlyn.MarketHub.order.repository.OrderRepository;
import edu.lcaitlyn.MarketHub.order.utils.OrderMapper;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import edu.lcaitlyn.MarketHub.seller.repository.SellerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    private static final String EMAIL = "seller@test.com";
    private static final Long ORDER_ID = 10L;

    @Mock
    private SellerRepository sellerRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private CustomUserDetails userDetails;

    private OrderServiceImpl orderService;

    private Seller seller;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(sellerRepository, orderRepository, orderItemRepository, orderMapper);

        seller = new Seller();
        seller.setId(1L);

        when(userDetails.getUsername()).thenReturn(EMAIL);
        when(sellerRepository.findByUserEmail(EMAIL)).thenReturn(Optional.of(seller));
    }

    @Test
    void updateOrder_shouldAllowPaidToProcessing() {
        Order order = order(OrderStatus.PAID);
        when(orderRepository.findByIdAndSeller(ORDER_ID, seller)).thenReturn(Optional.of(order));
        when(orderItemRepository.findAllByOrder(order)).thenReturn(List.of());
        when(orderMapper.toDto(any(Order.class), any(), any())).thenReturn(stubResponse(order));

        orderService.updateOrder(ORDER_ID, OrderStatus.PROCESSING, userDetails);

        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.PROCESSING);
        verify(orderRepository).save(order);
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = {"PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"})
    void updateOrder_shouldRejectSellerChangingPendingPayment(OrderStatus target) {
        Order order = order(OrderStatus.PENDING_PAYMENT);
        when(orderRepository.findByIdAndSeller(ORDER_ID, seller)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateOrder(ORDER_ID, target, userDetails))
                .isInstanceOf(InvalidOrderStatusTransitionException.class);

        verify(orderRepository, never()).save(any());
    }

    @Test
    void updateOrder_shouldRejectSkippingStep() {
        Order order = order(OrderStatus.PAID);
        when(orderRepository.findByIdAndSeller(ORDER_ID, seller)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateOrder(ORDER_ID, OrderStatus.DELIVERED, userDetails))
                .isInstanceOf(InvalidOrderStatusTransitionException.class);

        verify(orderRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = {"DELIVERED", "CANCELLED"})
    void updateOrder_shouldRejectChangingTerminalStatus(OrderStatus terminal) {
        Order order = order(terminal);
        when(orderRepository.findByIdAndSeller(ORDER_ID, seller)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateOrder(ORDER_ID, OrderStatus.PROCESSING, userDetails))
                .isInstanceOf(InvalidOrderStatusTransitionException.class);

        verify(orderRepository, never()).save(any());
    }

    @Test
    void updateOrder_shouldBeIdempotent_whenSameStatus() {
        Order order = order(OrderStatus.SHIPPED);
        when(orderRepository.findByIdAndSeller(ORDER_ID, seller)).thenReturn(Optional.of(order));
        when(orderItemRepository.findAllByOrder(order)).thenReturn(List.of());
        when(orderMapper.toDto(any(Order.class), any(), any())).thenReturn(stubResponse(order));

        orderService.updateOrder(ORDER_ID, OrderStatus.SHIPPED, userDetails);

        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.SHIPPED);
    }

    private Order order(OrderStatus status) {
        Order order = new Order();
        order.setId(ORDER_ID);
        order.setSeller(seller);
        order.setCheckout(new Checkout());
        order.setOrderStatus(status);
        return order;
    }

    private OrderResponse stubResponse(Order order) {
        return new OrderResponse(order.getId(), null, 1L, List.of(), order.getOrderStatus(), null, null, null);
    }
}
