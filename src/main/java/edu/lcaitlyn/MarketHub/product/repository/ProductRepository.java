package edu.lcaitlyn.MarketHub.product.repository;

import edu.lcaitlyn.MarketHub.enums.ProductStatus;
import edu.lcaitlyn.MarketHub.product.entity.Product;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    @EntityGraph(attributePaths = {"seller", "category"})
    List<Product> findAllBySeller(Seller seller);

    Optional<Product> findByIdAndSeller(Long id, Seller seller);

    @EntityGraph(attributePaths = {"seller", "category"})
    Page<Product> findAllByStatus(ProductStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"seller", "category"})
    Optional<Product> findByIdAndStatus(Long id, ProductStatus status);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Product p SET p.reservedQuantity = p.reservedQuantity + :amount" +
            " WHERE p.id = :id AND (p.stockQuantity - p.reservedQuantity) >= :amount")
    int reserveStock(@Param("id") Long id, @Param("amount") int amount);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Product p SET p.reservedQuantity = p.reservedQuantity - :amount" +
            " WHERE p.id = :id AND p.reservedQuantity >= :amount")
    int releaseReservation(@Param("id") Long id, @Param("amount") int amount);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Product p SET p.stockQuantity = p.stockQuantity - :amount, " +
            "p.reservedQuantity = p.reservedQuantity - :amount " +
            "WHERE p.id = :id AND p.stockQuantity >= :amount AND p.reservedQuantity >= :amount")
    int confirmSale(@Param("id") Long id, @Param("amount") int amount);
}
