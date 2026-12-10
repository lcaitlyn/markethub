package edu.lcaitlyn.MarketHub.seller.entity;

import edu.lcaitlyn.MarketHub.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@Table(name = "sellers")
@NoArgsConstructor
public class Seller {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @NonNull
    @Column(nullable = false, length = 30)
    private String shopName;

    private String description;

    @NonNull
    @Column(nullable = false)
    private LocalDateTime createdAt;

}
