package edu.lcaitlyn.MarketHub.order.service;

import edu.lcaitlyn.MarketHub.cart.entity.CartItem;
import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.enums.OrderStatus;
import edu.lcaitlyn.MarketHub.order.dto.OrderResponse;
import edu.lcaitlyn.MarketHub.order.entity.Order;
import edu.lcaitlyn.MarketHub.order.entity.OrderItem;
import edu.lcaitlyn.MarketHub.order.exception.InvalidOrderStatusTransitionException;
import edu.lcaitlyn.MarketHub.order.exception.OrderNotFound;
import edu.lcaitlyn.MarketHub.order.repository.OrderItemRepository;
import edu.lcaitlyn.MarketHub.order.repository.OrderRepository;
import edu.lcaitlyn.MarketHub.order.utils.OrderMapper;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import edu.lcaitlyn.MarketHub.seller.exceptions.UserIsNotSellerException;
import edu.lcaitlyn.MarketHub.seller.repository.SellerRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final SellerRepository sellerRepository;

    private final OrderRepository orderRepository;

    private final OrderItemRepository orderItemRepository;

    private final OrderMapper orderMapper;

    @Transactional
    @Override
    public List<OrderResponse> createOrders(Checkout checkout, Map<Seller, List<CartItem>> itemsBySeller) {
        return itemsBySeller.entrySet().stream()
                .map(entry -> createOrder(checkout, entry.getKey(), entry.getValue()))
                .toList();
    }

    @Transactional
    @Override
    public OrderResponse createOrder(Checkout checkout, Seller seller, List<CartItem> cartItems) {
        BigDecimal totalOrder = cartItems.stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = orderRepository.save(Order.create(checkout, seller, totalOrder));

        List<OrderItem> orderItems = cartItems.stream()
                .map(cartItem -> orderItemRepository.save(OrderItem.fromCartItem(order, cartItem)))
                .toList();

        return orderMapper.toDto(order, seller.getId(), orderItems);
    }

    @Override
    public Page<OrderResponse> getOrders(Pageable pageable, CustomUserDetails userDetails) {
        Seller seller = sellerRepository
                .findByUserEmail(userDetails.getUsername())
                .orElseThrow(UserIsNotSellerException::new);

        Page<Order> page = orderRepository.findAllBySeller(seller, pageable);
        List<Order> orders = page.getContent();

        if (orders.isEmpty()) {
            return page.map(order -> orderMapper.toDto(order, seller.getId(), List.of()));
        }

        List<OrderItem> allOrderItems = orderItemRepository.findAllByOrderIn(orders);

        Map<Long, List<OrderItem>> itemsByOrderId = allOrderItems.stream()
                .collect(Collectors.groupingBy(orderItem -> orderItem.getOrder().getId()));

        return page.map(order -> {
            List<OrderItem> items = itemsByOrderId.getOrDefault(order.getId(), List.of());
            return orderMapper.toDto(order, seller.getId(), items);
        });
    }

    @Override
    public List<OrderResponse> getOrders(Checkout checkout) {
        return getOrdersByCheckouts(List.of(checkout));
    }

    @Transactional
    @Override
    public List<OrderResponse> getOrdersByCheckouts(List<Checkout> checkouts) {
        List<Order> allByCheckoutIn = orderRepository.findAllByCheckoutIn(checkouts);

        if (allByCheckoutIn.isEmpty()) return List.of();

        List<OrderItem> allOrderItems = orderItemRepository.findAllByOrderIn(allByCheckoutIn);

        Map<Long, List<OrderItem>> itemsByOrderId = allOrderItems.stream()
                .collect(Collectors.groupingBy(orderItem -> orderItem.getOrder().getId()));

        return allByCheckoutIn.stream().map(order -> {
            List<OrderItem> items = itemsByOrderId.getOrDefault(order.getId(), List.of());
            return orderMapper.toDto(order, order.getSeller().getId(), items);
        }).toList();
    }

    @Override
    public OrderResponse getOrder(Long orderId, CustomUserDetails userDetails) {
        Seller seller = sellerRepository
                .findByUserEmail(userDetails.getUsername())
                .orElseThrow(UserIsNotSellerException::new);


        Order order = orderRepository
                .findByIdAndSeller(orderId, seller)
                .orElseThrow(() -> new OrderNotFound(orderId));

        List<OrderItem> orderItems = orderItemRepository.findAllByOrder(order);

        return orderMapper.toDto(order, seller.getId(), orderItems);
    }

    @Transactional
    @Override
    public OrderResponse updateOrder(Long orderId, OrderStatus orderStatus, CustomUserDetails userDetails) {
        Seller seller = sellerRepository
                .findByUserEmail(userDetails.getUsername())
                .orElseThrow(UserIsNotSellerException::new);

        Order order = orderRepository
                .findByIdAndSeller(orderId, seller)
                .orElseThrow(() -> new OrderNotFound(orderId));

        OrderStatus currentStatus = order.getOrderStatus();
        if (currentStatus != orderStatus && !currentStatus.canTransitionTo(orderStatus)) {
            throw new InvalidOrderStatusTransitionException(currentStatus, orderStatus);
        }

        order.setOrderStatus(orderStatus);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        List<OrderItem> orderItems = orderItemRepository.findAllByOrder(order);

        return orderMapper.toDto(order, seller.getId(), orderItems);
    }
}
