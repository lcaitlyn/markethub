package edu.lcaitlyn.MarketHub.product.entity;

import edu.lcaitlyn.MarketHub.category.entity.Category;
import edu.lcaitlyn.MarketHub.enums.ProductStatus;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@Table(name = "products")
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @NonNull
    @Column(nullable = false)
    private String name;

    @NonNull
    @Column(nullable = false)
    private String sku;

    private String description;

    @NonNull
    @Column(nullable = false)
    @PositiveOrZero(message = "Stock quantity can't be negative")
    private Integer stockQuantity = 0;

    @NonNull
    @Column(nullable = false)
    @PositiveOrZero(message = "Reserved quantity can't be negative")
    private Integer reservedQuantity = 0;

    @NonNull
    @Column(nullable = false)
    @PositiveOrZero(message = "Price can't be negative")
    private BigDecimal price;

    public int getAvailableQuantity() {
        return stockQuantity - reservedQuantity;
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductStatus status;

    @NonNull
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @NonNull
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
