package edu.lcaitlyn.MarketHub.user.entity;

import edu.lcaitlyn.MarketHub.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id")
    )

//    TODO хз как будто не нужен ?
//    нужно сделать чтобы при создании селлера давал эту роль. Только нахуя она нужна?
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Set<UserRole> roles = new HashSet<>();

//    todo мб всем так сделать?
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

//    todo добавить мб еще Cart сюда чтобы не подгружать каждый раз?
}
