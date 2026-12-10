package edu.lcaitlyn.MarketHub.cart.repository;

import edu.lcaitlyn.MarketHub.cart.entity.Cart;
import edu.lcaitlyn.MarketHub.cart.entity.CartItem;
import edu.lcaitlyn.MarketHub.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
// todo сделать лимит на корзину?
    List<CartItem> findAllByCartOrderByIdAsc(Cart cart);

//    todo разобрать именно этот JOIN FETCH.
    @Query("SELECT ci FROM CartItem ci JOIN FETCH ci.product p JOIN FETCH p.seller WHERE ci.cart = :cart")
    List<CartItem> findAllByCartWithProducts(@Param("cart") Cart cart);

    Optional<CartItem> findByProductAndCart(Product product, Cart cart);

    void deleteCartItemByIdAndCart_Id(Long id, Long cartId);

    void deleteAllByCart(Cart cart);
}
