package edu.lcaitlyn.MarketHub.checkout.repository;

import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.enums.CheckoutStatus;
import edu.lcaitlyn.MarketHub.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CheckoutRepository extends JpaRepository<Checkout, Long> {
    List<Checkout> findAllByStatusAndExpiresAtBefore(CheckoutStatus status, LocalDateTime expiresAtBefore);

    @Query(" SELECT c " +
            "FROM Checkout c " +
            "JOIN FETCH c.address " +
            "WHERE c.user = :user " +
            "ORDER BY c.createdAt DESC")
    List<Checkout> findAllByUserOrderByCreatedAtDesc(User user);

    @Query( "SELECT c " +
            "FROM Checkout c " +
            "JOIN FETCH c.address " +
            "WHERE c.id = :id AND c.user = :user")
    Optional<Checkout> findByIdAndUser(
            @Param("id") Long id,
            @Param("user")  User user
    );

    Optional<Checkout> findByIdempotencyKey(String idempotencyKey);

    @Modifying(clearAutomatically = true)
    @Query( "UPDATE Checkout c " +
            "SET c.status = :to, c.updatedAt = :now " +
            "WHERE c.id = :id AND c.status = :from")
    int tryUpdateStatus(@Param("id") Long id,
                        @Param("from") CheckoutStatus from,
                        @Param("to") CheckoutStatus to,
                        @Param("now") LocalDateTime now
    );
}
