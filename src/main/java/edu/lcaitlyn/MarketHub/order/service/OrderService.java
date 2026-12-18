package edu.lcaitlyn.MarketHub.order.service;

import edu.lcaitlyn.MarketHub.cart.entity.CartItem;
import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.enums.OrderStatus;
import edu.lcaitlyn.MarketHub.order.dto.OrderResponse;
import edu.lcaitlyn.MarketHub.order.entity.Order;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import edu.lcaitlyn.MarketHub.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface OrderService {
    OrderResponse createOrder(Checkout checkout, Seller seller, List<CartItem> cartItems);
    List<OrderResponse> createOrders(Checkout checkout, Map<Seller, List<CartItem>> itemsBySeller);
    Page<OrderResponse> getOrders(Pageable pageable, CustomUserDetails userDetails);
    List<OrderResponse> getOrders(Checkout checkout);
    List<OrderResponse> getOrdersByCheckouts(List<Checkout> checkouts);
    OrderResponse getOrder(Long orderId, CustomUserDetails userDetails);
    OrderResponse updateOrder(Long orderId, OrderStatus orderStatus, CustomUserDetails userDetails);
}
