package edu.lcaitlyn.MarketHub.checkout.entity;

import edu.lcaitlyn.MarketHub.address.entity.Address;
import edu.lcaitlyn.MarketHub.enums.CheckoutStatus;
import edu.lcaitlyn.MarketHub.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "checkouts")
@Setter
@Getter
@NoArgsConstructor
public class Checkout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "address_id", nullable = false)
    private Address address;

    @NonNull
    @Column(nullable = false)
    private CheckoutStatus status;

    @NonNull
    @Column(nullable = false, unique = true)
    private String idempotencyKey;

    @NonNull
    @Column(nullable = false)
    private BigDecimal totalAmount;

    @NonNull
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @NonNull
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @NonNull
    @Column(nullable = false)
    private LocalDateTime expiresAt;

//    todo магическое число вынести в настройки? мб где-нибудь еще такое же есть
    private static final long EXPIRATION_MINUTES = 15;

    public static Checkout create(User user, Address address, String idempotencyKey, BigDecimal totalAmount) {
        Checkout checkout = new Checkout();
        checkout.setUser(user);
        checkout.setAddress(address);
        checkout.setIdempotencyKey(idempotencyKey);
        checkout.setTotalAmount(totalAmount);
        checkout.setStatus(CheckoutStatus.PENDING_PAYMENT);
        LocalDateTime now = LocalDateTime.now();
        checkout.setCreatedAt(now);
        checkout.setUpdatedAt(now);
        checkout.setExpiresAt(now.plusMinutes(EXPIRATION_MINUTES));
        return checkout;
    }
}
