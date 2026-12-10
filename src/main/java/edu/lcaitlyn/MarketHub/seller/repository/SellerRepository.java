package edu.lcaitlyn.MarketHub.seller.repository;

import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import edu.lcaitlyn.MarketHub.user.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SellerRepository extends JpaRepository<Seller, Long> {
    Optional<Seller> findByUserId(Long userId);

    //        todo проверить будет ли быстрее если искать через userDetails.getId()
    Optional<Seller> findByUserEmail(String email);

    boolean existsByUser_Email(String userEmail);

    boolean existsByShopName(String shopName);

    Seller getAllByUser(User user);
}
