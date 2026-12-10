package edu.lcaitlyn.MarketHub.checkout.service;

import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.enums.OrderStatus;
import edu.lcaitlyn.MarketHub.order.entity.Order;
import edu.lcaitlyn.MarketHub.order.entity.OrderItem;
import edu.lcaitlyn.MarketHub.order.repository.OrderItemRepository;
import edu.lcaitlyn.MarketHub.order.repository.OrderRepository;
import edu.lcaitlyn.MarketHub.product.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class CheckoutCompensationService {

    private final OrderRepository orderRepository;

    private final OrderItemRepository orderItemRepository;

    private final ProductRepository productRepository;

    @Transactional
    public void cancelOrdersAndReleaseStock(Checkout checkout) {
        List<Order> orders = orderRepository.findAllByCheckout(checkout);
        orders.forEach(order -> {
            releaseReservations(order);
            order.setOrderStatus(OrderStatus.CANCELLED);
            order.setUpdatedAt(LocalDateTime.now());
            orderRepository.save(order);
        });
    }

    private void releaseReservations(Order order) {
        List<OrderItem> orderItems = orderItemRepository.findAllByOrder(order);
        orderItems.forEach(item ->
                productRepository.releaseReservation(item.getProduct().getId(), item.getQuantity()));
    }
}
