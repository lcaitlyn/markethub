package edu.lcaitlyn.MarketHub.order.entity;

import edu.lcaitlyn.MarketHub.cart.entity.CartItem;
import edu.lcaitlyn.MarketHub.product.entity.Product;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@Table(name = "orders_items")
@NoArgsConstructor
public class OrderItem{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @NonNull
    @Column(nullable = false)
    private String productName;

    @NonNull
    @Column(nullable = false)
    private String productSKU;

    @NonNull
    @Column(nullable = false)
    @Positive
    private Integer quantity;

    @NonNull
    @Column(nullable = false)
    @PositiveOrZero
    private BigDecimal unitPrice;

    @NonNull
    @Column(nullable = false)
    @PositiveOrZero
    private BigDecimal lineTotal;

    @NonNull
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @NonNull
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public static OrderItem fromCartItem(Order order, CartItem cartItem) {
        Product product = cartItem.getProduct();
        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setProductName(product.getName());
        orderItem.setProductSKU(product.getSku());
        orderItem.setQuantity(cartItem.getQuantity());
        orderItem.setUnitPrice(product.getPrice());
        orderItem.setLineTotal(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        LocalDateTime now = LocalDateTime.now();
        orderItem.setCreatedAt(now);
        orderItem.setUpdatedAt(now);
        return orderItem;
    }
}
