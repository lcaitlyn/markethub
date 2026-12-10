package edu.lcaitlyn.MarketHub.order.service;

import edu.lcaitlyn.MarketHub.cart.entity.CartItem;
import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.enums.OrderStatus;
import edu.lcaitlyn.MarketHub.order.dto.OrderItemResponse;
import edu.lcaitlyn.MarketHub.order.dto.OrderResponse;
import edu.lcaitlyn.MarketHub.order.entity.Order;
import edu.lcaitlyn.MarketHub.order.entity.OrderItem;
import edu.lcaitlyn.MarketHub.order.exception.OrderNotFound;
import edu.lcaitlyn.MarketHub.order.repository.OrderItemRepository;
import edu.lcaitlyn.MarketHub.order.repository.OrderRepository;
import edu.lcaitlyn.MarketHub.order.utils.OrderMapper;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import edu.lcaitlyn.MarketHub.seller.exceptions.UserIsNotSellerException;
import edu.lcaitlyn.MarketHub.seller.repository.SellerRepository;
import edu.lcaitlyn.MarketHub.user.entity.User;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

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

    //     todo проверить везде на @Transactional. Вообще на GET наверное нет смысла @Transactional вешать
    @Transactional
    @Override
    public Page<OrderResponse> getOrders(Pageable pageable, CustomUserDetails userDetails) {
        Seller seller = sellerRepository
                .findByUserEmail(userDetails.getUsername())
                .orElseThrow(UserIsNotSellerException::new);

        return orderRepository
                .findAllBySeller(seller, pageable)
                .map(order -> {
                    List<OrderItem> orderItems = orderItemRepository.findAllByOrder(order);
                    return orderMapper.toDto(order, seller.getId(), orderItems);
                });
    }

    @Transactional
    @Override
    public List<OrderResponse> getOrders(Checkout checkout) {
        return orderRepository
                .findAllByCheckout(checkout).stream()
                .map(order -> {
                    List<OrderItem> orderItems = orderItemRepository.findAllByOrder(order);
                    return orderMapper.toDto(order, order.getSeller().getId(), orderItems);
                }).toList();
    }

    @Transactional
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

//    todo нельзя обновить если статус PAID
    @Transactional
    @Override
    public OrderResponse updateOrder(Long orderId, OrderStatus orderStatus, CustomUserDetails userDetails) {
        Seller seller = sellerRepository
                .findByUserEmail(userDetails.getUsername())
                .orElseThrow(UserIsNotSellerException::new);

        Order order = orderRepository
                .findByIdAndSeller(orderId, seller)
                .orElseThrow(() -> new OrderNotFound(orderId));
        order.setOrderStatus(orderStatus);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        List<OrderItem> orderItems = orderItemRepository.findAllByOrder(order);

        return orderMapper.toDto(order, seller.getId(), orderItems);
    }
}
