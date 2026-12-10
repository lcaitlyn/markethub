package edu.lcaitlyn.MarketHub.order.repository;

import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.order.entity.Order;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findAllBySeller(Seller seller, Pageable pageable);

    Optional<Order> findByIdAndSeller(Long id, Seller seller);

    List<Order> findAllByCheckout(Checkout checkout);
}
