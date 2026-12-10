package edu.lcaitlyn.MarketHub.checkout.service;

import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.enums.OrderStatus;
import edu.lcaitlyn.MarketHub.order.entity.Order;
import edu.lcaitlyn.MarketHub.order.entity.OrderItem;
import edu.lcaitlyn.MarketHub.order.repository.OrderItemRepository;
import edu.lcaitlyn.MarketHub.order.repository.OrderRepository;
import edu.lcaitlyn.MarketHub.product.entity.Product;
import edu.lcaitlyn.MarketHub.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckoutCompensationServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private ProductRepository productRepository;

    private CheckoutCompensationService compensationService;

    @BeforeEach
    void setUp() {
        compensationService = new CheckoutCompensationService(orderRepository, orderItemRepository, productRepository);
    }

    @Test
    void cancelsOrdersAndReleasesReservations() {
        Checkout checkout = new Checkout();
        checkout.setId(1L);

        Order firstOrder = order(10L, checkout);
        Order secondOrder = order(20L, checkout);
        OrderItem firstItem = orderItem(100L, firstOrder, 1000L, 2);
        OrderItem secondItem = orderItem(101L, firstOrder, 2000L, 5);
        OrderItem thirdItem = orderItem(200L, secondOrder, 3000L, 1);

        when(orderRepository.findAllByCheckout(checkout)).thenReturn(List.of(firstOrder, secondOrder));
        when(orderItemRepository.findAllByOrder(firstOrder)).thenReturn(List.of(firstItem, secondItem));
        when(orderItemRepository.findAllByOrder(secondOrder)).thenReturn(List.of(thirdItem));

        compensationService.cancelOrdersAndReleaseStock(checkout);

        assertThat(firstOrder.getOrderStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(secondOrder.getOrderStatus()).isEqualTo(OrderStatus.CANCELLED);
        verify(productRepository).releaseReservation(1000L, 2);
        verify(productRepository).releaseReservation(2000L, 5);
        verify(productRepository).releaseReservation(3000L, 1);
        verify(orderRepository).save(firstOrder);
        verify(orderRepository).save(secondOrder);
    }

    @Test
    void doesNothingWhenCheckoutHasNoOrders() {
        Checkout checkout = new Checkout();
        checkout.setId(1L);

        when(orderRepository.findAllByCheckout(checkout)).thenReturn(List.of());

        compensationService.cancelOrdersAndReleaseStock(checkout);

        verifyNoInteractions(orderItemRepository, productRepository);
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
}
