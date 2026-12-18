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
import edu.lcaitlyn.MarketHub.order.dto.OrderResponse;
import edu.lcaitlyn.MarketHub.order.service.OrderService;
import edu.lcaitlyn.MarketHub.product.repository.ProductRepository;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import edu.lcaitlyn.MarketHub.user.entity.User;
import edu.lcaitlyn.MarketHub.user.exceptions.UserNotFoundException;
import edu.lcaitlyn.MarketHub.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class CheckoutServiceImpl implements CheckoutService {

    private final CheckoutRepository checkoutRepository;

    private final CartRepository cartRepository;

    private final CartItemRepository cartItemRepository;

    private final ProductRepository productRepository;

    private final OrderService orderService;

    private final UserRepository userRepository;

    private final AddressRepository addressRepository;

    private final CheckoutMapper checkoutMapper;

    private final CartService cartService;

    private final CheckoutCompensationService compensationService;

    private final CheckoutProperties checkoutProperties;

    @Transactional
    @Override
    public CheckoutResponse getCheckout(Long checkoutId, CustomUserDetails userDetails) {
        User user = userRepository
                .findById(userDetails.getId())
                .orElseThrow(UserNotFoundException::new);

        Checkout checkout = checkoutRepository
                .findByIdAndUser(checkoutId, user)
                .orElseThrow(() -> new CheckoutNotFound(checkoutId));

        List<OrderResponse> orders = orderService.getOrders(checkout);

        return checkoutMapper.toDto(checkout, orders);
    }

    @Transactional
    @Override
    public List<CheckoutResponse> getCheckouts(CustomUserDetails userDetails) {
        User user = userRepository
                .findById(userDetails.getId())
                .orElseThrow(UserNotFoundException::new);

        List<Checkout> checkouts = checkoutRepository.findAllByUserOrderByCreatedAtDesc(user);

        List<OrderResponse> ordersByCheckouts = orderService.getOrdersByCheckouts(checkouts);

        Map<Long, List<OrderResponse>> orderResponsesById = ordersByCheckouts.stream()
                .collect(Collectors.groupingBy(OrderResponse::checkoutId));

        return checkouts.stream().map(checkout -> {
            List<OrderResponse> orderResponses = orderResponsesById.getOrDefault(checkout.getId(), List.of());
            return checkoutMapper.toDto(checkout, orderResponses);
        }).toList();
    }

    @Override
    @Transactional
    public CheckoutResponse cancelCheckout(Long checkoutId, CustomUserDetails userDetails) {
        User user = userRepository
                .findById(userDetails.getId())
                .orElseThrow(UserNotFoundException::new);

        Checkout checkout = checkoutRepository
                .findByIdAndUser(checkoutId, user)
                .orElseThrow(() -> new CheckoutNotFound(checkoutId));

        if (checkout.getStatus() == CheckoutStatus.CANCELLED)
            return checkoutMapper.toDto(checkout, orderService.getOrders(checkout));

        if (checkout.getStatus() != CheckoutStatus.PENDING_PAYMENT)
            throw new CheckoutNotCancellableException(checkoutId);

        LocalDateTime now = LocalDateTime.now();
        int updatedRows = checkoutRepository.tryUpdateStatus(
                checkoutId, CheckoutStatus.PENDING_PAYMENT, CheckoutStatus.CANCELLED, now);
        if (updatedRows == 0)
            throw new CheckoutNotCancellableException(checkoutId);

        compensationService.cancelOrdersAndReleaseStock(checkout);

        checkout.setStatus(CheckoutStatus.CANCELLED);
        checkout.setUpdatedAt(now);

        return checkoutMapper.toDto(checkout, orderService.getOrders(checkout));
    }

    @Transactional
    @Override
    public CheckoutResponse createCheckout(CheckoutRequest checkoutRequest, String idempotencyKey, CustomUserDetails userDetails) {
        User user = userRepository
                .findById(userDetails.getId())
                .orElseThrow(UserNotFoundException::new);

        Optional<CheckoutResponse> replay = findReplay(idempotencyKey, user);
        if (replay.isPresent()) return replay.get();

        Cart cart = cartRepository
                .findByUserId(user.getId())
                .orElseThrow(CartNotFoundException::new);

        Address address = addressRepository
                .findByIdAndUser(checkoutRequest.addressId(), user)
                .orElseThrow(() -> new AddressNotFound(checkoutRequest.addressId()));

        List<CartItem> items = cartItemRepository.findAllByCartWithProducts(cart);
        if (items.isEmpty()) throw new EmptyCartException();

        BigDecimal totalAmount = calculateTotal(items);

        items.forEach(this::reserveItem);

        Checkout checkout = Checkout.create(user, address, idempotencyKey, totalAmount, checkoutProperties.getExpirationMinutes());
        Checkout savedCheckout = checkoutRepository.save(checkout);

        List<OrderResponse> orders = orderService.createOrders(savedCheckout, groupBySeller(items));

        cartService.deleteCart(userDetails);

        return checkoutMapper.toDto(savedCheckout, orders);
    }

    private Optional<CheckoutResponse> findReplay(String idempotencyKey, User user) {
        Optional<Checkout> existing = checkoutRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isEmpty()) return Optional.empty();

        Checkout checkout = existing.get();
        if (!checkout.getUser().getId().equals(user.getId()))
            throw new IdempotencyKeyConflictException();

        return Optional.of(checkoutMapper.toDto(checkout, orderService.getOrders(checkout)));
    }

    private BigDecimal calculateTotal(List<CartItem> items) {
        return items.stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<Seller, List<CartItem>> groupBySeller(List<CartItem> items) {
        return items.stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getSeller()));
    }

    private void reserveItem(CartItem item) {
        Long productId = item.getProduct().getId();
        int updatedRows = productRepository.reserveStock(productId, item.getQuantity());
        if (updatedRows == 0)
            throw new OutOfStockException(productId);
    }
}
