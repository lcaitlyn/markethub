package edu.lcaitlyn.MarketHub.payment.service;

import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.checkout.exception.CheckoutExpiredException;
import edu.lcaitlyn.MarketHub.checkout.exception.CheckoutNotFound;
import edu.lcaitlyn.MarketHub.checkout.repository.CheckoutRepository;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.enums.CheckoutStatus;
import edu.lcaitlyn.MarketHub.enums.OrderStatus;
import edu.lcaitlyn.MarketHub.order.entity.Order;
import edu.lcaitlyn.MarketHub.order.entity.OrderItem;
import edu.lcaitlyn.MarketHub.order.repository.OrderItemRepository;
import edu.lcaitlyn.MarketHub.order.repository.OrderRepository;
import edu.lcaitlyn.MarketHub.payment.dto.PaymentResponse;
import edu.lcaitlyn.MarketHub.payment.entity.Payment;
import edu.lcaitlyn.MarketHub.payment.repository.PaymentRepository;
import edu.lcaitlyn.MarketHub.payment.utils.PaymentMapper;
import edu.lcaitlyn.MarketHub.product.repository.ProductRepository;
import edu.lcaitlyn.MarketHub.user.entity.User;
import edu.lcaitlyn.MarketHub.user.exceptions.UserNotFoundException;
import edu.lcaitlyn.MarketHub.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    private final PaymentMapper paymentMapper;

    private final CheckoutRepository checkoutRepository;

    private final OrderRepository orderRepository;

    private final OrderItemRepository orderItemRepository;

    private final ProductRepository productRepository;

    private final UserRepository userRepository;

    @Transactional
    @Override
    public PaymentResponse pay(Long checkoutId, CustomUserDetails userDetails) {
        User user = userRepository
                .findById(userDetails.getId())
                .orElseThrow(UserNotFoundException::new);

        Checkout checkout = checkoutRepository
                .findByIdAndUser(checkoutId, user)
                .orElseThrow(() -> new CheckoutNotFound(checkoutId));

        if (checkout.getStatus() == CheckoutStatus.PAID) {
            Payment payment = paymentRepository
                    .findByCheckout(checkout)
                    .orElseThrow(() -> new IllegalStateException("Paid checkout '" + checkoutId + "' has no payment"));
            return paymentMapper.toDto(payment);
        }

        if (checkout.getStatus() != CheckoutStatus.PENDING_PAYMENT
                || checkout.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new CheckoutExpiredException(checkoutId);

        int updatedRows = checkoutRepository.tryUpdateStatus(
                checkout.getId(), CheckoutStatus.PENDING_PAYMENT, CheckoutStatus.PAID, LocalDateTime.now());
        if (updatedRows == 0)
            throw new CheckoutExpiredException(checkoutId);

        List<Order> orders = orderRepository.findAllByCheckout(checkout);
        orders.forEach(this::confirmOrder);

        return paymentMapper.toDto(paymentRepository.save(Payment.succeeded(checkout)));
    }

    private void confirmOrder(Order order) {
        order.setOrderStatus(OrderStatus.PAID);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        List<OrderItem> items = orderItemRepository.findAllByOrder(order);
        items.forEach(item -> {
            int updatedRows = productRepository.confirmSale(item.getProduct().getId(), item.getQuantity());
            if (updatedRows == 0)
                throw new IllegalStateException("Reserved stock is missing for product '" + item.getProduct().getId() + "'");
        });
    }
}
