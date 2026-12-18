package edu.lcaitlyn.MarketHub.order.repository;

import edu.lcaitlyn.MarketHub.order.entity.Order;
import edu.lcaitlyn.MarketHub.order.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findAllByOrderIn(List<Order> order);
    List<OrderItem> findAllByOrder(Order order);
}
