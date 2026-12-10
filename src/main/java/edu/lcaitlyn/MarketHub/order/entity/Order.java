package edu.lcaitlyn.MarketHub.order.entity;

import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.enums.OrderStatus;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "checkout_id", nullable = false)
    private Checkout checkout;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;

    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;

    @NonNull
    @Column(nullable = false)
    @PositiveOrZero
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @NonNull
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @NonNull
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public static Order create(Checkout checkout, Seller seller, BigDecimal totalAmount) {
        Order order = new Order();
        order.setCheckout(checkout);
        order.setSeller(seller);
        order.setTotalAmount(totalAmount);
        order.setOrderStatus(OrderStatus.PENDING_PAYMENT);
        LocalDateTime now = LocalDateTime.now();
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        return order;
    }
}